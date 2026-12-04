package mod.emt.thaumicfracture.registry;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.api.item.IRecipeProvider;
import mod.emt.thaumicfracture.blocks.BlockPortalFrame;
import mod.emt.thaumicfracture.blocks.BlockStarfield;
import mod.emt.thaumicfracture.blocks.BlockVoidCrystal;
import mod.emt.thaumicfracture.client.model.BuiltInPortalFrameModel;
import mod.emt.thaumicfracture.client.renderer.item.RenderItemPortalFrame;
import mod.emt.thaumicfracture.client.renderer.item.RenderItemStarfield;
import mod.emt.thaumicfracture.client.renderer.item.RenderItemVoidCrystal;
import mod.emt.thaumicfracture.client.renderer.tile.RenderTileVoidCrystal;
import mod.emt.thaumicfracture.tiles.TileVoidCrystal;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.IForgeRegistry;
import thaumcraft.api.blocks.BlocksTC;
import thecodex6824.thaumicaugmentation.api.block.property.IStarfieldGlassType;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Mod.EventBusSubscriber(modid = ThaumicFracture.MOD_ID)
public class RegistrarTF {
    private static int entityID = 0;

    @SubscribeEvent
    public static void registerBiomes(RegistryEvent.Register<Biome> event) {
        registerBiome(ModBiomesTF.WAYS_BETWEEN, "ways_between", BiomeDictionary.Type.COLD, BiomeDictionary.Type.SPARSE, BiomeDictionary.Type.SPOOKY, BiomeDictionary.Type.VOID);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        IForgeRegistry<Block> registry = event.getRegistry();
        ModBlocksTF.initBlocks();
        ModBlocksTF.MOD_BLOCKS.forEach(registry::register);
        ModBlocksTF.registerTileEntities();
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();
        ModItemsTF.initItems();
        ModBlocksTF.MOD_BLOCKS.forEach(block -> registry.register(new ItemBlock(block)
                .setRegistryName(Objects.requireNonNull(block.getRegistryName()))
                .setTranslationKey(block.getTranslationKey())
                .setCreativeTab(block.getCreativeTab())
        ));
        ModItemsTF.MOD_ITEMS.forEach(registry::register);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        IForgeRegistry<IRecipe> registry = event.getRegistry();
        ModRecipesTF.registerRecipes(registry);
        ModBlocksTF.MOD_BLOCKS.stream().filter(block -> block instanceof IRecipeProvider).forEach(block -> ((IRecipeProvider) block).registerRecipe(registry));
        ModItemsTF.MOD_ITEMS.stream().filter(item -> item instanceof IRecipeProvider).forEach(item -> ((IRecipeProvider) item).registerRecipe(registry));
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModBlocksTF.MOD_BLOCKS.forEach(block -> {
            Item item = Item.getItemFromBlock(block);
            ModelResourceLocation loc = new ModelResourceLocation(Objects.requireNonNull(block.getRegistryName()), "inventory");
            ModelLoader.setCustomModelResourceLocation(item, 0, loc);
            if (block instanceof BlockVoidCrystal) {
                item.setTileEntityItemStackRenderer(new RenderItemVoidCrystal());
            }
            if (block instanceof BlockPortalFrame) {
                ModelLoader.setCustomStateMapper(block, new StateMap.Builder().ignore(IStarfieldGlassType.GLASS_TYPE).build());
                item.setTileEntityItemStackRenderer(new RenderItemPortalFrame(block));
            }
            if (block instanceof BlockStarfield) {
                ModelLoader.setCustomStateMapper(block, new StateMap.Builder().ignore(IStarfieldGlassType.GLASS_TYPE).build());
                item.setTileEntityItemStackRenderer(new RenderItemStarfield(block));
            }
        });
        ModItemsTF.MOD_ITEMS.forEach(item -> {
            ModelResourceLocation loc = new ModelResourceLocation(Objects.requireNonNull(item.getRegistryName()), "inventory");
            ModelLoader.setCustomModelResourceLocation(item, 0, loc);
        });

        ClientRegistry.bindTileEntitySpecialRenderer(TileVoidCrystal.class, new RenderTileVoidCrystal());
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerBlockColors(ColorHandlerEvent.Block event) {
        ModBlocksTF.MOD_BLOCKS.forEach(block -> {
            if (block instanceof BlockVoidCrystal) {
                event.getBlockColors().registerBlockColorHandler((state, world, pos, tintIndex) -> ((BlockVoidCrystal) block).getCrystalParticleColor(ThreadLocalRandom.current()), block);
            }
        });
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void onModelBake(ModelBakeEvent event) {
        ModBlocksTF.MOD_BLOCKS.forEach(block -> {
            if (block instanceof BlockPortalFrame || block instanceof BlockStarfield || block instanceof BlockVoidCrystal) {
                ModelResourceLocation loc = new ModelResourceLocation(Objects.requireNonNull(block.getRegistryName()), "inventory");
                IBakedModel model = event.getModelRegistry().getObject(loc);
                if (model != null) {
                    event.getModelRegistry().putObject(loc, new BuiltInPortalFrameModel(model));
                }
            }
        });
    }

    public static void registerOreDictionaries() {
        OreDictionary.registerOre("oreCrystalPrimal", BlocksTC.crystalAir);
        OreDictionary.registerOre("oreCrystalPrimal", BlocksTC.crystalEarth);
        OreDictionary.registerOre("oreCrystalPrimal", BlocksTC.crystalEntropy);
        OreDictionary.registerOre("oreCrystalPrimal", BlocksTC.crystalFire);
        OreDictionary.registerOre("oreCrystalPrimal", BlocksTC.crystalOrder);
        OreDictionary.registerOre("oreCrystalPrimal", BlocksTC.crystalWater);
    }

    /*@SubscribeEvent
    public static void onSoundEventRegistry(RegistryEvent.Register<SoundEvent> event) {
        for (ModSoundsTF soundEvents : ModSoundsTF.values()) {
            event.getRegistry().register(soundEvents.getSoundEvent());
        }
    }*/

    private static void registerBiome(Biome biome, String name, BiomeDictionary.Type... types) {
        biome.setRegistryName(name);
        ForgeRegistries.BIOMES.register(biome);
        BiomeDictionary.addTypes(biome, types);
    }
}
