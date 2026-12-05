package org.example.visitor;

import org.objectweb.asm.ClassReader;

import java.util.HashMap;
import java.util.Map;

import static org.objectweb.asm.Opcodes.ACC_INTERFACE;

public class ClassAnalyser implements AnalyzerWithResult {
    private final Map<String, ClassReader> classes;

    public ClassAnalyser(Map<String, ClassReader> classes) {
        this.classes = classes;
    }

    @Override
    public void printInfo() {
        Map<String, Integer> depths = new HashMap<>();
        int maxDepth = 0;
        long totalDepth = 0;
        int classCount = 0;

        for (ClassReader reader : classes.values()) {
            String name = reader.getClassName();
            if ((reader.getAccess() & ACC_INTERFACE) != 0
                    || name.equals("module-info")
                    || name.equals("package-info")
            ) {
                continue;
            }

            int depth = depthOf(reader, depths);
            maxDepth = Math.max(maxDepth, depth);
            totalDepth += depth;
            classCount++;
        }

        double averageDepth = classCount == 0 ? 0.0 : (double) totalDepth / classCount;
        System.out.printf("Максимальная глубина наследования: %d%n", maxDepth);
        System.out.printf("Средняя глубина наследования: %f%n", averageDepth);
    }

    private int depthOf(ClassReader reader, Map<String, Integer> depths) {
        String name = reader.getClassName();
        Integer cachedDepth = depths.get(name);
        if (cachedDepth != null) {
            return cachedDepth;
        }

        String parentName = reader.getSuperName();
        ClassReader parent = parentName == null ? null : classes.get(parentName);
        int depth = parent == null ? 0 : 1 + depthOf(parent, depths);
        depths.put(name, depth);
        return depth;
    }
}
