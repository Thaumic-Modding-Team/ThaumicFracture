package mod.emt.thaumicfracture.config;

import net.minecraftforge.common.config.Config;

public class ConfigHandlerTF {
    @Config.LangKey("config.thaumicfracture:the_ways_between")
    public static final TheWaysBetweenConfig theWaysBetween = new TheWaysBetweenConfig();

    public static class TheWaysBetweenConfig {
        @Config.RequiresMcRestart
        @Config.Name("Dimension Id")
        @Config.Comment("The dimension id for The Ways Between dimension.")
        public int dimensionId = 42;
    }
}
