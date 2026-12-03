package mod.emt.thaumicfracture.api.item;

import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.registries.IForgeRegistry;

public interface IRecipeProvider {
    void registerRecipe(IForgeRegistry<IRecipe> registry);
}
