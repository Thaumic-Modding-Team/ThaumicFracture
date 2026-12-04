package mod.emt.thaumicfracture.config;

import mod.emt.thaumicfracture.ThaumicFracture;
import net.minecraftforge.common.config.Config;

@Config(modid = ThaumicFracture.MOD_ID, name = ThaumicFracture.MOD_ID + "/" + ThaumicFracture.MOD_ID)
public class ConfigHandlerTF {
    @Config.RequiresMcRestart
    @Config.Name("Dimension Id")
    @Config.Comment("The dimension id for The Ways Between dimension.")
    public static int dimensionId = 42;

    @Config.RequiresMcRestart
    @Config.Name("Crusted Chambers: Frequency")
    @Config.Comment("The chance for Crusted Chambers to spawn.")
    @Config.RangeDouble(min = 0.0D, max = 1.0D)
    public static double crustedChambersFrequency = 0.025D;

    @Config.RequiresMcRestart
    @Config.Name("Crusted Chambers: Max Y")
    @Config.Comment("The maximum Y level for Crusted Chambers to spawn.")
    public static int crustedChambersMaxY = 128;

    @Config.RequiresMcRestart
    @Config.Name("Crusted Chambers: Min Y")
    @Config.Comment("The minimum Y level for Crusted Chambers to spawn.")
    public static int crustedChambersMinY = 20;

    @Config.RequiresMcRestart
    @Config.Name("Crystals: Max Clusters")
    @Config.Comment("The maximum amount of crystal clusters that spawn per chunk.")
    @Config.RangeInt(min = 0, max = 999)
    public static int crystalsMaxClusters = 6;

    @Config.RequiresMcRestart
    @Config.Name("Crystals: Max Radius")
    @Config.Comment("The maximum size of crystal clusters spawned.")
    @Config.RangeInt(min = 0, max = 999)
    public static int crystalsMaxRadius = 2;

    @Config.RequiresMcRestart
    @Config.Name("Crystals: Max Y")
    @Config.Comment("The maximum Y level for crystals to spawn.")
    public static int crystalsMaxY = 128;

    @Config.RequiresMcRestart
    @Config.Name("Crystals: Min Clusters")
    @Config.Comment("The minimum amount of crystal clusters that spawn per chunk.")
    @Config.RangeInt(min = 0, max = 999)
    public static int crystalsMinClusters = 3;

    @Config.RequiresMcRestart
    @Config.Name("Crystals: Max Radius")
    @Config.Comment("The minimum size of crystal clusters spawned.")
    @Config.RangeInt(min = 0, max = 999)
    public static int crystalsMinRadius = 1;

    @Config.RequiresMcRestart
    @Config.Name("Crystals: Min Y")
    @Config.Comment("The minimum Y level for crystals to spawn.")
    public static int crystalsMinY = 1;

    @Config.RequiresMcRestart
    @Config.Name("Crystals (Eldritch): Frequency")
    @Config.Comment("The chance for Strange Crystals to become Eldritch Void Crystals.")
    @Config.RangeDouble(min = 0.0D, max = 1.0D)
    public static double crystalsEldritchFrequency = 0.33;

    @Config.RequiresMcRestart
    @Config.Name("Crystals (Eldritch): Max Y")
    @Config.Comment("The maximum Y level for Eldritch Void Crystals to spawn.")
    public static int crystalsEldritchMaxY = 32;

    @Config.RequiresMcRestart
    @Config.Name("Crystals (Primordial): Frequency")
    @Config.Comment("The chance for Eldritch Void Crystals to become Primordial Void Crystals.")
    @Config.RangeDouble(min = 0.0D, max = 1.0D)
    public static double crystalsPrimordialFrequency = 0.1D;

    @Config.RequiresMcRestart
    @Config.Name("Portal Rooms: Distance Limit")
    @Config.Comment("The distance limit between each portal room spawned.")
    @Config.RangeInt(min = 0)
    public static int portalRoomsDistanceLimit = 96;

    @Config.RequiresMcRestart
    @Config.Name("Portal Rooms: Frequency")
    @Config.Comment("The chance for portal rooms to spawn.")
    @Config.RangeDouble(min = 0.0D, max = 1.0D)
    public static double portalRoomsFrequency = 0.04D;

    @Config.RequiresMcRestart
    @Config.Name("Portal Rooms: Max Y")
    @Config.Comment("The maximum Y level for portal rooms to spawn.")
    public static int portalRoomsMaxY = 240;

    @Config.RequiresMcRestart
    @Config.Name("Portal Rooms: Min Y")
    @Config.Comment("The minimum Y level for portal rooms to spawn.")
    public static int portalRoomsMinY = 220;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Common): Frequency")
    @Config.Comment("The chance for common urns to spawn.")
    @Config.RangeDouble(min = 0.0D, max = 1.0D)
    public static double urnsCommonFrequency = 0.1D;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Common): Frequency Depth Bonus")
    @Config.Comment({"The maximum additional chance for common urns to spawn when going a deeper Y level.", "The deeper Y level you go, the higher the bonus becomes."})
    @Config.RangeDouble(min = 0.0D, max = 1.0D)
    public static double urnsCommonFrequencyDepthBonus = 0.4D;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Common): Max Y")
    @Config.Comment("The maximum Y level for common urns to spawn.")
    public static int urnsCommonMaxY = 192;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Common): Min Y")
    @Config.Comment("The minimum Y level for common urns to spawn.")
    public static int urnsCommonMinY = 96;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Rare): Frequency")
    @Config.Comment("The chance for common urns to become rare.")
    @Config.RangeDouble(min = 0.0D, max = 1.0D)
    public static double urnsRareFrequency = 0.03D;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Rare): Max Y")
    @Config.Comment("The maximum Y level for rare urns to spawn.")
    public static int urnsRareMaxY = 64;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Rare): Min Y")
    @Config.Comment("The minimum Y level for rare urns to spawn.")
    public static int urnsRareMinY = 1;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Uncommon): Frequency")
    @Config.Comment("The chance for common urns to become uncommon.")
    @Config.RangeDouble(min = 0.0D, max = 1.0D)
    public static double urnsUncommonFrequency = 0.17D;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Uncommon): Max Y")
    @Config.Comment("The maximum Y level for uncommon urns to spawn.")
    public static int urnsUncommonMaxY = 128;

    @Config.RequiresMcRestart
    @Config.Name("Urns (Uncommon): Min Y")
    @Config.Comment("The minimum Y level for uncommon urns to spawn.")
    public static int urnsUncommonMinY = 1;
}
