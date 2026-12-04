package mod.emt.thaumicfracture.blocks.materials;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

public class MaterialCrystal extends Material {
    public static final Material CRYSTAL = new MaterialCrystal();

    public MaterialCrystal() {
        super(MapColor.AIR);
        this.setAdventureModeExempt();
        this.setRequiresTool();
    }

    @Override
    public boolean isOpaque() {
        return false;
    }
}
