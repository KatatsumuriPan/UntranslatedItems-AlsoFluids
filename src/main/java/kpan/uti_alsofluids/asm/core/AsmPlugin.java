package kpan.uti_alsofluids.asm.core;

import java.util.Map;
import javax.annotation.Nullable;

import kpan.uti_alsofluids.ModTagsGenerated;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.MCVersion;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.Name;

@IFMLLoadingPlugin.TransformerExclusions({ModTagsGenerated.ROOT_PACKAGE + ".asm.core.", ModTagsGenerated.ROOT_PACKAGE + ".asm.tf.", ModTagsGenerated.ROOT_PACKAGE + ".util.ReflectionUtil"})
@Name("AsmPlugin")
@MCVersion("1.12.2")
public class AsmPlugin implements IFMLLoadingPlugin {

	public AsmPlugin() {
		AsmUtil.LOGGER.debug("This is " + (AsmUtil.isDeobfEnvironment() ? "deobf" : "obf") + " environment");
	}

	@Override
	public String[] getASMTransformerClass() { return null; } // こっちだとobf_name

	@Override
	public String getModContainerClass() { return null; }

	@Nullable
	@Override
	public String getSetupClass() { return null; }

	@Override
	public void injectData(Map<String, Object> data) { }

	@Override
	public String getAccessTransformerClass() {
		// 本当はAccessTransformerではないが、難読化解除後名（deobf/srg_name）でアクセスしたいのでこちらに書く
		// 多少治安が悪いが、GroovyScriptやBubblesEXもやってるし良いんじゃね？
		return ASMTransformer.class.getName();
	}

}
