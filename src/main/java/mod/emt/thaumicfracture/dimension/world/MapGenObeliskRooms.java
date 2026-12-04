package mod.emt.thaumicfracture.dimension.world;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.registry.ModBlocksTF;
import mod.emt.thaumicfracture.utils.helpers.WorldHelper;
import mod.emt.thaumicfracture.utils.libs.LibNames;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.blocks.BlocksTC;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskPart;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskPart.ObeliskPart;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType.ObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType.StoneType;
import thecodex6824.thaumicaugmentation.common.block.BlockStarfieldGlass;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MapGenObeliskRooms extends MapGenBase {
    private static final IBlockState AIR = Blocks.AIR.getDefaultState();
    private static final IBlockState FLOOR_STONE = ModBlocksTF.WAYS_BETWEEN_STARFIELD.getDefaultState();
    private static final IBlockState PATH_STONE = BlocksTC.stoneEldritchTile.getDefaultState();
    private static final IBlockState WALL_STONE = ModBlocksTF.WAYS_BETWEEN_STARFIELD.getDefaultState();
    private static final IBlockState VOID_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.STONE_VOID);

    // Chamber Frequency
    private static final float CHAMBER_CHANCE = (float) ConfigHandlerTF.structures.portalRoomsFrequency;
    private static final int MIN_CHAMBER_DISTANCE = ConfigHandlerTF.structures.portalRoomsDistanceLimit;

    // Chamber Height Limits
    private static final int MIN_Y = ConfigHandlerTF.structures.portalRoomsMinY;
    private static final int MAX_Y = ConfigHandlerTF.structures.portalRoomsMaxY;

    // Chamber Entrances
    private static final int MAX_ENTRANCE_LENGTH = 48;
    private static final int ENTRANCE_DETECTION = 32;
    private static final double ENTRANCE_RADIUS = 2.5D;

    // Chamber Size
    private static final int MIN_RADIUS = 9;
    private static final int MAX_RADIUS = 11;
    private static final int MIN_HEIGHT = 7;
    private static final int MAX_HEIGHT = 8;

    // Chamber Walls
    private static final double OUTER_SHELL_SIZE = 2.5D;
    private static final double SHELL_SIZE = 1.5D;
    private static final int POPULATION_RANGE = 2;

    // Platform
    private static final int OBELISK_HEIGHT = 5;
    private static final int OBELISK_OFFSET = 4;
    private static final int PLATFORM_RADIUS = 3;

    public MapGenObeliskRooms() {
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

        for (int offsetX = -POPULATION_RANGE; offsetX <= POPULATION_RANGE; offsetX++) {
            for (int offsetZ = -POPULATION_RANGE; offsetZ <= POPULATION_RANGE; offsetZ++) {
                Chamber chamber = getChamber(world, chunkX + offsetX, chunkZ + offsetZ);

                if (chamber == null) {
                    continue;
                }

                populateChamber(world, chunkX, chunkZ, chamber);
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

        if (isChamberTooClose(world, originX, originZ, centerX, centerZ)) {
            return null;
        }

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
        int floorY = centerY - radiusY + 3;
        int minY = Math.max(6, centerY - radiusY - (int) Math.ceil(totalShell));
        int maxY = Math.min(world.getActualHeight() - 7, centerY + radiusY + (int) Math.ceil(totalShell));

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int realX = chunkX * 16 + x;
                int realZ = chunkZ * 16 + z;
                int dx = realX - centerX;
                int dz = realZ - centerZ;

                for (int y = minY; y <= maxY; y++) {
                    IBlockState state = primer.getBlockState(x, y, z);

                    if (!canReplaceBlock(state) && state.getBlock() != Blocks.AIR) {
                        continue;
                    }

                    double dy = y - centerY;
                    double innerDistance = square((double) dx / radiusX) + square(dy / radiusY) + square((double) dz / radiusZ);
                    double liningDistance = square(dx / (radiusX + SHELL_SIZE)) + square(dy / (radiusY + SHELL_SIZE)) + square(dz / (radiusZ + SHELL_SIZE));
                    double outerDistance = square(dx / (radiusX + totalShell)) + square(dy / (radiusY + totalShell)) + square(dz / (radiusZ + totalShell));

                    if (innerDistance <= 1.0D && y > floorY) {
                        primer.setBlockState(x, y, z, AIR);
                    } else if (liningDistance <= 1.0D && y == floorY) {
                        primer.setBlockState(x, y, z, getFloorState(dx, dz));
                    } else if (liningDistance <= 1.0D && y > floorY) {
                        primer.setBlockState(x, y, z, WALL_STONE);
                    } else if (outerDistance <= 1.0D) {
                        primer.setBlockState(x, y, z, VOID_STONE);
                    }
                }
            }
        }
    }

    protected IBlockState getFloorState(int x, int z) {
        int ax = Math.abs(x);
        int az = Math.abs(z);

        if (ax <= 1 || az <= 1) {
            return PATH_STONE;
        }

        return FLOOR_STONE;
    }

    protected boolean isChamberStone(IBlockState state) {
        return state.equals(WALL_STONE) || state.equals(FLOOR_STONE) || state.equals(PATH_STONE);
    }

    protected boolean isChamberTooClose(World world, int originX, int originZ, int centerX, int centerZ) {
        int searchRange = (int) Math.ceil(MIN_CHAMBER_DISTANCE / 16.0D) + 1;
        double minDistanceSq = square(MIN_CHAMBER_DISTANCE);
        Random currentRand = getChamberRandom(world, originX, originZ);
        float currentPriority = currentRand.nextFloat();

        for (int x = -searchRange; x <= searchRange; x++) {
            for (int z = -searchRange; z <= searchRange; z++) {
                if (x == 0 && z == 0) {
                    continue;
                }

                int otherX = originX + x;
                int otherZ = originZ + z;
                Random rand = getChamberRandom(world, otherX, otherZ);
                float priority = rand.nextFloat();

                if (priority >= CHAMBER_CHANCE) {
                    continue;
                }

                int otherCenterX = otherX * 16 + rand.nextInt(16);
                int otherCenterZ = otherZ * 16 + rand.nextInt(16);
                double distanceSq = square(centerX - otherCenterX) + square(centerZ - otherCenterZ);

                if (distanceSq >= minDistanceSq) {
                    continue;
                }

                if (priority < currentPriority || (priority == currentPriority && (otherX < originX || (otherX == originX && otherZ < originZ)))) {
                    return true;
                }
            }
        }

        return false;
    }

    protected List<Entrance> findEntrances(World world, int centerX, int centerY, int centerZ, int radiusX, int radiusY, int radiusZ) {
        Random rand = new Random(world.getSeed() ^ (centerX * 341873128712L) ^ (centerY * 42317861L) ^ (centerZ * 132897987541L) ^ 927451L);
        double startAngle = rand.nextDouble() * Math.PI * 2.0D;
        Entrance selected = null;

        for (int i = 0; i < ENTRANCE_DETECTION; i++) {
            double angle = startAngle + (Math.PI * 2.0D / ENTRANCE_DETECTION) * i;
            Entrance entrance = findEntrance(world, centerX, centerY, centerZ, radiusX, radiusY, radiusZ, angle);

            if (entrance != null && (selected == null || entrance.end - entrance.start < selected.end - selected.start)) {
                selected = entrance;
            }
        }

        return selected != null ? Collections.singletonList(selected) : Collections.emptyList();
    }

    @Nullable
    protected Entrance findEntrance(World world, int centerX, int centerY, int centerZ, int radiusX, int radiusY, int radiusZ, double angle) {
        double dirX = Math.cos(angle);
        double dirZ = Math.sin(angle);
        double totalShell = SHELL_SIZE + OUTER_SHELL_SIZE;
        double innerRadius = 1.0D / Math.sqrt(square(dirX / radiusX) + square(dirZ / radiusZ));
        double outerRadius = 1.0D / Math.sqrt(square(dirX / (radiusX + totalShell)) + square(dirZ / (radiusZ + totalShell)));
        int entranceY = centerY - radiusY + 6;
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
                    if (canReplaceBlock(state) || isChamberStone(state)) {
                        primer.setBlockState(x, y, z, AIR);
                    }
                }
            }
        }
    }

    protected void populateChamber(World world, int chunkX, int chunkZ, Chamber chamber) {
        BlockPos center = getObeliskPosition(chamber);
        if (isInPopulationRegion(center, chunkX, chunkZ)) {
            generateObelisk(world, chamber);
        }
        patchChamberHoles(world, chunkX, chunkZ, chamber);
        initializeChamberGlass(world, chunkX, chunkZ, chamber);
    }

    protected boolean isInPopulationRegion(BlockPos pos, int chunkX, int chunkZ) {
        int minX = chunkX * 16 + 8;
        int minZ = chunkZ * 16 + 8;
        return pos.getX() >= minX && pos.getX() < minX + 16 && pos.getZ() >= minZ && pos.getZ() < minZ + 16;
    }

    protected BlockPos getObeliskPosition(Chamber chamber) {
        return new BlockPos(chamber.centerX, chamber.centerY - chamber.radiusY + 4, chamber.centerZ);
    }

    protected void generateObelisk(World world, Chamber chamber) {
        BlockPos center = getObeliskPosition(chamber);
        IBlockState tile = BlocksTC.stoneEldritchTile.getDefaultState();
        IBlockState stairs = TABlocks.STAIRS_ELDRITCH_TILE.getDefaultState();
        IBlockState nitor = BlocksTC.nitor.get(EnumDyeColor.PURPLE).getDefaultState();

        for (int x = -PLATFORM_RADIUS; x <= PLATFORM_RADIUS; x++) {
            for (int z = -PLATFORM_RADIUS; z <= PLATFORM_RADIUS; z++) {
                for (int y = -1; y <= 2; y++) {
                    if (!canPreparePosition(world, center.add(x, y, z))) {
                        return;
                    }
                }
            }
        }

        for (int y = 3; y <= OBELISK_OFFSET + OBELISK_HEIGHT; y++) {
            if (!canPreparePosition(world, center.up(y))) {
                return;
            }
        }

        IBlockState obeliskState = TABlocks.OBELISK.getDefaultState().withProperty(IObeliskType.OBELISK_TYPE, ObeliskType.ELDRITCH);

        for (int x = -PLATFORM_RADIUS; x <= PLATFORM_RADIUS; x++) {
            for (int z = -PLATFORM_RADIUS; z <= PLATFORM_RADIUS; z++) {
                BlockPos pos = center.add(x, 0, z);
                world.setBlockState(pos.down(), getFloorState(x, z), 2);
                world.setBlockState(pos.up(), AIR, 2);
                world.setBlockState(pos.up(2), AIR, 2);

                int ax = Math.abs(x);
                int az = Math.abs(z);
                IBlockState state;

                if (ax == 0 && az == 0) {
                    state = ModBlocksTF.ELDRITCH_PLATFORM_CENTER.getDefaultState();
                } else if (ax <= 1 && az <= 1) {
                    state = ModBlocksTF.ELDRITCH_PLATFORM.getDefaultState();
                } else if ((ax == PLATFORM_RADIUS && az <= 1) || (az == PLATFORM_RADIUS && ax <= 1)) {
                    EnumFacing facing = ax == PLATFORM_RADIUS ? (x > 0 ? EnumFacing.WEST : EnumFacing.EAST) : (z > 0 ? EnumFacing.NORTH : EnumFacing.SOUTH);
                    state = stairs.withProperty(BlockStairs.FACING, facing).withProperty(BlockStairs.HALF, BlockStairs.EnumHalf.BOTTOM).withProperty(BlockStairs.SHAPE, BlockStairs.EnumShape.STRAIGHT);
                } else {
                    state = tile;
                }

                world.setBlockState(pos, state, 2);
            }
        }

        for (int x = -PLATFORM_RADIUS; x <= PLATFORM_RADIUS; x += PLATFORM_RADIUS * 2) {
            for (int z = -PLATFORM_RADIUS; z <= PLATFORM_RADIUS; z += PLATFORM_RADIUS * 2) {
                world.setBlockState(center.add(x, 1, z), nitor, 2);
            }
        }

        BlockPos obelisk = center.up(OBELISK_OFFSET);
        world.setBlockState(center.up(3), AIR, 2);
        world.setBlockState(obelisk.up(OBELISK_HEIGHT), AIR, 2);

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
            WorldHelper.setStructurePosition(world, center, LibNames.STRUCTURE_PORTAL);
        }
    }

    protected boolean canPreparePosition(World world, BlockPos pos) {
        if (pos.getY() < 6 || pos.getY() >= world.getActualHeight() - 6 || !world.isBlockLoaded(pos)) {
            return false;
        }

        IBlockState state = world.getBlockState(pos);
        return world.isAirBlock(pos) || canReplaceBlock(state) || state.equals(FLOOR_STONE) || state.equals(PATH_STONE);
    }

    protected void patchChamberHoles(World world, int chunkX, int chunkZ, Chamber chamber) {
        for (EnumFacing side : EnumFacing.values()) {
            BlockPos pos = getWallPosition(chamber, side);

            if (isNearEntrance(chamber, pos, 1.0D) || !isChamberLining(chamber, pos.offset(side))) {
                continue;
            }

            if (!isInPopulationRegion(pos, chunkX, chunkZ)) {
                continue;
            }

            patchWallHole(world, chamber, pos, side);
        }
    }

    protected void patchWallHole(World world, Chamber chamber, BlockPos pos, EnumFacing side) {
        BlockPos support = pos.offset(side);

        if (!world.isBlockLoaded(pos) || !world.isBlockLoaded(support) || isNearEntrance(chamber, pos, 1.0D)
                || !world.isAirBlock(pos) || !canReplaceBlock(world.getBlockState(support)) || !world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos)).isEmpty()) {
            return;
        }

        world.setBlockState(pos, FLOOR_STONE, 2);
    }

    protected BlockPos getWallPosition(Chamber chamber, EnumFacing side) {
        return new BlockPos(chamber.centerX + side.getXOffset() * chamber.radiusX, chamber.centerY + side.getYOffset() * chamber.radiusY, chamber.centerZ + side.getZOffset() * chamber.radiusZ);
    }

    protected boolean isChamberLining(Chamber chamber, BlockPos pos) {
        return getChamberDistance(chamber, pos, 0.0D) > 1.0D && getChamberDistance(chamber, pos, SHELL_SIZE) <= 1.0D;
    }

    protected double getChamberDistance(Chamber chamber, BlockPos pos, double expansion) {
        return square((pos.getX() - chamber.centerX) / (chamber.radiusX + expansion)) + square((pos.getY() - chamber.centerY) / (chamber.radiusY + expansion))
                + square((pos.getZ() - chamber.centerZ) / (chamber.radiusZ + expansion));
    }

    protected void initializeChamberGlass(World world, int chunkX, int chunkZ, Chamber chamber) {
        int minX = chunkX * 16;
        int minZ = chunkZ * 16;
        int minY = chamber.centerY - chamber.radiusY + 3;
        int maxY = Math.min(world.getActualHeight() - 7, chamber.centerY + chamber.radiusY + (int) Math.ceil(SHELL_SIZE));
        Chunk chunk = world.getChunk(chunkX, chunkZ);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean modified = false;

        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                for (int y = minY; y <= maxY; y++) {
                    pos.setPos(x, y, z);
                    IBlockState state = chunk.getBlockState(pos);

                    if (!(state.getBlock() instanceof BlockStarfieldGlass)) {
                        continue;
                    }

                    TileEntity tile = chunk.getTileEntity(pos, Chunk.EnumCreateEntityType.CHECK);
                    if (tile == null) {
                        tile = state.getBlock().createTileEntity(world, state);

                        if (tile != null) {
                            world.setTileEntity(pos.toImmutable(), tile);
                            modified = true;
                        }
                    }
                }
            }
        }

        if (modified) {
            chunk.markDirty();
        }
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

    protected Random getChamberRandom(World world, int chunkX, int chunkZ) {
        return new Random(world.getSeed() ^ (chunkX * 341873128712L) ^ (chunkZ * 132897987541L) ^ 1827341L);
    }

    protected boolean canReplaceBlock(IBlockState state) {
        return state.getPropertyKeys().contains(ITAStoneType.STONE_TYPE) && state.getValue(ITAStoneType.STONE_TYPE) == StoneType.STONE_VOID;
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

}
