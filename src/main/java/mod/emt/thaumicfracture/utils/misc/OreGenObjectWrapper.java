package mod.emt.thaumicfracture.utils.misc;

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
    private int totalWeight;

    public OreGenObjectWrapper(OreGenObject object) {
        this.jsonObject = object;
        this.weightedOres = null;
        this.totalWeight = -1;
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

    public int getVeinSize(Random rand) {
        return rand.nextInt(this.getMaxVeinSize() - this.getMinVeinSize()) + this.getMaxVeinSize();
    }

    public IBlockState getRandomOre(Random rand) {
        if(this.totalWeight < 0) {
            this.totalWeight = WeightedRandom.getTotalWeight(this.getAllOres());
        }
        return WeightedRandom.getRandomItem(rand, this.getAllOres(), this.totalWeight).oreState;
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
