package mod.emt.thaumicfracture.utils.misc;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.WeightedRandom;

public class WeightedOre extends WeightedRandom.Item {

    public final IBlockState oreState;

    public WeightedOre(IBlockState oreState, int itemWeightIn) {
        super(itemWeightIn);
        this.oreState = oreState;
    }
}
