package kpan.uti_alsofluids.asm.core;

import org.objectweb.asm.ClassWriter;

/**
 * {@link getCommonSuperClass}が難読化クラスを入力に取ったときに{@link ClassNotFoundException}が発生しないようにするための対策
 * ClassWriterのままだと利用するクラスローダーが{@code sun.misc.Launcher.AppClassLoader}だが、
 * 自クラスだと{@link net.minecraft.launchwrapper.LaunchClassLoader}に変わる。
 */
public class MyClassWriter extends ClassWriter {
	public MyClassWriter() {
		super(ClassWriter.COMPUTE_FRAMES); // COMPUTE_FRAMESだとgetCommonSuperClassが呼ばれる
	}
}
