package mod.emt.thaumicfracture.blocks;

import java.util.Random;

public class BlockVoidMixedCrystal extends BlockVoidCrystal {
    public BlockVoidMixedCrystal(String unlocName) {
        super(unlocName, 0xFFFFFF, 6L);
    }

    @Override
    public boolean isMixedCrystal() {
        return true;
    }

    @Override
    public int getCrystalParticleColor(Random random) {
        switch (random.nextInt(6)) {
            case 0:
                return 0xFFFF7E;
            case 1:
                return 0xFF3C01;
            case 2:
                return 0x0090FF;
            case 3:
                return 0x00A000;
            case 4:
                return 0xEECCFF;
            case 5:
                return 0x555577;
            default:
                return 0xFFFFFF;
        }
    }
}