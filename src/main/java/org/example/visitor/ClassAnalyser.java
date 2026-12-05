package org.example.visitor;

import org.objectweb.asm.ClassReader;

import java.util.HashMap;
import java.util.Map;

import static org.objectweb.asm.Opcodes.ACC_INTERFACE;

public class ClassAnalyser {
    private final Map<String, ClassReader> classes;

    public ClassAnalyser(Map<String, ClassReader> classes) {
        this.classes = classes;
    }

    public Map<String, Integer> classDepths() {
        Map<String, Integer> depths = new HashMap<>();
        for (ClassReader reader : classes.values()) {
            if ((reader.getAccess() & ACC_INTERFACE) == 0) {
                depthOf(reader, depths);
            }
        }
        return depths;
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
