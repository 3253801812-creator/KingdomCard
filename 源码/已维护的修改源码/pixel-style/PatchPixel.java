import java.nio.file.*;import jdk.internal.org.objectweb.asm.*;
public class PatchPixel {
 public static void main(String[] args)throws Exception{
  for(String type:new String[]{"BattlePanel","BattlePanel$2","BattlePortraitArt"}){
   ClassReader r=new ClassReader(Files.readAllBytes(Paths.get(args[0],type+".class")));ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);int[] hooks={0};
   r.accept(new ClassVisitor(Opcodes.ASM8,w){
    public MethodVisitor visitMethod(int a,String name,String desc,String sig,String[] ex){MethodVisitor target=super.visitMethod(a,name,desc,sig,ex);
     if(type.equals("BattlePortraitArt")&&name.equals("portrait")&&desc.equals("(Ljava/lang/String;Z)Ljava/awt/image/BufferedImage;")){
      target.visitCode();target.visitVarInsn(Opcodes.ALOAD,0);target.visitVarInsn(Opcodes.ILOAD,1);target.visitMethodInsn(Opcodes.INVOKESTATIC,"cardgame/PixelBattleArt","portrait",desc,false);target.visitInsn(Opcodes.ARETURN);target.visitMaxs(0,0);target.visitEnd();hooks[0]++;return null;}
     return new MethodVisitor(Opcodes.ASM8,target){
      public void visitMethodInsn(int op,String owner,String method,String d,boolean itf){
       if(type.equals("BattlePanel")&&name.equals("paintChildren")&&owner.equals("javax/swing/JPanel")&&method.equals("paintChildren")){
        // Existing receiver and Graphics are left on the operand stack for super.
        mv.visitVarInsn(Opcodes.ALOAD,0);mv.visitVarInsn(Opcodes.ALOAD,2);mv.visitMethodInsn(Opcodes.INVOKESTATIC,"cardgame/PixelBattleArt","paint","(Ljava/lang/Object;Ljava/awt/Graphics2D;)V",false);hooks[0]++;}
       super.visitMethodInsn(op,owner,method,d,itf);
      }
      public void visitIntInsn(int op,int v){
       if(type.equals("BattlePanel$2")&&name.equals("doLayout")){if(v==560){v=360;hooks[0]++;}else if(v==400)v=320;else if(v==150)v=124;}
       super.visitIntInsn(op,v);
      }
     };
    }
   },0);
   if(hooks[0]!=1)throw new IllegalStateException(type+" hooks="+hooks[0]);Files.write(Paths.get(args[1],type+".class"),w.toByteArray());System.out.println("Verified "+type);
  }
 }
}
