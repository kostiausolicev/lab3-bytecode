package org.example.visitor;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.objectweb.asm.Opcodes.*;

public class MethodAnalyser extends ClassVisitor {

    private static final int DECLARATIONS_ONLY =
            ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES;

    private final Map<String, ClassReader> classes;
    private final Set<MethodKey> inheritedMethods = new HashSet<>();
    private final Set<MethodKey> declaredMethods = new HashSet<>();
    private final Map<String, Integer> overrideCounts = new LinkedHashMap<>();
    private String className;

    public MethodAnalyser(Map<String, ClassReader> classes) {
        super(ASM9);
        this.classes = classes;
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        className = null;
        inheritedMethods.clear();
        declaredMethods.clear();
        if ((access & ACC_INTERFACE) != 0) {
            return;
        }

        className = name;
        Set<String> visited = new HashSet<>();
        collectMethods(superName, visited);
        for (String interfaceName : interfaces) {
            collectMethods(interfaceName, visited);
        }
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        if (className != null && isCandidate(access, name)) {
            declaredMethods.add(new MethodKey(name, descriptor));
        }
        return null;
    }

    @Override
    public void visitEnd() {
        if (className != null) {
            int count = 0;
            for (MethodKey method : declaredMethods) {
                if (inheritedMethods.contains(method)) {
                    count++;
                }
            }
            overrideCounts.put(className, count);
        }
    }

    public Map<String, Integer> overrideCounts() {
        return Map.copyOf(overrideCounts);
    }

    private void collectMethods(String parentName, Set<String> visited) {
        if (parentName == null || !visited.add(parentName)) {
            return;
        }
        ClassReader parentReader = classes.get(parentName);
        if (parentReader == null) {
            return;
        }

        boolean samePackage = packageName(className).equals(packageName(parentName));
        // Визитор, который будет проверять может ли метод быть унаследованным
        ClassVisitor visitor = new ClassVisitor(ASM9) {
            @Override
            public MethodVisitor visitMethod(
                    int access,
                    String name,
                    String descriptor,
                    String signature,
                    String[] exceptions
            ) {
                // Проверяем метод на возможность наследования
                if (isCandidate(access, name)
                        && (access & ACC_FINAL) == 0
                        && (samePackage || (access & (ACC_PUBLIC | ACC_PROTECTED)) != 0)) {
                    inheritedMethods.add(new MethodKey(name, descriptor));
                }
                return null;
            }
        };
        parentReader.accept(visitor, DECLARATIONS_ONLY);

        // Рекурсивно обходим все методы интерфейсов
        collectMethods(parentReader.getSuperName(), visited);
        for (String interfaceName : parentReader.getInterfaces()) {
            collectMethods(interfaceName, visited);
        }
    }

    private static boolean isCandidate(int access, String name) {
        // С "<" начинаются названия специальных методов, например конструктора <init>
        // Статические, приватные, сгенерированные компилятором методоы не могут быть унаследованы.
        //
        // При работе с дженериками из-за ковариантных возвращаемых типов, переопределяемый метод
        // с дженериком может иметь дубль с опкодом ACC_BRIDGE, что создает проблемы,
        // пока мы просто игнорируем такие методы
        return !name.startsWith("<")
                && (access & (ACC_STATIC | ACC_PRIVATE | ACC_SYNTHETIC | ACC_BRIDGE)) == 0;
    }

    private static String packageName(String internalName) {
        return internalName.substring(0, internalName.lastIndexOf('/') + 1);
    }

    private record MethodKey(String name, String descriptor) {
    }
}
