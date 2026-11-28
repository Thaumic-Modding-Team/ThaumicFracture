package mod.emt.thaumicfracture.blocks;

import mod.emt.thaumicfracture.ThaumicFracture;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

import java.util.Objects;

public abstract class AbstractBlockBase extends Block {
    public AbstractBlockBase(String unlocName, Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setRegistryName(ThaumicFracture.MOD_ID, unlocName);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(ThaumicFracture.tabTF);
        this.setHardness(3.0f);
        this.setResistance(5.0f);
        this.setSoundType(SoundType.STONE);
    }

    public AbstractBlockBase(String unlocName, Material material) {
        super(material);
        this.setRegistryName(ThaumicFracture.MOD_ID, unlocName);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(ThaumicFracture.tabTF);
        this.setHardness(3.0f);
        this.setResistance(5.0f);
        this.setSoundType(SoundType.STONE);
    }
}
