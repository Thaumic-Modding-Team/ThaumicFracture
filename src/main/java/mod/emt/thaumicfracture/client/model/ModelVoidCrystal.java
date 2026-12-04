package mod.emt.thaumicfracture.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelVoidCrystal extends ModelBase {
    private final ModelRenderer crystal;

    public ModelVoidCrystal() {
        textureWidth = 64;
        textureHeight = 32;
        crystal = new ModelRenderer(this, 0, 0);
        crystal.addBox(-16.0F, -16.0F, 0.0F, 16, 16, 16);
        crystal.setRotationPoint(0.0F, 32.0F, 0.0F);
        crystal.setTextureSize(64, 32);
        crystal.mirror = true;
        crystal.rotateAngleX = 0.7071F;
        crystal.rotateAngleY = 0.0F;
        crystal.rotateAngleZ = 0.7071F;
    }

    public void render() {
        crystal.render(0.0625F);
    }
}