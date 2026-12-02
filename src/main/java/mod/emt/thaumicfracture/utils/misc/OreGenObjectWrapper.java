package mod.emt.thaumicfracture.utils.misc;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.config.objects.BlockObject;
import mod.emt.thaumicfracture.config.objects.OreGenObject;
import mod.emt.thaumicfracture.config.objects.WeightedOreObject;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.WeightedRandom;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OreGenObjectWrapper {
    private final OreGenObject jsonObject;
    private List<WeightedOre> weightedOres;
    private List<IBlockState> requiredBlocks;
    private int totalWeight;

    public OreGenObjectWrapper(OreGenObject object) {
        this.jsonObject = object;
        this.weightedOres = null;
        this.requiredBlocks = null;
        this.totalWeight = -1;
    }

    public boolean isInvalid() {
        if(this.getAllOres().isEmpty()) {
            ThaumicFracture.LOGGER.info("Skipping ore vein: {}. No valid ores found.", this.jsonObject.name);
            return true;
        } else if(this.getTotalWeight() <= 0) {
            ThaumicFracture.LOGGER.info("Skipping ore vein: {}. Total ore weight is less than 1.", this.jsonObject.name);
            return true;
        } else {
            List<IBlockState> blocks = this.getRequiredBlocks();
            for (int i = 0; i < blocks.size(); i++) {
                IBlockState state = blocks.get(i);
                if (state.getBlock() == Blocks.AIR) {
                    ThaumicFracture.LOGGER.info("Skipping ore vein: {}. Required block {} not found.", this.jsonObject.name, this.jsonObject.requiredBlocks[i].block);
                    return true;
                }
            }
            return false;
        }
    }

    public List<WeightedOre> getAllOres() {
        if(this.weightedOres == null) {
            this.weightedOres = new ArrayList<>();
            for(WeightedOreObject object : this.jsonObject.oreBlocks) {
                IBlockState state = object.getState();
                if(state.getBlock() != Blocks.AIR) {
                    this.weightedOres.add(new WeightedOre(state, object.weight));
                }
            }
        }
        return this.weightedOres;
    }

    public List<IBlockState> getRequiredBlocks() {
        if(this.requiredBlocks == null) {
            this.requiredBlocks = new ArrayList<>();
            for(BlockObject object : this.jsonObject.requiredBlocks) {
                this.requiredBlocks.add(object.getState());
            }
        }
        return this.requiredBlocks;
    }

    public int getTotalWeight() {
        if(this.totalWeight < 0) {
            this.totalWeight = WeightedRandom.getTotalWeight(this.getAllOres());
        }
        return this.totalWeight;
    }

    public IBlockState getRandomOre(Random rand) {
        return WeightedRandom.getRandomItem(rand, this.getAllOres(), this.getTotalWeight()).oreState;
    }

    public int getVeinSize(Random rand) {
        return this.getMinVeinSize() + rand.nextInt(this.getMaxVeinSize() - this.getMinVeinSize() + 1);
    }

    public int getMinVeinsPerChunk() {
        return this.jsonObject.minVeins;
    }

    public int getMaxVeinsPerChunk() {
        return this.jsonObject.maxVeins;
    }

    public float getVeinChance() {
        return this.jsonObject.veinChance;
    }

    public int getMinY() {
        return this.jsonObject.minY;
    }

    public int getMaxY() {
        return this.jsonObject.maxY;
    }

    public int getMinVeinSize() {
        return this.jsonObject.minVeinSize;
    }

    public int getMaxVeinSize() {
        return this.jsonObject.maxVeinSize;
    }
}
