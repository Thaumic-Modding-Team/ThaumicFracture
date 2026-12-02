package mod.emt.thaumicfracture.dimension.gen;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.dimension.world.*;
import mod.emt.thaumicfracture.utils.helpers.WorldHelper;
import mod.emt.thaumicfracture.utils.misc.OreGenObjectWrapper;
import mod.emt.thaumicfracture.utils.world.WorldSavedDataTF;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType.StoneType;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class WaysBetweenChunkGenerator implements IChunkGenerator {
    private final World world;
    private static final IBlockState BEDROCK = Blocks.BEDROCK.getDefaultState();
    private static final IBlockState CAVE_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.STONE_VOID);
    private static final IBlockState CRUSTED_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.STONE_CRUSTED);
    private static final IBlockState GLOWING_CRUSTED_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.STONE_CRUSTED_GLOWING);
    private final MapGenVoidCaves CAVES = new MapGenVoidCaves();
    private final MapGenCrustedChambers CHAMBERS = new MapGenCrustedChambers(CRUSTED_STONE, GLOWING_CRUSTED_STONE);
    private final CrystalGenerator CRYSTALS = new CrystalGenerator();
    private final MapGenObeliskRooms OBELISK_ROOMS = new MapGenObeliskRooms();
    private final UrnGenerator URNS = new UrnGenerator();

    public WaysBetweenChunkGenerator(World world) {
        this.world = world;
    }

    @Override
    public @NotNull Chunk generateChunk(int chunkX, int chunkZ) {
        ChunkPrimer primer = new ChunkPrimer();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                primer.setBlockState(x, 0, z, BEDROCK);

                for (int y = 1; y < this.world.getHeight() - 1; y++) {
                    primer.setBlockState(x, y, z, CAVE_STONE);
                }

                primer.setBlockState(x, this.world.getHeight() - 1, z, BEDROCK);
            }
        }

        // Carve out caves
        CAVES.generate(world, chunkX, chunkZ, primer);
        CHAMBERS.generate(world, chunkX, chunkZ, primer);
        OBELISK_ROOMS.generate(world, chunkX, chunkZ, primer);

        // Generate ore veins
        generateOres(primer, chunkX, chunkZ);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                primer.setBlockState(x, 0, z, BEDROCK);
                primer.setBlockState(x, this.world.getHeight() - 1, z, BEDROCK);
            }
        }

        Chunk chunk = new Chunk(world, primer, chunkX, chunkZ);
        Biome[] biomes = world.getBiomeProvider().getBiomes(null, chunkX * 16, chunkZ * 16, 16, 16);
        byte[] biomeArray = chunk.getBiomeArray();

        for (int i = 0; i < biomeArray.length; i++) {
            biomeArray[i] = (byte) Biome.getIdForBiome(biomes[i]);
        }

        chunk.generateSkylightMap();
        return chunk;
    }

    //TODO: Still rather WIP, we should see if it works how we want it or not
    private void generateOres(ChunkPrimer primer, int chunkX, int chunkZ) {
        List<OreGenObjectWrapper> wrappers = OreVeinGenerator.getOreGenSettings();
        Random random = new Random(world.getSeed() + chunkX * 341873128712L + chunkZ * 132897987541L);

        //TODO: Ore generation should fire the TerrainGen.generateOre() event
        for (OreGenObjectWrapper wrapper : wrappers) {
            if (wrapper.isInvalid()) {
                continue;
            }

            int veins = wrapper.getMinVeinsPerChunk() + random.nextInt(wrapper.getMaxVeinsPerChunk() - wrapper.getMinVeinsPerChunk() + 1);
            for (int i = 0; i < veins; i++) {
                if (random.nextFloat() >= wrapper.getVeinChance()) {
                    continue;
                }
                OreVeinGenerator.generate(this.world, primer, chunkX, chunkZ, random, wrapper.getRandomOre(random), CAVE_STONE, wrapper.getVeinSize(random), wrapper.getMinY(), wrapper.getMaxY());
            }
        }
    }

    @Override
    public void populate(int chunkX, int chunkZ) {
        Random random = new Random(world.getSeed());
        long xSeed = random.nextLong() / 2L * 2L + 1L;
        long zSeed = random.nextLong() / 2L * 2L + 1L;
        random.setSeed((chunkX * xSeed + chunkZ * zSeed) ^ world.getSeed());
        BlockPos position = new BlockPos(chunkX * 16, 0, chunkZ * 16);
        ForgeEventFactory.onChunkPopulate(true, this, world, random, chunkX, chunkZ, false);
        CHAMBERS.populate(world, chunkX, chunkZ);
        OBELISK_ROOMS.populate(world, chunkX, chunkZ);
        CRYSTALS.generate(world, random, position);
        URNS.generate(world, random, position);
        ForgeEventFactory.onChunkPopulate(false, this, world, random, chunkX, chunkZ, false);
    }

    @Override
    public boolean generateStructures(@NotNull Chunk chunk, int chunkX, int chunkZ) {
        return false;
    }

    @Override
    public @NotNull List<Biome.SpawnListEntry> getPossibleCreatures(@NotNull EnumCreatureType creatureType, @NotNull BlockPos pos) {
        return Collections.emptyList();
    }

    @Nullable
    @Override
    public BlockPos getNearestStructurePos(@NotNull World world, @NotNull String structureName, @NotNull BlockPos pos, boolean findUnexplored) {
        BlockPos closest = null;
        double distSq = Double.MAX_VALUE;
        WorldSavedDataTF data = WorldHelper.getWorldSaveDataTF(ConfigHandlerTF.theWaysBetween.dimensionId);
        if(data != null) {
            for(BlockPos structPos : data.getStructurePositions(structureName)) {
                if (closest == null) {
                    closest = structPos;
                    distSq = structPos.distanceSq(pos);
                } else {
                    double check = structPos.distanceSq(pos);
                    if(distSq > check) {
                        closest = structPos;
                        distSq = check;
                    }
                }
            }
        }
        return closest;
    }

    @Override
    public void recreateStructures(@NotNull Chunk chunk, int chunkX, int chunkZ) {
    }

    @Override
    public boolean isInsideStructure(@NotNull World world, @NotNull String structureName, @NotNull BlockPos pos) {
        return false;
    }
}