import java.nio.file.*;import jdk.internal.org.objectweb.asm.*;
public class PatchHud{public static void main(String[]args)throws Exception{
 ClassReader r=new ClassReader(Files.readAllBytes(Paths.get(args[0])));ClassWriter w=new ClassWriter(r,0);int[] edits={0};
 r.accept(new ClassVisitor(Opcodes.ASM8,w){public MethodVisitor visitMethod(int a,String n,String d,String s,String[]e){return new MethodVisitor(Opcodes.ASM8,super.visitMethod(a,n,d,s,e)){public void visitIntInsn(int op,int v){if(n.equals("doLayout")&&v==124){v=140;edits[0]++;}super.visitIntInsn(op,v);}};}},0);
 if(edits[0]<1)throw new IllegalStateException("No HUD sizing constants");Files.write(Paths.get(args[1]),w.toByteArray());System.out.println("HUD height updated: "+edits[0]);
}}
