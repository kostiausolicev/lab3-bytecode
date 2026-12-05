package org.example.visitor;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.objectweb.asm.Opcodes.*;

public class ABCAnalyser extends ClassVisitor implements AnalyzerWithResult {
    private final Map<String, Counts> countsByClass = new LinkedHashMap<>();
    private String className;
    private long a;
    private long b;
    private long c;

    public ABCAnalyser() {
        super(ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        className = name;
        a = 0;
        b = 0;
        c = 0;
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        return new MethodVisitor(ASM9) {
            // Присвоение значений в переменные
            @Override
            public void visitVarInsn(int opcode, int varIndex) {
                switch (opcode) {
                    case ISTORE, LSTORE, FSTORE, DSTORE, ASTORE -> a++;
                    default -> {}
                }
            }

            // Вызовы методов
            @Override
            public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
                b++;
            }

            @Override
            public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrapMethodHandle,
                                               Object... bootstrapMethodArguments) {
                b++;
            }

            // Условные переходы и свитч
            @Override
            public void visitJumpInsn(int opcode, Label label) {
                if ((opcode >= IFEQ && opcode <= IF_ACMPNE)
                        || opcode == IFNULL || opcode == IFNONNULL) {
                    c++;
                }
            }

            @Override
            public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
                c++;
            }

            @Override
            public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
                c++;
            }
        };
    }

    @Override
    public void visitEnd() {
        if (!className.equals("module-info")
                && !className.equals("package-info")) {
            countsByClass.put(className, new Counts(a, b, c));
        }
    }

    @Override
    public void printInfo() {
        long totalA = 0;
        long totalB = 0;
        long totalC = 0;
        for (var entry : countsByClass.entrySet()) {
            Counts counts = entry.getValue();
            printCounts(entry.getKey(), counts);
            totalA += counts.a();
            totalB += counts.b();
            totalC += counts.c();
        }
        printCounts("Весь JAR", new Counts(totalA, totalB, totalC));
    }

    private static void printCounts(String name, Counts counts) {
        double abc = Math.hypot(Math.hypot(counts.a(), counts.b()), counts.c());
        System.out.printf("%s: A=%d, B=%d, C=%d, ABC=%.6f%n",
                name, counts.a(), counts.b(), counts.c(), abc);
    }

    private record Counts(long a, long b, long c) {}
}
