package kpan.uti_alsofluids.asm.tf.integration.gregtech;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import kpan.uti_alsofluids.asm.core.AsmTypes;
import kpan.uti_alsofluids.asm.core.adapters.Instructions;
import kpan.uti_alsofluids.asm.core.adapters.Instructions.OpcodeInt;
import kpan.uti_alsofluids.asm.core.adapters.MyClassVisitor;
import kpan.uti_alsofluids.asm.core.adapters.ReplaceInstructionsAdapter;

public class TF_MetaTileEntityReservoirHatch {

	private static final String TARGET = "gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityReservoirHatch";
	private static final String FLUID_NAME_TEXT_WIDGET = AsmTypes.HOOK + "integration/gregtech/" + "FluidNameTextWidget";

	public static ClassVisitor appendVisitor(ClassVisitor cv, String className) {
		if (TARGET.equals(className)) {
			ClassVisitor newcv = new MyClassVisitor(cv, className) {
				@Override
				public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
					MethodVisitor mv = super.visitMethod(access, name, desc, signature, exceptions);
					if (name.equals("createTankUI")) {
						mv = new ReplaceInstructionsAdapter(mv, name,
								Instructions.create()
										.typeInsn(Opcodes.NEW, "gregtech/api/gui/widgets/AdvancedTextWidget")
										.insn(Opcodes.DUP)
										.intInsn(OpcodeInt.BIPUSH, 11)
										.intInsn(OpcodeInt.BIPUSH, 40)
										.aload(0)
										.aload(5)
										.label(10)
										.invokeSpecial(TARGET, "getFluidNameText", "(Lgregtech/api/gui/widgets/TankWidget;)Ljava/util/function/Consumer;")
										.ldcInsn(0xFFFFFF)
										.invokeSpecial("gregtech/api/gui/widgets/AdvancedTextWidget", "<init>", "(IILjava/util/function/Consumer;I)V")
								,
								Instructions.create()
										.typeInsn(Opcodes.NEW, FLUID_NAME_TEXT_WIDGET)
										.insn(Opcodes.DUP)
										.intInsn(OpcodeInt.BIPUSH, 11)
										.intInsn(OpcodeInt.BIPUSH, 40)
										.aload(0)
										.aload(5)
										.label(10)
										.invokeSpecial(TARGET, "getFluidNameText", "(Lgregtech/api/gui/widgets/TankWidget;)Ljava/util/function/Consumer;")
										.ldcInsn(0xFFFFFF)
										.invokeSpecial(FLUID_NAME_TEXT_WIDGET, "<init>", "(IILjava/util/function/Consumer;I)V")
						);
						success();
					}
					return mv;
				}
			};
			return newcv;
		}
		return cv;
	}
}
