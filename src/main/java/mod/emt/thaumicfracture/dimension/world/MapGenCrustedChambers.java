package mod.emt.thaumicfracture.dimension.world;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IDirectionalBlock;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskPart;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskPart.ObeliskPart;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType.ObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType.StoneType;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType.UrnType;
import thecodex6824.thaumicaugmentation.common.entity.EntityAutocasterEldritch;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MapGenCrustedChambers extends MapGenBase {
    private static final IBlockState AIR = Blocks.AIR.getDefaultState();
    private static final IBlockState VOID_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.STONE_VOID);

    // Chamber Frequency
    private static final float CHAMBER_CHANCE = (float) ConfigHandlerTF.structures.crustedChambersFrequency;

    // Chamber Height Limits
    private static final int MIN_Y = ConfigHandlerTF.structures.crustedChambersMinY;
    private static final int MAX_Y = ConfigHandlerTF.structures.crustedChambersMaxY;

    // Chamber Entrances
    private static final int MIN_ENTRANCES = 1;
    private static final int MAX_ENTRANCES = 2;

    private static final int MAX_ENTRANCE_LENGTH = 48;
    private static final int ENTRANCE_DETECTION = 32;
    private static final double ENTRANCE_RADIUS = 2.5D;

    // Chamber Size
    private static final int MIN_RADIUS = 8;
    private static final int MAX_RADIUS = 16;
    private static final int MIN_HEIGHT = 5;
    private static final int MAX_HEIGHT = 9;

    // Chamber Walls
    private static final double OUTER_SHELL_SIZE = 2.5D;
    private static final double SHELL_SIZE = 1.5D;
    private static final float GLOWING_CHANCE = 0.08F;

    // Chamber Vents
    private static final int MIN_VENTS = 5;
    private static final int MAX_VENTS = 8;

    // Chamber Crystals
    private static final int CRYSTAL_CLUSTER_ATTEMPTS = 20;
    private static final int MIN_CRYSTAL_CLUSTERS = 12;
    private static final int MAX_CRYSTAL_CLUSTERS = 20;

    private static final int MIN_CRYSTAL_RADIUS = 1;
    private static final int MAX_CRYSTAL_RADIUS = 3;

    // Chamber Urns
    private static final int MIN_COMMON_URNS = 6;
    private static final int MAX_COMMON_URNS = 10;

    private static final int MIN_UNCOMMON_URNS = 3;
    private static final int MAX_UNCOMMON_URNS = 5;

    private static final float RARE_URN_CHANCE = 0.4F;

    // Decoration Density
    private static final double MIN_DECORATION_SCALE = 0.5D;
    private static final double MAX_DECORATION_SCALE = 2.0D;

    // Decoration Settings
    private static final int DECORATION_RANGE = 2;
    private static final int MAX_DECORATION_ATTEMPTS = 256;

    // Ancient Obelisk
    private static final float OBELISK_CHANCE = 0.5F;
    private static final int OBELISK_HEIGHT = 5;

    // Eldritch Autocasters
    private static final float AUTOCASTER_CHANCE = 0.5F;
    private static final int MAX_AUTOCASTERS = 5;

    private static final EnumFacing[] AUTOCASTER_SIDES = {
            EnumFacing.NORTH,
            EnumFacing.SOUTH,
            EnumFacing.EAST,
            EnumFacing.WEST,
            EnumFacing.UP
    };

    private final IBlockState crustedStone;
    private final IBlockState glowingCrustedStone;

    public MapGenCrustedChambers(IBlockState crustedStone, IBlockState glowingCrustedStone) {
        this.crustedStone = crustedStone;
        this.glowingCrustedStone = glowingCrustedStone;
        range = (int) Math.ceil((MAX_RADIUS + SHELL_SIZE + OUTER_SHELL_SIZE + MAX_ENTRANCE_LENGTH + ENTRANCE_RADIUS * 2.0D) / 16.0D);
    }

    @Override
    public void generate(@NotNull World world, int chunkX, int chunkZ, @NotNull ChunkPrimer primer) {
        for (int offsetX = -range; offsetX <= range; offsetX++) {
            for (int offsetZ = -range; offsetZ <= range; offsetZ++) {
                int originX = chunkX + offsetX;
                int originZ = chunkZ + offsetZ;

                Chamber chamber = getChamber(world, originX, originZ);
                if (chamber == null) {
                    continue;
                }

                carveChamber(world, primer, chunkX, chunkZ, chamber.centerX, chamber.centerY, chamber.centerZ, chamber.radiusX, chamber.radiusY, chamber.radiusZ);
                carveEntrances(world, primer, chunkX, chunkZ, chamber.centerX, chamber.centerZ, chamber.entrances);
            }
        }
    }

    public void populate(World world, int chunkX, int chunkZ) {
        if (world.isRemote) {
            return;
        }

        for (int offsetX = -DECORATION_RANGE; offsetX <= DECORATION_RANGE; offsetX++) {
            for (int offsetZ = -DECORATION_RANGE; offsetZ <= DECORATION_RANGE; offsetZ++) {
                Chamber chamber = getChamber(world, chunkX + offsetX, chunkZ + offsetZ);

                if (chamber == null) {
                    continue;
                }

                decorateChamber(world, chunkX, chunkZ, chamber);
            }
        }
    }

    @Nullable
    protected Chamber getChamber(World world, int originX, int originZ) {
        Random rand = getChamberRandom(world, originX, originZ);

        if (rand.nextFloat() >= CHAMBER_CHANCE) {
            return null;
        }

        int centerX = originX * 16 + rand.nextInt(16);
        int centerZ = originZ * 16 + rand.nextInt(16);
        int centerY = MIN_Y + rand.nextInt(MAX_Y - MIN_Y + 1);
        int radiusX = MIN_RADIUS + rand.nextInt(MAX_RADIUS - MIN_RADIUS + 1);
        int radiusZ = MIN_RADIUS + rand.nextInt(MAX_RADIUS - MIN_RADIUS + 1);
        int radiusY = MIN_HEIGHT + rand.nextInt(MAX_HEIGHT - MIN_HEIGHT + 1);

        List<Entrance> entrances = findEntrances(world, centerX, centerY, centerZ, radiusX, radiusY, radiusZ);
        if (entrances.isEmpty()) {
            return null;
        }

        return new Chamber(centerX, centerY, centerZ, radiusX, radiusY, radiusZ, entrances);
    }

    protected void carveChamber(World world, ChunkPrimer primer, int chunkX, int chunkZ, int centerX, int centerY, int centerZ, int radiusX, int radiusY, int radiusZ) {
        double totalShell = SHELL_SIZE + OUTER_SHELL_SIZE;
        int minY = Math.max(6, centerY - radiusY - (int) Math.ceil(totalShell));
        int maxY = Math.min(world.getActualHeight() - 6 - 1, centerY + radiusY + (int) Math.ceil(totalShell));

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int realX = chunkX * 16 + x;
                int realZ = chunkZ * 16 + z;

                for (int y = minY; y <= maxY; y++) {
                    IBlockState state = primer.getBlockState(x, y, z);

                    if (!canReplaceBlock(state) && state.getBlock() != Blocks.AIR) {
                        continue;
                    }

                    double dx = realX - centerX;
                    double dy = y - centerY;
                    double dz = realZ - centerZ;
                    double innerDistance = square(dx / radiusX) + square(dy / radiusY) + square(dz / radiusZ);
                    double crustedDistance = square(dx / (radiusX + SHELL_SIZE)) + square(dy / (radiusY + SHELL_SIZE)) + square(dz / (radiusZ + SHELL_SIZE));
                    double outerDistance = square(dx / (radiusX + totalShell)) + square(dy / (radiusY + totalShell)) + square(dz / (radiusZ + totalShell));

                    if (innerDistance <= 1.0D) {
                        primer.setBlockState(x, y, z, AIR);
                    } else if (crustedDistance <= 1.0D) {
                        primer.setBlockState(x, y, z, getCrustedState(world, realX, y, realZ));
                    } else if (outerDistance <= 1.0D) {
                        primer.setBlockState(x, y, z, VOID_STONE);
                    }
                }
            }
        }
    }

    protected List<Entrance> findEntrances(World world, int centerX, int centerY, int centerZ, int radiusX, int radiusY, int radiusZ) {
        Random rand = new Random(world.getSeed() ^ (centerX * 341873128712L) ^ (centerY * 42317861L) ^ (centerZ * 132897987541L) ^ 927451L);
        int entrances = randomBetween(rand, MIN_ENTRANCES, MAX_ENTRANCES);
        double startAngle = rand.nextDouble() * Math.PI * 2.0D;
        List<Entrance> candidates = new ArrayList<>();

        for (int i = 0; i < ENTRANCE_DETECTION; i++) {
            double angle = startAngle + (Math.PI * 2.0D / ENTRANCE_DETECTION) * i;
            Entrance entrance = findEntrance(world, centerX, centerY, centerZ, radiusX, radiusY, radiusZ, angle);

            if (entrance != null) {
                candidates.add(entrance);
            }
        }

        candidates.sort(Comparator.comparingDouble(entrance -> entrance.end - entrance.start));
        List<Entrance> selected = new ArrayList<>();

        for (Entrance entrance : candidates) {
            boolean tooClose = false;

            for (Entrance other : selected) {
                double difference = Math.abs(entrance.angle - other.angle);
                difference = Math.min(difference, Math.PI * 2.0D - difference);
                if (difference < Math.PI / 2.0D) {
                    tooClose = true;
                    break;
                }
            }

            if (tooClose) {
                continue;
            }

            selected.add(entrance);

            if (selected.size() >= entrances) {
                break;
            }
        }

        return selected;
    }

    @Nullable
    protected Entrance findEntrance(World world, int centerX, int centerY, int centerZ, int radiusX, int radiusY, int radiusZ, double angle) {
        double dirX = Math.cos(angle);
        double dirZ = Math.sin(angle);
        double totalShell = SHELL_SIZE + OUTER_SHELL_SIZE;
        double innerRadius = 1.0D / Math.sqrt(square(dirX / radiusX) + square(dirZ / radiusZ));
        double outerRadius = 1.0D / Math.sqrt(square(dirX / (radiusX + totalShell)) + square(dirZ / (radiusZ + totalShell)));
        int entranceY = centerY - radiusY / 2;
        double start = innerRadius * 0.5D;
        double searchStart = outerRadius + ENTRANCE_RADIUS;
        double searchEnd = searchStart + MAX_ENTRANCE_LENGTH;

        for (double distance = searchStart; distance <= searchEnd; distance += 1.0D) {
            int x = (int) Math.round(centerX + dirX * distance);
            int z = (int) Math.round(centerZ + dirZ * distance);

            if (isValidCaveOpening(world, x, entranceY, z)) {
                return new Entrance(angle, start, distance, entranceY);
            }
        }

        return null;
    }

    protected boolean isValidCaveOpening(World world, int x, int y, int z) {
        return MapGenVoidCaves.isCaveAt(world, x, y, z) && MapGenVoidCaves.isCaveAt(world, x, y + 1, z) && MapGenVoidCaves.isCaveAt(world, x, y - 1, z);
    }

    protected void carveEntrances(World world, ChunkPrimer primer, int chunkX, int chunkZ, int centerX, int centerZ, List<Entrance> entrances) {
        for (Entrance entrance : entrances) {
            double dirX = Math.cos(entrance.angle);
            double dirZ = Math.sin(entrance.angle);

            for (double distance = entrance.start; distance < entrance.end; distance += 0.5D) {
                double x = centerX + dirX * distance;
                double z = centerZ + dirZ * distance;
                carveEntranceSection(world, primer, chunkX, chunkZ, x, entrance.y, z);
            }

            carveEntranceSection(world, primer, chunkX, chunkZ, centerX + dirX * entrance.end, entrance.y, centerZ + dirZ * entrance.end);
        }
    }

    protected void carveEntranceSection(World world, ChunkPrimer primer, int chunkX, int chunkZ, double centerX, double centerY, double centerZ) {
        int minX = Math.max(0, (int) Math.floor(centerX - ENTRANCE_RADIUS) - chunkX * 16);
        int maxX = Math.min(15, (int) Math.ceil(centerX + ENTRANCE_RADIUS) - chunkX * 16);
        int minZ = Math.max(0, (int) Math.floor(centerZ - ENTRANCE_RADIUS) - chunkZ * 16);
        int maxZ = Math.min(15, (int) Math.ceil(centerZ + ENTRANCE_RADIUS) - chunkZ * 16);
        int minY = Math.max(6, (int) Math.floor(centerY - ENTRANCE_RADIUS));
        int maxY = Math.min(world.getActualHeight() - 6 - 1, (int) Math.ceil(centerY + ENTRANCE_RADIUS));

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    double dx = chunkX * 16 + x - centerX;
                    double dy = y - centerY;
                    double dz = chunkZ * 16 + z - centerZ;
                    double distance = square(dx) + square(dy) + square(dz);

                    if (distance > square(ENTRANCE_RADIUS)) {
                        continue;
                    }

                    IBlockState state = primer.getBlockState(x, y, z);
                    if (canReplaceBlock(state) || isCrustedStone(state)) {
                        primer.setBlockState(x, y, z, AIR);
                    }
                }
            }
        }
    }

    protected void decorateChamber(World world, int chunkX, int chunkZ, Chamber chamber) {
        Random rand = getDecorationRandom(world, chamber);
        List<Decoration> decorations = new ArrayList<>();
        Set<BlockPos> occupied = new HashSet<>();

        if (shouldGenerateObelisk(world, chamber)) {
            reserveObelisk(chamber, occupied);

            BlockPos hole = getObeliskPosition(chamber);
            if (isInPopulationRegion(hole, chunkX, chunkZ)) {
                generateObelisk(world, chamber);
            }

            generateAutocasters(world, chunkX, chunkZ, chamber, occupied);
        } else {
            patchChamberHoles(world, chunkX, chunkZ, chamber, occupied);
        }

        generateVents(rand, chamber, decorations, occupied);
        generateUrns(rand, chamber, decorations, occupied);
        generateCrystals(rand, chamber, decorations, occupied);

        for (Decoration decoration : decorations) {
            if (!isInPopulationRegion(decoration.pos, chunkX, chunkZ)) {
                continue;
            }

            placeDecoration(world, decoration);
        }
    }

    protected boolean isInPopulationRegion(BlockPos pos, int chunkX, int chunkZ) {
        int minX = chunkX * 16 + 8;
        int minZ = chunkZ * 16 + 8;
        return pos.getX() >= minX && pos.getX() < minX + 16 && pos.getZ() >= minZ && pos.getZ() < minZ + 16;
    }

    protected boolean shouldGenerateObelisk(World world, Chamber chamber) {
        Random rand = new Random(world.getSeed() ^ (chamber.centerX * 341873128712L) ^ (chamber.centerY * 42317861L) ^ (chamber.centerZ * 132897987541L) ^ 837291L);
        return rand.nextFloat() < OBELISK_CHANCE;
    }

    protected BlockPos getObeliskPosition(Chamber chamber) {
        return new BlockPos(chamber.centerX, chamber.centerY - chamber.radiusY, chamber.centerZ);
    }

    protected void reserveObelisk(Chamber chamber, Set<BlockPos> occupied) {
        BlockPos hole = getObeliskPosition(chamber);

        for (int y = 0; y <= OBELISK_HEIGHT + 1; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos pos = hole.add(x, y, z);

                    if (isInsideChamber(chamber, pos)) {
                        occupied.add(pos);
                    }
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    protected void generateObelisk(World world, Chamber chamber) {
        BlockPos hole = getObeliskPosition(chamber);
        BlockPos capstone = hole.up();
        BlockPos obelisk = capstone.up();

        if (!isCrustedStone(world.getBlockState(hole.down()))) {
            return;
        }

        for (int i = 0; i <= OBELISK_HEIGHT + 1; i++) {
            BlockPos pos = hole.up(i);

            if (!world.isBlockLoaded(pos) || !world.isAirBlock(pos)) {
                return;
            }
        }

        world.setBlockState(hole, crustedStone, 2);
        world.setBlockState(capstone, TABlocks.CAPSTONE.getStateFromMeta(3), 2);
        IBlockState obeliskState = TABlocks.OBELISK.getDefaultState().withProperty(IObeliskType.OBELISK_TYPE, ObeliskType.ANCIENT);

        for (int i = 0; i < OBELISK_HEIGHT; i++) {
            ObeliskPart part;

            if (i == 0 || i == OBELISK_HEIGHT - 1) {
                part = ObeliskPart.CAP;
            } else if (i == OBELISK_HEIGHT / 2) {
                part = ObeliskPart.MIDDLE;
            } else {
                part = ObeliskPart.INNER;
            }

            world.setBlockState(obelisk.up(i), obeliskState.withProperty(IObeliskPart.OBELISK_PART, part), 2);
        }
    }

    protected void generateAutocasters(World world, int chunkX, int chunkZ, Chamber chamber, Set<BlockPos> occupied) {
        Random rand = getAutocasterRandom(world, chamber);
        List<EnumFacing> candidates = new ArrayList<>();
        List<EnumFacing> selected = new ArrayList<>();

        for (EnumFacing side : AUTOCASTER_SIDES) {
            BlockPos pos = getAutocasterPosition(chamber, side);
            BlockPos support = pos.offset(side);
            BlockPos front = pos.offset(side.getOpposite());

            if (isNearEntrance(chamber, pos, 1.0D) || isNearEntrance(chamber, support, 0.0D) || !isChamberLining(chamber, support)
                    || occupied.contains(pos) || occupied.contains(front)) {
                continue;
            }

            candidates.add(side);
        }

        Collections.shuffle(candidates, rand);

        for (EnumFacing side : candidates) {
            if (selected.size() >= MAX_AUTOCASTERS) {
                break;
            }

            if (rand.nextFloat() < AUTOCASTER_CHANCE) {
                selected.add(side);
            }
        }

        // At least one autocaster at minimum
        if (selected.isEmpty() && !candidates.isEmpty()) {
            selected.add(candidates.get(0));
        }

        for (EnumFacing side : candidates) {
            BlockPos pos = getAutocasterPosition(chamber, side);
            EnumFacing facing = side.getOpposite();

            occupied.add(pos);

            boolean spawn = selected.contains(side);
            if (spawn) {
                occupied.add(pos.offset(facing));
            }

            if (!isInPopulationRegion(pos, chunkX, chunkZ) || spawn && spawnAutocaster(world, pos, facing)) {
                continue;
            }

            patchAutocasterHole(world, chamber, pos, side);
        }
    }

    protected boolean spawnAutocaster(World world, BlockPos pos, EnumFacing facing) {
        BlockPos support = pos.offset(facing.getOpposite());
        BlockPos front = pos.offset(facing);

        if (world.isRemote || !world.isBlockLoaded(pos) || !world.isBlockLoaded(support)
                || !world.isBlockLoaded(front) || !world.isAirBlock(pos) || !world.isAirBlock(front)) {
            return false;
        }

        IBlockState supportState = world.getBlockState(support);
        if (!isCrustedStone(supportState) || !supportState.isSideSolid(world, support, facing) || !world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos)).isEmpty()) {
            return false;
        }

        EntityAutocasterEldritch entity = new EntityAutocasterEldritch(world);
        entity.setPosition(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        entity.setFacing(facing);

        if (MinecraftForge.EVENT_BUS.post(new LivingSpawnEvent.SpecialSpawn(entity, world, (float) entity.posX, (float) entity.posY, (float) entity.posZ, null))) {
            return false;
        }

        entity.onInitialSpawn(world.getDifficultyForLocation(pos), null, true);
        entity.enablePersistence();
        return world.spawnEntity(entity);
    }

    protected void patchChamberHoles(World world, int chunkX, int chunkZ, Chamber chamber, Set<BlockPos> occupied) {
        for (EnumFacing side : EnumFacing.values()) {
            BlockPos pos = getAutocasterPosition(chamber, side);

            if (isNearEntrance(chamber, pos, 1.0D) || !isChamberLining(chamber, pos.offset(side))) {
                continue;
            }

            occupied.add(pos);

            if (!isInPopulationRegion(pos, chunkX, chunkZ)) {
                continue;
            }

            patchAutocasterHole(world, chamber, pos, side);
        }
    }

    protected void patchAutocasterHole(World world, Chamber chamber, BlockPos pos, EnumFacing side) {
        BlockPos support = pos.offset(side);

        if (!world.isBlockLoaded(pos) || !world.isBlockLoaded(support) || isNearEntrance(chamber, pos, 1.0D)
                || !world.isAirBlock(pos) || !isCrustedStone(world.getBlockState(support)) || !world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos)).isEmpty()) {
            return;
        }

        world.setBlockState(pos, crustedStone, 2);
    }

    protected BlockPos getAutocasterPosition(Chamber chamber, EnumFacing side) {
        return new BlockPos(chamber.centerX + side.getXOffset() * chamber.radiusX, chamber.centerY + side.getYOffset() * chamber.radiusY, chamber.centerZ + side.getZOffset() * chamber.radiusZ);
    }

    protected double getDecorationScale(Chamber chamber) {
        double averageRadius = (MIN_RADIUS + MAX_RADIUS) / 2.0D;
        double averageHeight = (MIN_HEIGHT + MAX_HEIGHT) / 2.0D;
        double averageArea = getSurfaceArea(averageRadius, averageHeight, averageRadius);
        double chamberArea = getSurfaceArea(chamber.radiusX, chamber.radiusY, chamber.radiusZ);
        double scale = chamberArea / averageArea;
        return Math.max(MIN_DECORATION_SCALE, Math.min(MAX_DECORATION_SCALE, scale));
    }

    protected double getSurfaceArea(double radiusX, double radiusY, double radiusZ) {
        double p = 1.6075D;
        return 4.0D * Math.PI * Math.pow((Math.pow(radiusX * radiusY, p) + Math.pow(radiusX * radiusZ, p) + Math.pow(radiusY * radiusZ, p)) / 3.0D, 1.0D / p);
    }

    protected int getScaledCount(Random rand, Chamber chamber, int min, int max) {
        double scale = getDecorationScale(chamber);
        int scaledMin = Math.max(1, (int) Math.round(min * scale));
        int scaledMax = Math.max(scaledMin, (int) Math.round(max * scale));
        return randomBetween(rand, scaledMin, scaledMax);
    }

    protected void generateVents(Random rand, Chamber chamber, List<Decoration> decorations, Set<BlockPos> occupied) {
        int count = getScaledCount(rand, chamber, MIN_VENTS, MAX_VENTS);

        for (int i = 0; i < count; i++) {
            Decoration decoration = findDecoration(rand, chamber, TABlocks.CRAB_VENT.getDefaultState(), false, occupied);

            if (decoration != null) {
                decorations.add(decoration);
                occupied.add(decoration.pos);
                occupied.add(decoration.pos.offset(decoration.facing));
            }
        }
    }

    protected void generateUrns(Random rand, Chamber chamber, List<Decoration> decorations, Set<BlockPos> occupied) {
        int common = getScaledCount(rand, chamber, MIN_COMMON_URNS, MAX_COMMON_URNS);
        int uncommon = getScaledCount(rand, chamber, MIN_UNCOMMON_URNS, MAX_UNCOMMON_URNS);

        for (int i = 0; i < common; i++) {
            generateUrn(rand, chamber, UrnType.URN_COMMON, decorations, occupied);
        }

        for (int i = 0; i < uncommon; i++) {
            generateUrn(rand, chamber, UrnType.URN_UNCOMMON, decorations, occupied);
        }

        float rareChance = (float) Math.min(1.0D, RARE_URN_CHANCE * getDecorationScale(chamber));
        if (rand.nextFloat() < rareChance) {
            generateUrn(rand, chamber, UrnType.URN_RARE, decorations, occupied);
        }
    }

    protected void generateUrn(Random rand, Chamber chamber, UrnType type, List<Decoration> decorations, Set<BlockPos> occupied) {
        IBlockState state = TABlocks.URN.getDefaultState().withProperty(IUrnType.URN_TYPE, type);
        Decoration decoration = findDecoration(rand, chamber, state, true, occupied);

        if (decoration != null) {
            decorations.add(decoration);
            occupied.add(decoration.pos);
            occupied.add(decoration.pos.up());
        }
    }

    protected void generateCrystals(Random rand, Chamber chamber, List<Decoration> decorations, Set<BlockPos> occupied) {
        int clusters = getScaledCount(rand, chamber, MIN_CRYSTAL_CLUSTERS, MAX_CRYSTAL_CLUSTERS);
        IBlockState state = TABlocks.STRANGE_CRYSTAL.getDefaultState();

        for (int i = 0; i < clusters; i++) {
            Decoration center = findDecoration(rand, chamber, state, false, occupied);

            if (center == null) {
                continue;
            }

            decorations.add(center);
            occupied.add(center.pos);

            int radius = randomBetween(rand, MIN_CRYSTAL_RADIUS, MAX_CRYSTAL_RADIUS);
            for (int attempt = 0; attempt < CRYSTAL_CLUSTER_ATTEMPTS; attempt++) {
                BlockPos pos = center.pos.add(randomBetween(rand, -radius, radius), randomBetween(rand, -radius, radius), randomBetween(rand, -radius, radius));

                if (occupied.contains(pos) || pos.distanceSq(center.pos) > square(radius)) {
                    continue;
                }

                Decoration decoration = createDecoration(rand, chamber, pos, state, false, occupied);
                if (decoration != null) {
                    decorations.add(decoration);
                    occupied.add(decoration.pos);
                }
            }
        }
    }

    @Nullable
    protected Decoration findDecoration(Random rand, Chamber chamber, IBlockState state, boolean floorOnly, Set<BlockPos> occupied) {
        for (int attempt = 0; attempt < MAX_DECORATION_ATTEMPTS; attempt++) {
            BlockPos pos = getRandomChamberPos(rand, chamber);
            Decoration decoration = createDecoration(rand, chamber, pos, state, floorOnly, occupied);

            if (decoration != null) {
                return decoration;
            }
        }

        return null;
    }

    @Nullable
    protected Decoration createDecoration(Random rand, Chamber chamber, BlockPos pos, IBlockState state, boolean floorOnly, Set<BlockPos> occupied) {
        if (occupied.contains(pos) || !isInsideChamber(chamber, pos) || isNearEntrance(chamber, pos, 1.0D)) {
            return null;
        }

        EnumFacing[] facings = floorOnly ? new EnumFacing[]{EnumFacing.UP} : EnumFacing.values();
        int start = rand.nextInt(facings.length);

        for (int i = 0; i < facings.length; i++) {
            EnumFacing facing = facings[(start + i) % facings.length];
            BlockPos support = pos.offset(facing.getOpposite());

            if (!isChamberLining(chamber, support) || isNearEntrance(chamber, support, 0.0D)) {
                continue;
            }

            if (floorOnly || state.getBlock() == TABlocks.CRAB_VENT) {
                BlockPos front = pos.offset(facing);

                if (occupied.contains(front) || !isInsideChamber(chamber, front)) {
                    continue;
                }
            }

            IBlockState decorationState = state;
            if (state.getPropertyKeys().contains(IDirectionalBlock.DIRECTION)) {
                decorationState = state.withProperty(IDirectionalBlock.DIRECTION, facing);
            }

            return new Decoration(pos, facing, decorationState);
        }

        return null;
    }

    protected void placeDecoration(World world, Decoration decoration) {
        BlockPos pos = decoration.pos;
        EnumFacing facing = decoration.facing;
        BlockPos support = pos.offset(facing.getOpposite());
        BlockPos front = pos.offset(facing);

        if (!world.isBlockLoaded(pos) || !world.isBlockLoaded(support) || !world.isBlockLoaded(front) || !world.isAirBlock(pos)) {
            return;
        }

        IBlockState supportState = world.getBlockState(support);
        if (!isCrustedStone(supportState) || !supportState.isSideSolid(world, support, facing)) {
            return;
        }

        Block block = decoration.state.getBlock();
        if (block == TABlocks.URN) {
            if (!world.isAirBlock(pos.up()) || !block.canPlaceBlockAt(world, pos)) {
                return;
            }
        } else {
            if (!block.canPlaceBlockOnSide(world, pos, facing) || block == TABlocks.CRAB_VENT && !world.isAirBlock(front)) {
                return;
            }
        }

        world.setBlockState(pos, decoration.state, 2);
    }

    protected boolean isInsideChamber(Chamber chamber, BlockPos pos) {
        return getChamberDistance(chamber, pos, 0.0D) <= 1.0D;
    }

    protected boolean isChamberLining(Chamber chamber, BlockPos pos) {
        return getChamberDistance(chamber, pos, 0.0D) > 1.0D && getChamberDistance(chamber, pos, SHELL_SIZE) <= 1.0D;
    }

    protected double getChamberDistance(Chamber chamber, BlockPos pos, double expansion) {
        return square((pos.getX() - chamber.centerX) / (chamber.radiusX + expansion)) + square((pos.getY() - chamber.centerY) / (chamber.radiusY + expansion))
                + square((pos.getZ() - chamber.centerZ) / (chamber.radiusZ + expansion));
    }

    protected boolean isNearEntrance(Chamber chamber, BlockPos pos, double padding) {
        for (Entrance entrance : chamber.entrances) {
            double dirX = Math.cos(entrance.angle);
            double dirZ = Math.sin(entrance.angle);
            double dx = pos.getX() - chamber.centerX;
            double dz = pos.getZ() - chamber.centerZ;
            double projection = dx * dirX + dz * dirZ;

            projection = Math.max(entrance.start, Math.min(entrance.end, projection));

            double nearestX = chamber.centerX + dirX * projection;
            double nearestZ = chamber.centerZ + dirZ * projection;
            double distance = square(pos.getX() - nearestX) + square(pos.getY() - entrance.y) + square(pos.getZ() - nearestZ);

            if (distance <= square(ENTRANCE_RADIUS + padding)) {
                return true;
            }
        }

        return false;
    }

    protected BlockPos getRandomChamberPos(Random rand, Chamber chamber) {
        return new BlockPos(chamber.centerX + randomBetween(rand, -chamber.radiusX, chamber.radiusX),
                chamber.centerY + randomBetween(rand, -chamber.radiusY, chamber.radiusY),
                chamber.centerZ + randomBetween(rand, -chamber.radiusZ, chamber.radiusZ));
    }

    protected Random getChamberRandom(World world, int chunkX, int chunkZ) {
        return new Random(world.getSeed() ^ (chunkX * 341873128712L) ^ (chunkZ * 132897987541L) ^ 827341L);
    }

    protected Random getDecorationRandom(World world, Chamber chamber) {
        return new Random(world.getSeed() ^ (chamber.centerX * 341873128712L) ^ (chamber.centerY * 42317861L) ^ (chamber.centerZ * 132897987541L) ^ 728491L);
    }

    protected Random getAutocasterRandom(World world, Chamber chamber) {
        return new Random(world.getSeed() ^ (chamber.centerX * 341873128712L) ^ (chamber.centerY * 42317861L) ^ (chamber.centerZ * 132897987541L) ^ 937291L);
    }

    protected IBlockState getCrustedState(World world, int x, int y, int z) {
        long seed = world.getSeed() ^ (x * 341873128712L) ^ (y * 42317861L) ^ (z * 132897987541L);
        Random rand = new Random(seed);
        return rand.nextFloat() < GLOWING_CHANCE ? glowingCrustedStone : crustedStone;
    }

    protected boolean isCrustedStone(IBlockState state) {
        return state.equals(crustedStone) || state.equals(glowingCrustedStone);
    }

    protected boolean canReplaceBlock(IBlockState state) {
        return state.getPropertyKeys().contains(ITAStoneType.STONE_TYPE) && state.getValue(ITAStoneType.STONE_TYPE) == StoneType.STONE_VOID;
    }

    protected int randomBetween(Random rand, int min, int max) {
        return min + rand.nextInt(max - min + 1);
    }

    protected double square(double value) {
        return value * value;
    }

    protected static class Chamber {
        private final int centerX;
        private final int centerY;
        private final int centerZ;
        private final int radiusX;
        private final int radiusY;
        private final int radiusZ;
        private final List<Entrance> entrances;

        private Chamber(int centerX, int centerY, int centerZ, int radiusX, int radiusY, int radiusZ, List<Entrance> entrances) {
            this.centerX = centerX;
            this.centerY = centerY;
            this.centerZ = centerZ;
            this.radiusX = radiusX;
            this.radiusY = radiusY;
            this.radiusZ = radiusZ;
            this.entrances = entrances;
        }
    }

    protected static class Entrance {
        private final double angle;
        private final double start;
        private final double end;
        private final int y;

        private Entrance(double angle, double start, double end, int y) {
            this.angle = angle;
            this.start = start;
            this.end = end;
            this.y = y;
        }
    }

    protected static class Decoration {
        private final BlockPos pos;
        private final EnumFacing facing;
        private final IBlockState state;

        private Decoration(BlockPos pos, EnumFacing facing, IBlockState state) {
            this.pos = pos;
            this.facing = facing;
            this.state = state;
        }
    }
}
