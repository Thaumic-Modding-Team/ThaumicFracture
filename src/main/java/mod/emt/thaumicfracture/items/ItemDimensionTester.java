package mod.emt.thaumicfracture.items;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.dimension.TeleporterWaysBetween;
import mod.emt.thaumicfracture.items.base.ItemBase;
import mod.emt.thaumicfracture.registry.ModDimensionsTF;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import org.jetbrains.annotations.NotNull;

// TODO: Remove when the way to get to the dimension becomes finalized
public class ItemDimensionTester extends ItemBase {
    public ItemDimensionTester() {
        super("dimension_tester", null);
        setMaxStackSize(1);
    }

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, @NotNull EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);

        if (!world.isRemote && player instanceof EntityPlayerMP) {
            int targetDimension = player.isSneaking() ? 0 : ConfigHandlerTF.theWaysBetween.dimensionId;

            if (player.dimension != targetDimension) {
                DimensionManager.initDimension(targetDimension);
                WorldServer targetWorld = DimensionManager.getWorld(targetDimension);

                if (targetWorld != null) {
                    player.changeDimension(targetDimension, new TeleporterWaysBetween());
                }
            }
        }

        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}