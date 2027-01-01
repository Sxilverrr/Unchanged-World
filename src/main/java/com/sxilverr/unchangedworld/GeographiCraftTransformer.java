package com.sxilverr.unchangedworld;

import net.minecraft.launchwrapper.IClassTransformer;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class GeographiCraftTransformer implements IClassTransformer {

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !"climateControl.DimensionManager".equals(transformedName)) {
            return bytes;
        }

        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);

        for (MethodNode method : node.methods) {
            if ("ignore".equals(method.name)) {
                InsnList standard = new InsnList();
                standard.add(new VarInsnNode(Opcodes.ALOAD, 1));
                standard.add(
                    new MethodInsnNode(
                        Opcodes.INVOKESTATIC,
                        "com/sxilverr/unchangedworld/world/WorldTypeDefault164",
                        "asStandard",
                        "(Lnet/minecraft/world/WorldType;)Lnet/minecraft/world/WorldType;",
                        false));
                standard.add(new VarInsnNode(Opcodes.ASTORE, 1));
                method.instructions.insert(standard);
            }
        }

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }
}
