package org.example;

import org.example.visitor.ABCAnalyser;
import org.example.visitor.ClassAnalyser;
import org.example.visitor.FieldsAnalyser;
import org.example.visitor.MethodAnalyser;
import org.objectweb.asm.ClassReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.jar.JarFile;

public class Example {

    public static void main(String[] args) {
        if (args.length < 1 || args.length > 2) {
            System.err.println("Использование: Example <входной.jar> [отчёт.json]");
            System.exit(2);
            return;
        }

        Path input;
        Path output;
        MetricsReport report;
        try {
            input = Path.of(args[0]);
            output = args.length == 2 ? Path.of(args[1]) : Path.of(input.getFileName() + ".json");
            if (Files.exists(output) && Files.isSameFile(input, output)) {
                throw new IllegalArgumentException("Путь отчёта совпадает с входным JAR");
            }
            report = analyze(input);
        } catch (IOException | RuntimeException e) {
            System.err.println("Ошибка анализа " + args[0] + " — " + e.getMessage());
            System.exit(1);
            return;
        }

        try {
            Files.writeString(output, report.toJson());
        } catch (IOException | SecurityException e) {
            System.err.println("Ошибка записи " + output + " — " + e.getMessage());
            System.exit(1);
            return;
        }
        report.print();
        System.out.println("JSON-отчёт сохранён в " + output);
    }

    private static MetricsReport analyze(Path input) throws IOException {
        Map<String, ClassReader> classes = new LinkedHashMap<>();
        try (JarFile jar = new JarFile(input.toFile())) {
            var entries = jar.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                String name = entry.getName();
                if (name.startsWith("META-INF/") || !name.endsWith(".class")
                        || name.equals("module-info.class") || name.equals("package-info.class")
                        || name.endsWith("/package-info.class")) {
                    continue;
                }
                try (var stream = jar.getInputStream(entry)) {
                    ClassReader reader = new ClassReader(stream);
                    classes.put(reader.getClassName(), reader);
                } catch (IOException | RuntimeException e) {
                    throw new IOException("Не удалось прочитать " + name + " — " + e.getMessage(), e);
                }
            }
        }

        MethodAnalyser methods = new MethodAnalyser(classes);
        FieldsAnalyser fields = new FieldsAnalyser();
        ABCAnalyser abc = new ABCAnalyser();
        int flags = ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES;
        for (ClassReader reader : classes.values()) {
            reader.accept(methods, flags | ClassReader.SKIP_CODE);
            reader.accept(abc, flags);
            reader.accept(fields, flags | ClassReader.SKIP_CODE);
        }
        return new MetricsReport(classes.keySet(), new ClassAnalyser(classes).classDepths(),
                fields.fieldCounts(), methods.overrideCounts(), abc.countsByClass());
    }
}
