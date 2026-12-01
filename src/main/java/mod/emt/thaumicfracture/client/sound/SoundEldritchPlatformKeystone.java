package mod.emt.thaumicfracture.client.sound;

import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SoundEldritchPlatformKeystone extends MovingSound {
    private final TileEldritchPlatformCenter tile;

    public SoundEldritchPlatformKeystone(TileEldritchPlatformCenter tile, SoundEvent sound) {
        super(sound, SoundCategory.BLOCKS);
        this.tile = tile;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.45F;
        this.pitch = 0.85F;
        this.attenuationType = AttenuationType.LINEAR;
        BlockPos pos = tile.getPos();
        this.xPosF = pos.getX() + 0.5F;
        this.yPosF = pos.getY() + 0.5F;
        this.zPosF = pos.getZ() + 0.5F;
    }

    @Override
    public void update() {
        World world = Minecraft.getMinecraft().world;
        if (this.tile.isInvalid() || world == null || world != this.tile.getWorld() || !world.isBlockLoaded(this.tile.getPos()) || world.getTileEntity(this.tile.getPos()) != this.tile) {
            this.donePlaying = true;
        }
    }
}