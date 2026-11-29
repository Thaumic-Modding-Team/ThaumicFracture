package mod.emt.thaumicfracture.dimension.world;

import mod.emt.thaumicfracture.config.ConfigParser;
import mod.emt.thaumicfracture.utils.misc.OreGenObjectWrapper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// TODO: Very early stage, should be made easier to control and add new ore veins
public class OreVeinGenerator {
    private static final List<OreGenObjectWrapper> ORE_GENERATION = new ArrayList<>();

    public static List<OreGenObjectWrapper> getOreGenSettings() {
        return ORE_GENERATION;
    }

    public static void loadOreGenSettingsFromConfig() {
        ORE_GENERATION.clear();
        List<OreGenObjectWrapper> wrappers = ConfigParser.loadOreGenConfig();
        wrappers.removeIf(OreGenObjectWrapper::isInvalid);
        ORE_GENERATION.addAll(wrappers);
    }

    public static void generate(World world, ChunkPrimer primer, int chunkX, int chunkZ, Random random, IBlockState target, IBlockState replace, int veinSize, int minY, int maxY) {
        int centerX = random.nextInt(16);
        int centerY = minY + random.nextInt(maxY - minY + 1);
        int centerZ = random.nextInt(16);

        double radius = Math.cbrt(veinSize) * 0.8;

        int radiusX = Math.max(2, (int) (radius * 1.5));
        int radiusY = Math.max(2, (int) radius);
        int radiusZ = Math.max(2, (int) (radius * 1.5));

        double angle = random.nextDouble() * Math.PI;

        for (int x = -radiusX; x <= radiusX; x++) {
            for (int y = -radiusY; y <= radiusY; y++) {
                for (int z = -radiusZ; z <= radiusZ; z++) {
                    double rx = x * Math.cos(angle) - z * Math.sin(angle);
                    double rz = x * Math.sin(angle) + z * Math.cos(angle);
                    double distance = (rx * rx) / (radiusX * radiusX) + (double) (y * y) / (radiusY * radiusY) + (rz * rz) / (radiusZ * radiusZ);

                    distance += (random.nextDouble() - 0.5) * 0.35;

                    if (distance > 1.0) {
                        continue;
                    }

                    int px = centerX + x;
                    int py = centerY + y;
                    int pz = centerZ + z;

                    if (py <= 0 || py >= world.getHeight() - 1) {
                        continue;
                    }

                    if (px < 0 || px >= 16 || pz < 0 || pz >= 16) {
                        continue;
                    }

                    if (primer.getBlockState(px, py, pz).equals(replace)) {
                        primer.setBlockState(px, py, pz, target);
                    }
                }
            }
        }
    }
}