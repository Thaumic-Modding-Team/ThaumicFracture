package mod.emt.thaumicfracture.config;

import mod.emt.thaumicfracture.ThaumicFracture;
import net.minecraftforge.common.config.Config;

@Config(modid = ThaumicFracture.MOD_ID, name = ThaumicFracture.MOD_ID + "/" + ThaumicFracture.MOD_ID)
public class ConfigHandlerTF {
    @Config.RequiresMcRestart
    @Config.Name("Dimension Id")
    @Config.Comment("The dimension id for The Ways Between dimension.")
    public static int dimensionId = 42;
}
