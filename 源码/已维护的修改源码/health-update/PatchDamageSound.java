import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;
/** Preserve Sound's asset loading, settings, UI/skill sounds and mixer; replace only hit. */
public class PatchDamageSound {
 public static void main(String[] args)throws Exception {
  ClassReader reader=new ClassReader(Files.readAllBytes(Paths.get(args[0])));
  ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
  int[] hooks={0,0};
  reader.accept(new ClassVisitor(Opcodes.ASM8,writer){
   @Override public MethodVisitor visitMethod(int access,String name,String desc,String sig,String[] exceptions){
    MethodVisitor target=super.visitMethod(access,name,desc,sig,exceptions);
    if(name.equals("hit")&&desc.equals("(ZI)V")){
     hooks[0]++;target.visitCode();target.visitVarInsn(Opcodes.ILOAD,0);target.visitVarInsn(Opcodes.ILOAD,1);
     target.visitFieldInsn(Opcodes.GETSTATIC,"cardgame/Sound","enabled","Z");
     target.visitFieldInsn(Opcodes.GETSTATIC,"cardgame/Sound","available","Z");
     target.visitFieldInsn(Opcodes.GETSTATIC,"cardgame/Sound","MIXER","Lcardgame/SoundMixer;");
     target.visitMethodInsn(Opcodes.INVOKESTATIC,"cardgame/DamageAudio","hit","(ZIZZLcardgame/SoundMixer;)V",false);
     target.visitInsn(Opcodes.RETURN);target.visitMaxs(0,0);target.visitEnd();return null;
    }
    return new MethodVisitor(Opcodes.ASM8,target){
     @Override public void visitCode(){super.visitCode();if(name.equals("setEnabled")&&desc.equals("(Z)V")){
      hooks[1]++;mv.visitMethodInsn(Opcodes.INVOKESTATIC,"cardgame/DamageAudio","prepare","()V",false);
     }}
    };
   }
  },0);
  if(hooks[0]!=1||hooks[1]!=1)throw new IllegalStateException(java.util.Arrays.toString(hooks));
  Files.write(Paths.get(args[1]),writer.toByteArray());System.out.println("PASS: exact Sound.hit and preload hooks verified.");
 }
}
