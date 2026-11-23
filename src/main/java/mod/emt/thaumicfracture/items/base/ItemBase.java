package mod.emt.thaumicfracture.items.base;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.api.item.IOreDictProvider;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.IRarity;
import net.minecraftforge.oredict.OreDictionary;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class ItemBase extends Item implements IOreDictProvider {
    private IRarity rarity;
    private String oreDict;

    public ItemBase(String unlocName, String oreDict) {
        this.setRegistryName(ThaumicFracture.MOD_ID, unlocName);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(ThaumicFracture.tabTF);
        this.setRarity(EnumRarity.EPIC);
        this.oreDict = oreDict;
    }

    public Item setRarity(@NotNull IRarity rarity) {
        this.rarity = rarity;
        return this;
    }

    @Override
    public void registerOreDicts() {
        if (oreDict != null) {
            OreDictionary.registerOre(oreDict, this);
        }
    }

    @Override
    public @NotNull IRarity getForgeRarity(@NotNull ItemStack stack) {
        return this.rarity;
    }
}
