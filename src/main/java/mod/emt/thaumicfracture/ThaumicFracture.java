package mod.emt.thaumicfracture;

import mod.emt.thaumicfracture.commands.CommandThaumicFracture;
import mod.emt.thaumicfracture.config.ConfigParser;
import mod.emt.thaumicfracture.proxy.CommonProxy;
import mod.emt.thaumicfracture.registry.CreativeTabsTF;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
        modid = ThaumicFracture.MOD_ID,
        name = ThaumicFracture.MOD_NAME,
        version = ThaumicFracture.MOD_VERSION,
        dependencies = ThaumicFracture.DEPENDENCIES
)
public class ThaumicFracture {
    public static final String MOD_ID = Tags.MOD_ID;
    public static final String MOD_NAME = Tags.MOD_NAME;
    public static final String MOD_VERSION = Tags.VERSION;
    public static final String DEPENDENCIES = "required-after:thaumcraft" +
            ";required-after:thaumicapi@[1.3.0,)" +
            ";required-after:thaumicaugmentation";

    public static final String CLIENT_PROXY = "mod.emt.thaumicfracture.proxy.ClientProxy";
    public static final String COMMON_PROXY = "mod.emt.thaumicfracture.proxy.CommonProxy";

    public static final CreativeTabs tabTF = new CreativeTabsTF(CreativeTabs.CREATIVE_TAB_ARRAY.length, "ThaumicFractureTab");

    public static final Logger LOGGER = LogManager.getLogger(ThaumicFracture.MOD_NAME);

    @Mod.Instance(MOD_ID)
    public static ThaumicFracture instance;

    @SidedProxy(clientSide = CLIENT_PROXY, serverSide = COMMON_PROXY)
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOGGER.info("Starting " + MOD_NAME);
        ConfigParser.setConfigDirectory(event.getModConfigurationDirectory());
        ConfigParser.initConfig();
        proxy.preInit();
        LOGGER.debug("Finished preInit phase.");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
        LOGGER.debug("Finished init phase.");
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit();
        LOGGER.debug("Finished postInit phase.");
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandThaumicFracture());
    }
}
