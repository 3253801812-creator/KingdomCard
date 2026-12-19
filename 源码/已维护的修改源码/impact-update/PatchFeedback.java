import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;

/** Instruments only the current BattlePanel, preserving every other runtime class. */
public class PatchFeedback {
    public static void main(String[] args) throws Exception {
        byte[] original = Files.readAllBytes(Paths.get(args[0]));
        ClassReader reader = new ClassReader(original);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        final int[] hooks = new int[4];
        reader.accept(new ClassVisitor(Opcodes.ASM8, writer) {
            @Override public MethodVisitor visitMethod(int access,String name,String desc,String signature,String[] exceptions) {
                MethodVisitor target = super.visitMethod(access,name,desc,signature,exceptions);
                return new MethodVisitor(Opcodes.ASM8,target) {
                    boolean translated;
                    @Override public void visitCode() {
                        super.visitCode();
                        if (name.equals("tick") && desc.equals("(D)V")) {
                            mv.visitVarInsn(Opcodes.ALOAD,0);
                            mv.visitVarInsn(Opcodes.DLOAD,1);
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC,"cardgame/HitFeedback","tick","(Ljava/lang/Object;D)D",false);
                            mv.visitVarInsn(Opcodes.DSTORE,1);
                            hooks[0]++;
                        }
                        if (name.equals("scheduleShake") && desc.equals("(DD)V")) {
                            mv.visitVarInsn(Opcodes.ALOAD,0);
                            mv.visitVarInsn(Opcodes.DLOAD,1);
                            mv.visitVarInsn(Opcodes.DLOAD,3);
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC,"cardgame/HitFeedback","schedule","(Ljava/lang/Object;DD)D",false);
                            mv.visitVarInsn(Opcodes.DSTORE,3);
                            hooks[1]++;
                        }
                    }
                    @Override public void visitVarInsn(int opcode,int variable) {
                        super.visitVarInsn(opcode,variable);
                        if(name.equals("paintChildren") && opcode==Opcodes.ASTORE && variable==2 && !translated) {
                            translated=true;
                            mv.visitVarInsn(Opcodes.ALOAD,0);mv.visitVarInsn(Opcodes.ALOAD,2);
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC,"cardgame/HitFeedback","translate","(Ljava/lang/Object;Ljava/awt/Graphics2D;)V",false);
                            hooks[2]++;
                        }
                    }
                    @Override public void visitMethodInsn(int opcode,String owner,String method,String descriptor,boolean itf) {
                        if(name.equals("paintChildren") && owner.equals("java/awt/Graphics2D") && method.equals("dispose")) {
                            mv.visitVarInsn(Opcodes.ALOAD,0);mv.visitVarInsn(Opcodes.ALOAD,2);
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC,"cardgame/HitFeedback","paint","(Ljava/lang/Object;Ljava/awt/Graphics2D;)V",false);
                        }
                        super.visitMethodInsn(opcode,owner,method,descriptor,itf);
                        if(name.equals("spawnLeaveAnim") && owner.equals("cardgame/CardView") && method.equals("card") && descriptor.equals("()Lcardgame/Card;")) {
                            mv.visitInsn(Opcodes.DUP);mv.visitVarInsn(Opcodes.ALOAD,0);mv.visitInsn(Opcodes.SWAP);mv.visitVarInsn(Opcodes.ILOAD,2);
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC,"cardgame/HitFeedback","arm","(Ljava/lang/Object;Lcardgame/Card;Z)V",false);
                            hooks[3]++;
                        }
                    }
                };
            }
        },0);
        if(hooks[0]!=1 || hooks[1]!=1 || hooks[2]!=1 || hooks[3]!=2)
            throw new IllegalStateException("Unexpected current class layout: "+java.util.Arrays.toString(hooks));
        Files.write(Paths.get(args[1]),writer.toByteArray());
        System.out.println("Verified hooks "+java.util.Arrays.toString(hooks));
    }
}
