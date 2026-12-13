package kpan.uti_alsofluids.asm.core;

import java.util.List;
import java.util.function.Predicate;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;

import kpan.uti_alsofluids.asm.core.adapters.InjectInstructionsAdapter;
import kpan.uti_alsofluids.asm.core.adapters.Instructions;
import kpan.uti_alsofluids.asm.core.adapters.MyClassVisitor;
import kpan.uti_alsofluids.asm.tf.TF_Fluid;
import kpan.uti_alsofluids.asm.tf.TF_FluidRegistry_LAVA;
import kpan.uti_alsofluids.asm.tf.TF_FluidRegistry_WATER;
import kpan.uti_alsofluids.asm.tf.TF_FluidStack;
import kpan.uti_alsofluids.asm.tf.integration.ae2.TF_GuiCraft__;
import kpan.uti_alsofluids.asm.tf.integration.ae2.TF_GuiFluidSlot;
import kpan.uti_alsofluids.asm.tf.integration.ae2.TF_GuiFluidTank;
import kpan.uti_alsofluids.asm.tf.integration.ae2.TF_GuiFluidTerminal;
import kpan.uti_alsofluids.asm.tf.integration.betterquesting.TF_PanelFluidSlot;
import kpan.uti_alsofluids.asm.tf.integration.ftbquests.TF_ButtonTask;
import kpan.uti_alsofluids.asm.tf.integration.gregtech.TF_AEFluidConfigSlot;
import kpan.uti_alsofluids.asm.tf.integration.gregtech.TF_AEFluidDisplayWidget;
import kpan.uti_alsofluids.asm.tf.integration.gregtech.TF_GTFluid$GTMaterialFluid;
import kpan.uti_alsofluids.asm.tf.integration.gregtech.TF_MetaTileEntityFluidHatch;
import kpan.uti_alsofluids.asm.tf.integration.gregtech.TF_MetaTileEntityQuantumTank;
import kpan.uti_alsofluids.asm.tf.integration.gregtech.TF_MetaTileEntityReservoirHatch;
import kpan.uti_alsofluids.asm.tf.integration.gregtech.TF_PhantomFluidWidget;
import kpan.uti_alsofluids.asm.tf.integration.gregtech.TF_TankWidget;
import kpan.uti_alsofluids.asm.tf.integration.jei.TF_FluidStackRenderer;
import kpan.uti_alsofluids.asm.tf.integration.theoneprobe.TF_OverlayRenderer;
import kpan.uti_alsofluids.asm.tf.integration.unlocalizeditems.TF_LanguageMapUs;
import kpan.uti_alsofluids.util.ReflectionUtil;
import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.common.asm.ASMTransformerWrapper.TransformerWrapper;
import net.minecraftforge.fml.common.asm.transformers.DeobfuscationTransformer;

public class ASMTransformer implements IClassTransformer {

	/**
	 * クラスが最初に読み込まれた時に呼ばれる。
	 *
	 * @param name            クラスの難読化名(区切りは'.')
	 * @param transformedName クラスの易読化名
	 * @param bytes           オリジナルのクラス
	 */
	@Override
	public byte[] transform(String name, String transformedName, byte[] bytes) {
		try {
			if (bytes == null)
				return bytes;
			if (transformedName.equals("mcjty.theoneprobe.rendering.OverlayRenderer")) {
				ClassReader cr = new ClassReader(bytes);
				ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
				ClassVisitor cv = cw;
				cv = TF_OverlayRenderer.appendVisitor(cv, transformedName); // 液体を表示した時
				cr.accept(cv, 0);
				return cw.toByteArray();
			}
			if (transformedName.equals("mezz.jei.plugins.vanilla.ingredients.fluid.FluidStackRenderer")) {
				ClassReader cr = new ClassReader(bytes);
				ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
				ClassVisitor cv = cw;
				cv = TF_FluidStackRenderer.appendVisitor(cv, transformedName); // guiの液体
				cr.accept(cv, 0);
				return cw.toByteArray();
			}
			// byte配列を読み込み、利用しやすい形にする。
			ClassReader cr = new ClassReader(bytes);
			// これのvisitを呼ぶことによって情報が溜まっていく。
			ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES);// maxStack,maxLocal,frameの全てを計算
			// Adapterを通して書き換え出来るようにする。
			ClassVisitor cv = cw;
			cv = rearrangeThisAfterDeobfuscation(cv, transformedName);
			cv = TF_AEFluidConfigSlot.appendVisitor(cv, transformedName); // ME搬入ハッチの設定欄
			cv = TF_AEFluidDisplayWidget.appendVisitor(cv, transformedName); // ME搬出ハッチのスロット
			cv = TF_ButtonTask.appendVisitor(cv, transformedName); // 液体タスク
			cv = TF_Fluid.appendVisitor(cv, transformedName); // Forgeの液体
			cv = TF_FluidRegistry_LAVA.appendVisitor(cv, transformedName); // Forgeの液体の内ハードコーディングされた水
			cv = TF_FluidRegistry_WATER.appendVisitor(cv, transformedName); // Forgeの液体の内ハードコーディングされた溶岩
			cv = TF_FluidStack.appendVisitor(cv, transformedName); // ForgeのFluidStack全般
			cv = TF_GuiCraft__.appendVisitor(cv, transformedName); // クラフト確認画面で通常のアイテムの翻訳に本家が対応してないものを補助
			cv = kpan.uti_alsofluids.asm.tf.integration.p455w0rd.wct.TF_GuiCraft__.appendVisitor(cv, transformedName); // クラフト確認画面で通常のアイテムの翻訳に本家が対応してないものを補助
			cv = kpan.uti_alsofluids.asm.tf.integration.p455w0rd.wpt.TF_GuiCraft__.appendVisitor(cv, transformedName); // クラフト確認画面で通常のアイテムの翻訳に本家が対応してないものを補助
			cv = kpan.uti_alsofluids.asm.tf.integration.p455w0rd.wft.TF_GuiWFT.appendVisitor(cv, transformedName); // 無線液体ターミナルのスロットのツールチップ
			cv = TF_GuiFluidSlot.appendVisitor(cv, transformedName); // 液体インタフェースの設定スロット
			cv = TF_GuiFluidTank.appendVisitor(cv, transformedName); // 液体インタフェースのタンク
			cv = TF_GuiFluidTerminal.appendVisitor(cv, transformedName); // 無線液体ターミナルのスロットのツールチップ
			cv = TF_LanguageMapUs.appendVisitor(cv, transformedName); // なぜ必要だったかはもう思い出せないが、ブロック名関係？
			cv = TF_GTFluid$GTMaterialFluid.appendVisitor(cv, transformedName); // gregtechの液体
			cv = TF_MetaTileEntityFluidHatch.appendVisitor(cv, transformedName); // 液体ハッチ
			cv = TF_MetaTileEntityQuantumTank.appendVisitor(cv, transformedName); // クァンタムタンク
			cv = TF_MetaTileEntityReservoirHatch.appendVisitor(cv, transformedName); // リザーバー
			cv = TF_TankWidget.appendVisitor(cv, transformedName); // 液体スロットのツールチップ
			cv = TF_PhantomFluidWidget.appendVisitor(cv, transformedName); // クリエイティブタンクのスロットのツールチップ
			cv = TF_PanelFluidSlot.appendVisitor(cv, transformedName); // 液体クエストのホバー時のツールチップ

			if (cv == cw)
				return bytes;

			// 元のクラスと同様の順番でvisitメソッドを呼んでくれる
			cr.accept(cv, 0);

			byte[] new_bytes = cw.toByteArray();

			// Writer内の情報をbyte配列にして返す。
			return new_bytes;
		} catch (Exception e) {
			AsmUtil.LOGGER.error("transformedName:" + transformedName, e);
			throw e;
		}
	}

	private static ClassVisitor rearrangeThisAfterDeobfuscation(ClassVisitor cv, String className) {
		if (!className.equals("net.minecraftforge.fml.common.Loader"))
			return cv;
		return new MyClassVisitor(cv, className) {
			@Override
			public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
				MethodVisitor mv = super.visitMethod(access, name, desc, signature, exceptions);
				if (name.equals("<init>")) {
					mv = InjectInstructionsAdapter.injectBeforeReturns(mv, name
							, Instructions.create()
									.invokeStatic(ASMTransformer.class.getName(), "rearrange", AsmTypes.METHOD_VOID)
					);
					success();
				}
				return mv;
			}
		};
	}

	@SuppressWarnings("unused")
	public static void rearrange() {
		ClassLoader classLoader = ASMTransformer.class.getClassLoader();
		List<IClassTransformer> transformers = ReflectionUtil.getPrivateField(classLoader, "transformers");

		int thisIndex = ListUtil.indexOf(transformers, transformer -> {
			if (transformer instanceof TransformerWrapper) {
				IClassTransformer parent = ReflectionUtil.getPrivateField(TransformerWrapper.class, transformer, "parent");
				return parent.getClass() == ASMTransformer.class;
			}
			return false;
		});
		int deobfIndex = ListUtil.indexOf(transformers, transformer -> {
			if (transformer instanceof TransformerWrapper) {
				IClassTransformer parent = ReflectionUtil.getPrivateField(TransformerWrapper.class, transformer, "parent");
				return parent.getClass() == DeobfuscationTransformer.class;
			}
			return transformer.getClass().getName().equals("net.minecraftforge.fml.common.asm.transformers.DeobfuscationTransformer");
		});
		transformers.add(deobfIndex + 1, transformers.remove(thisIndex));
	}

	private static class ListUtil {

		public static <T> int indexOf(List<T> list, Predicate<T> predicate) {
			for (int i = 0; i < list.size(); i++) {
				if (predicate.test(list.get(i)))
					return i;
			}
			return -1;
		}
	}

}
