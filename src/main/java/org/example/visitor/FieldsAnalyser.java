package org.example.visitor;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.objectweb.asm.Opcodes.ACC_INTERFACE;
import static org.objectweb.asm.Opcodes.ASM9;

public class FieldsAnalyser extends ClassVisitor implements AnalyzerWithResult {
    private final Map<String, Integer> fieldCounts = new LinkedHashMap<>();
    private String className;

    public FieldsAnalyser() {
        super(ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        if ((access & ACC_INTERFACE) != 0
                || name.equals("module-info")
                || name.equals("package-info")
        ) {
            return;
        }

        className = name;
        fieldCounts.put(className, 0);
    }

    @Override
    public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
        if (className != null) {
            fieldCounts.merge(className, 1, Integer::sum);
        }
        return null;
    }

    @Override
    public void printInfo() {
        double average = fieldCounts.values().stream().mapToInt(Integer::intValue).average().orElse(0.0);
        System.out.printf("Среднее количество полей в классе: %f%n", average);
    }
}
