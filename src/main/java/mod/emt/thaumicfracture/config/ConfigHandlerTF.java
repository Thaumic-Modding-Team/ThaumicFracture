package mod.emt.thaumicfracture.config;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.utils.libs.LibNames;
import net.minecraftforge.common.config.Config;

@Config(modid = ThaumicFracture.MOD_ID, name = ThaumicFracture.MOD_ID + "/" + ThaumicFracture.MOD_ID)
public class ConfigHandlerTF {
    @Config.LangKey("config.thaumicfracture:decorations")
    public static final DecorationsConfig decorations = new DecorationsConfig();
    @Config.LangKey("config.thaumicfracture:encounters")
    public static final EncounterConfig encounters = new EncounterConfig();
    @Config.LangKey("config.thaumicfracture:settings")
    public static final DimensionSettingsConfig settings = new DimensionSettingsConfig();
    @Config.LangKey("config.thaumicfracture:structures")
    public static final StructuresConfig structures = new StructuresConfig();

    public static class DecorationsConfig {
        @Config.LangKey("config.thaumicfracture:crystal_clusters")
        public final CrystalClustersConfig crystalClusters = new CrystalClustersConfig();
        @Config.LangKey("config.thaumicfracture:urns")
        public final UrnConfig urns = new UrnConfig();

        public static class CrystalClustersConfig {
            @Config.RequiresMcRestart
            @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
            @Config.Name("[00] Crystals: Min Y")
            @Config.Comment("The minimum Y level for crystals to spawn.")
            public int crystalsMinY = 1;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
            @Config.Name("[01] Crystals: Max Y")
            @Config.Comment("The maximum Y level for crystals to spawn.")
            public int crystalsMaxY = 128;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 0, max = 999)
            @Config.Name("[02] Crystals: Min Clusters")
            @Config.Comment("The minimum amount of crystal clusters that spawn per chunk.")
            public int crystalsMinClusters = 3;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 0, max = 999)
            @Config.Name("[03] Crystals: Max Clusters")
            @Config.Comment("The maximum amount of crystal clusters that spawn per chunk.")
            public int crystalsMaxClusters = 6;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 0, max = 999)
            @Config.Name("[04] Crystals: Max Radius")
            @Config.Comment("The minimum size of crystal clusters spawned.")
            public int crystalsMinRadius = 1;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 0, max = 999)
            @Config.Name("[05] Crystals: Max Radius")
            @Config.Comment("The maximum size of crystal clusters spawned.")
            public int crystalsMaxRadius = 2;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
            @Config.Name("[06] Crystals (Eldritch): Max Y")
            @Config.Comment("The maximum Y level for Eldritch Void Crystals to spawn.")
            public int crystalsEldritchMaxY = 32;

            @Config.RequiresMcRestart
            @Config.RangeDouble(min = 0, max = 1.0)
            @Config.Name("[07] Crystals (Eldritch): Frequency")
            @Config.Comment("The chance for Strange Crystals to become Eldritch Void Crystals.")
            public double crystalsEldritchFrequency = 0.33;

            @Config.RequiresMcRestart
            @Config.RangeDouble(min = 0, max = 1.0)
            @Config.Name("[08] Crystals (Primordial): Frequency")
            @Config.Comment("The chance for Eldritch Void Crystals to become Primordial Void Crystals.")
            public double crystalsPrimordialFrequency = 0.1;
        }

        public static class UrnConfig {
            @Config.RequiresMcRestart
            @Config.RangeDouble(min = 0, max = 1.0)
            @Config.Name("[00] Urn Depth Bonus")
            @Config.Comment({
                    "The maximum additional chance for urns to spawn when going a deeper Y level.",
                    "The deeper Y level you go, the higher the bonus becomes."
            })
            public double urnsCommonFrequencyDepthBonus = 0.4;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
            @Config.Name("[01] Urns (Common): Min Y")
            @Config.Comment("The minimum Y level for common urns to spawn.")
            public int urnsCommonMinY = 96;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
            @Config.Name("[02] Urns (Common): Max Y")
            @Config.Comment("The maximum Y level for common urns to spawn.")
            public int urnsCommonMaxY = 192;

            @Config.RequiresMcRestart
            @Config.RangeDouble(min = 0, max = 1.0)
            @Config.Name("[03] Urns (Common): Frequency")
            @Config.Comment("The chance for common urns to spawn.")
            public double urnsCommonFrequency = 0.1;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
            @Config.Name("[04] Urns (Uncommon): Min Y")
            @Config.Comment("The minimum Y level for uncommon urns to spawn.")
            public int urnsUncommonMinY = 1;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
            @Config.Name("[05] Urns (Uncommon): Max Y")
            @Config.Comment("The maximum Y level for uncommon urns to spawn.")
            public int urnsUncommonMaxY = 128;

            @Config.RequiresMcRestart
            @Config.RangeDouble(min = 0, max = 1.0)
            @Config.Name("[06] Urns (Uncommon): Frequency")
            @Config.Comment("The chance for common urns to become uncommon.")
            public double urnsUncommonFrequency = 0.17;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
            @Config.Name("[07] Urns (Rare): Min Y")
            @Config.Comment("The minimum Y level for rare urns to spawn.")
            public int urnsRareMinY = 1;

            @Config.RequiresMcRestart
            @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
            @Config.Name("[08] Urns (Rare): Max Y")
            @Config.Comment("The maximum Y level for rare urns to spawn.")
            public int urnsRareMaxY = 64;

            @Config.RequiresMcRestart
            @Config.RangeDouble(min = 0, max = 1.0)
            @Config.Name("[09] Urns (Rare): Frequency")
            @Config.Comment("The chance for common urns to become rare.")
            public double urnsRareFrequency = 0.03;
        }
    }

    public static class DimensionSettingsConfig {
        @Config.RequiresMcRestart
        @Config.Name("[00] Dimension Id")
        @Config.Comment("The dimension id for The Ways Between dimension.")
        public int dimensionId = 42;
    }

    public static class EncounterConfig {
        @Config.RangeDouble(min = 0, max = 1.0)
        @Config.Name("Eldritch Crab: Urn Rarity Multiplier")
        @Config.Comment("The increased chance an Eldritch Crab will spawn when breaking an urn based on urn rarity.")
        public double eldritchCrabRarityMultiplier = 0.05;

        @Config.RangeDouble(min = 0, max = 1.0)
        @Config.Name("Eldritch Crab: Depth Multiplier")
        @Config.Comment("The increased chance an Eldritch Crab will spawn based on dimension depth.")
        public double eldritchCrabDepthMultiplier = 0.4;

        @Config.RangeDouble(min = 0, max = 1.0)
        @Config.Name("Primal Wisp: Spawn Chance")
        @Config.Comment({
                "The chance a Primal Wisp will spawn instead of a primal pearl when breaking a Primal Void Crystal",
                "without silk touch."
        })
        public double primalWispChance = 0.25;
    }

    public static class StructuresConfig {
        @Config.RequiresMcRestart
        @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
        @Config.Name("[00] Portal Rooms: Min Y")
        @Config.Comment("The minimum Y level for portal rooms to spawn.")
        public int portalRoomsMinY = 220;

        @Config.RequiresMcRestart
        @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
        @Config.Name("[01] Portal Rooms: Max Y")
        @Config.Comment("The maximum Y level for portal rooms to spawn.")
        public int portalRoomsMaxY = 240;

        @Config.RequiresMcRestart
        @Config.RangeDouble(min = 0, max = 1.0)
        @Config.Name("[02] Portal Rooms: Frequency")
        @Config.Comment("The chance for portal rooms to spawn.")
        public double portalRoomsFrequency = 0.04;

        @Config.RequiresMcRestart
        @Config.RangeInt(min = 0, max = 1000)
        @Config.Name("[03] Portal Rooms: Distance Limit")
        @Config.Comment("The distance limit between each portal room spawned.")
        public int portalRoomsDistanceLimit = 96;

        @Config.RequiresMcRestart
        @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
        @Config.Name("[04] Crusted Chambers: Min Y")
        @Config.Comment("The minimum Y level for Crusted Chambers to spawn.")
        public int crustedChambersMinY = 20;

        @Config.RequiresMcRestart
        @Config.RangeInt(min = 1, max = LibNames.DIMENSION_HEIGHT)
        @Config.Name("[05] Crusted Chambers: Max Y")
        @Config.Comment("The maximum Y level for Crusted Chambers to spawn.")
        public int crustedChambersMaxY = 128;

        @Config.RequiresMcRestart
        @Config.RangeDouble(min = 0, max = 1.0)
        @Config.Name("[06] Crusted Chambers: Frequency")
        @Config.Comment("The chance for Crusted Chambers to spawn.")
        public double crustedChambersFrequency = 0.025;
    }
}
