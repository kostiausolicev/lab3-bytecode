package org.example;

import org.example.visitor.ABCAnalyser;
import org.example.visitor.ClassAnalyser;
import org.example.visitor.FieldsAnalyser;
import org.example.visitor.MethodAnalyser;
import org.objectweb.asm.ClassReader;

import java.io.IOException;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

// "src/main/resources/sample.jar"
public class Example {

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            throw new IllegalArgumentException();
        }

        Map<String, ClassReader> classes = new LinkedHashMap<>();
        try (JarFile sampleJar = new JarFile(args[0])) {
            Enumeration<JarEntry> enumeration = sampleJar.entries();

            while (enumeration.hasMoreElements()) {
                JarEntry entry = enumeration.nextElement();
                if (entry.getName().endsWith(".class")) {
                    try (var input = sampleJar.getInputStream(entry)) {
                        ClassReader reader = new ClassReader(input);
                        classes.put(reader.getClassName(), reader);
                    }
                }
            }
        }

        MethodAnalyser methodAnalyser = new MethodAnalyser(classes);
        FieldsAnalyser fieldsAnalyser = new FieldsAnalyser();
        ABCAnalyser abcAnalyser = new ABCAnalyser();
        for (ClassReader reader : classes.values()) {
            reader.accept(methodAnalyser, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            reader.accept(abcAnalyser, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            reader.accept(fieldsAnalyser, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        }
        methodAnalyser.printInfo();
        new ClassAnalyser(classes).printInfo();
        fieldsAnalyser.printInfo();
        abcAnalyser.printInfo();
    }
}
