package org.example.visitor;

import org.objectweb.asm.*;

import java.util.Arrays;

import static org.objectweb.asm.Opcodes.ASM9;

public class ClassPrinter extends ClassVisitor {
    public ClassPrinter() {
        super(ASM9);
    }

    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        System.out.println("\n" + name + " extends " + superName + " {");
        System.out.println(Arrays.toString(interfaces));
    }

    public void visitSource(String source, String debug) {
    }

    public void visitOuterClass(String owner, String name, String desc) {
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
//        System.out.println(name + " " + descriptor + " " + access);
        return null;
    }

    public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
//        System.out.println(desc);
//        System.out.println(visible);
        return null;
    }

    public void visitAttribute(Attribute attr) {
    }

    public void visitInnerClass(String name, String outerName, String innerName, int access) {
    }

//    public FieldVisitor visitField(int access, String name, String desc, String signature, Object value) {
//        System.out.println(" Field: " + desc + " " + name);
//        return null;
//    }

//    public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
//        System.out.println(" Method: " + name + desc);
//        return null;
//    }

//    public void visitEnd() {
//        System.out.println("}");
//    }
}

