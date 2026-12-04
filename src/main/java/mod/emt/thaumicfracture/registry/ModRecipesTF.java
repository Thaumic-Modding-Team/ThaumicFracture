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
                "TF_THE_WAYS_BETWEEN@2",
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
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal_aer"), new InfusionRecipe(
                "TF_DECORATIVE_CRYSTALS",
                new ItemStack(ModBlocksTF.AER_VOID_CRYSTAL),
                0,
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 10).add(Aspect.FLUX, 5),
                new ItemStack(ItemsTC.voidSeed),
                "oreCrystalAir",
                "nuggetQuicksilver"
        ));
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal_aqua"), new InfusionRecipe(
                "TF_DECORATIVE_CRYSTALS",
                new ItemStack(ModBlocksTF.AQUA_VOID_CRYSTAL),
                0,
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 10).add(Aspect.FLUX, 5),
                new ItemStack(ItemsTC.voidSeed),
                "oreCrystalWater",
                "nuggetQuicksilver"
        ));
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal_aqua"), new InfusionRecipe(
                "TF_DECORATIVE_CRYSTALS",
                new ItemStack(ModBlocksTF.AQUA_VOID_CRYSTAL),
                0,
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 10).add(Aspect.FLUX, 5),
                new ItemStack(ItemsTC.voidSeed),
                "oreCrystalWater",
                "nuggetQuicksilver"
        ));
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal_ignis"), new InfusionRecipe(
                "TF_DECORATIVE_CRYSTALS",
                new ItemStack(ModBlocksTF.IGNIS_VOID_CRYSTAL),
                0,
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 10).add(Aspect.FLUX, 5),
                new ItemStack(ItemsTC.voidSeed),
                "oreCrystalFire",
                "nuggetQuicksilver"
        ));
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal_ordo"), new InfusionRecipe(
                "TF_DECORATIVE_CRYSTALS",
                new ItemStack(ModBlocksTF.ORDO_VOID_CRYSTAL),
                0,
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 10).add(Aspect.FLUX, 5),
                new ItemStack(ItemsTC.voidSeed),
                "oreCrystalOrder",
                "nuggetQuicksilver"
        ));
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal_perditio"), new InfusionRecipe(
                "TF_DECORATIVE_CRYSTALS",
                new ItemStack(ModBlocksTF.PERDITIO_VOID_CRYSTAL),
                0,
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 10).add(Aspect.FLUX, 5),
                new ItemStack(ItemsTC.voidSeed),
                "oreCrystalEntropy",
                "nuggetQuicksilver"
        ));
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal_terra"), new InfusionRecipe(
                "TF_DECORATIVE_CRYSTALS",
                new ItemStack(ModBlocksTF.TERRA_VOID_CRYSTAL),
                0,
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 10).add(Aspect.FLUX, 5),
                new ItemStack(ItemsTC.voidSeed),
                "oreCrystalEarth",
                "nuggetQuicksilver"
        ));
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal_vitium"), new InfusionRecipe(
                "TF_DECORATIVE_CRYSTALS",
                new ItemStack(ModBlocksTF.VITIUM_VOID_CRYSTAL),
                0,
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 10).add(Aspect.FLUX, 5),
                new ItemStack(ItemsTC.voidSeed),
                "oreCrystalTaint",
                "nuggetQuicksilver"
        ));
        ThaumcraftApi.addInfusionCraftingRecipe(new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal_mixed"), new InfusionRecipe(
                "TF_DECORATIVE_CRYSTALS",
                new ItemStack(ModBlocksTF.MIXED_VOID_CRYSTAL),
                0,
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 10).add(Aspect.FLUX, 5),
                new ItemStack(ItemsTC.voidSeed),
                ItemsTC.salisMundus,
                "oreCrystalPrimal",
                "nuggetQuicksilver"
        ));
    }
}
