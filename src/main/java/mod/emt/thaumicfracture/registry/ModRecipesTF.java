package mod.emt.thaumicfracture.registry;

import mod.emt.thaumicfracture.ThaumicFracture;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.IForgeRegistry;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.api.items.ItemsTC;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.TAItems;

public class ModRecipesTF {
    public static void registerRecipes(IForgeRegistry<IRecipe> registry) {
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "fracture_knife"), new InfusionRecipe(
                //TODO: Match recipe to research
                "TF_THE_WAYS_BETWEEN",
                new ItemStack(ModItemsTF.FRACTURE_KNIFE),
                10,
                new AspectList().add(Aspect.DARKNESS, 150).add(Aspect.VOID, 150).add(Aspect.ELDRITCH, 150),
                new ItemStack(ItemsTC.voidSword),
                ItemsTC.causalityCollapser,
                new ItemStack(TABlocks.STONE, 1, 0),
                new ItemStack(TABlocks.STONE, 1, 0),
                new ItemStack(TABlocks.STONE, 1, 0),
                Items.ENDER_EYE,
                new ItemStack(TAItems.MATERIAL, 1, 5),
                new ItemStack(TAItems.MATERIAL, 1, 5),
                ItemsTC.primordialPearl
        ));
    }
}
