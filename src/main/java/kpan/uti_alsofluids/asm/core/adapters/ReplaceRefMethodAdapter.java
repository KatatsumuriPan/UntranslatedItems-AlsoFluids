package kpan.uti_alsofluids.asm.core.adapters;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import kpan.uti_alsofluids.asm.core.AsmTypes.MethodDesc;
import kpan.uti_alsofluids.asm.core.AsmUtil;

@SuppressWarnings("unused")
public class ReplaceRefMethodAdapter extends ReplaceMethodAdapter {

	private final String classForRefMethodParam;
	private final String originalName;
	private final String refClass;

	public ReplaceRefMethodAdapter(ClassVisitor cv, String refClass, String classForRefMethodParam, String runtimeMethodName) {
		super(cv, runtimeMethodName);
		originalName = runtimeMethodName;
		this.classForRefMethodParam = classForRefMethodParam.replace('.', '/');
		this.refClass = refClass.replace('.', '/');
	}

	public ReplaceRefMethodAdapter(ClassVisitor cv, String refClass, String classForRefMethodParam, String runtimeMethodName, String methodDesc) {
		super(cv, runtimeMethodName, methodDesc);
		originalName = runtimeMethodName;
		this.classForRefMethodParam = classForRefMethodParam.replace('.', '/');
		this.refClass = refClass.replace('.', '/');
	}

	@Override
	protected void methodBody(MethodVisitor mv) {
		MethodDesc md = MethodDesc.fromMethodDesc(methodDesc);
		String returnType = md.returnDesc;
		String[] params = md.paramsDesc;
		boolean is_static = (access & Opcodes.ACC_STATIC) != 0;
		int offset = 0;

		// this
		if (!is_static) {
			mv.visitVarInsn(Opcodes.ALOAD, 0);
			offset = 1;
		}

		// params
		AsmUtil.loadLocals(mv, params, offset);

		// invoke
		if (is_static)
			mv.visitMethodInsn(Opcodes.INVOKESTATIC, refClass, originalName, methodDesc, false);
		else
			mv.visitMethodInsn(Opcodes.INVOKESTATIC, refClass, originalName, AsmUtil.toMethodDesc(returnType, classForRefMethodParam, params), false);

		// return
		mv.visitInsn(AsmUtil.toReturnOpcode(returnType));
	}

}
