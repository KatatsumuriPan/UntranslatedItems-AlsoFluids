package kpan.uti_alsofluids;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import gregtech.GTInternalTags;
import kpan.uti_alsofluids.proxy.CommonProxy;
import kpan.uti_alsofluids.util.handlers.RegistryHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

@Mod(
		modid = ModTagsGenerated.MOD_ID,
		name = ModTagsGenerated.MOD_NAME,
		version = ModTagsGenerated.VERSION,
		acceptableRemoteVersions = ModTagsGenerated.ACCEPTABLE_REMOTE_VERSIONS,
		dependencies = "required-client:untranslateditems@[1.0.0,);"
				+ "after:gregtech@[" + GTInternalTags.VERSION + ",);",
		guiFactory = ModTagsGenerated.ROOT_PACKAGE + ".config.ModGuiFactory"
)
public class ModMain {

	public static final Logger LOGGER = LogManager.getLogger(ModTagsGenerated.MOD_SHORT_NAME);

	@SidedProxy(clientSide = ModReference.CLIENT_PROXY_CLASS, serverSide = ModReference.COMMON_PROXY_CLASS)
	public static CommonProxy proxy;

	public static MinecraftServer server;

	@EventHandler
	public static void preInit(FMLPreInitializationEvent event) {
		RegistryHandler.preInitRegistries(event);
	}

	@EventHandler
	public static void init(FMLInitializationEvent event) { RegistryHandler.initRegistries(); }

	@EventHandler
	public static void postInit(FMLPostInitializationEvent event) { RegistryHandler.postInitRegistries(); }

	@EventHandler
	public static void serverInit(FMLServerStartingEvent event) { RegistryHandler.serverRegistries(event); }

	@EventHandler
	public static void onServerAboutToStart(FMLServerAboutToStartEvent event) {
		server = event.getServer();
	}

}
