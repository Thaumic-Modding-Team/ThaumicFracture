package mod.emt.thaumicfracture.items;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.blocks.BlockPortalFrame;
import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.dimension.TeleporterWaysBetween;
import mod.emt.thaumicfracture.network.PacketHandler;
import mod.emt.thaumicfracture.network.packets.PacketPlayerSwingArm;
import mod.emt.thaumicfracture.network.packets.PacketPortalFX;
import mod.emt.thaumicfracture.network.packets.PacketTeleportFX;
import mod.emt.thaumicfracture.utils.helpers.PlayerHelper;
import mod.emt.thaumicfracture.utils.helpers.WorldHelper;
import mod.emt.thaumicfracture.utils.libs.LibNames;
import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.common.IRarity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import thaumcraft.api.ThaumcraftMaterials;
import thaumcraft.common.entities.EntityFluxRift;
import thecodex6824.thaumicaugmentation.api.TASounds;

import java.util.List;
import java.util.Objects;

public class ItemFractureKnife extends ItemSword {
    private static final int TELEPORT_DURATION = 100;

    //NBT
    private static final String TELEPORT_DIMENSION = "TeleportDimension";
    private static final String TELEPORT_OWNER = "TeleportOwner";
    private static final String TELEPORT_PLATFORM = "TeleportPlatform";
    private static final String TELEPORT_RIFT = "TeleportRift";
    private static final String TELEPORT_TICKS = "TeleportTicks";

    public ItemFractureKnife() {
        super(ThaumcraftMaterials.TOOLMAT_VOID);
        this.setRegistryName(ThaumicFracture.MOD_ID, "fracture_knife");
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(ThaumicFracture.tabTF);
        this.setMaxDamage(0);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void hitEntity(LivingHurtEvent event) {
        if(event.getSource().getImmediateSource() instanceof EntityPlayer) {
            ItemStack heldStack = ((EntityPlayer) event.getSource().getImmediateSource()).getHeldItem(EnumHand.MAIN_HAND);
            if(!heldStack.isEmpty() && heldStack.getItem() instanceof ItemFractureKnife) {
                event.getSource().setDamageBypassesArmor();
            }
        }
    }

    @Override
    public @NotNull Multimap<String, AttributeModifier> getAttributeModifiers(@NotNull EntityEquipmentSlot slot, @NotNull ItemStack stack) {
        Multimap<String, AttributeModifier> multimap = HashMultimap.create();
        if (slot == EntityEquipmentSlot.MAINHAND) {
            multimap.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", 3.0 + ThaumcraftMaterials.TOOLMAT_VOID.getAttackDamage(), Constants.AttributeModifierOperation.ADD));
            multimap.put(SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", -2.0, Constants.AttributeModifierOperation.ADD));
        }
        return multimap;
    }

    @Override
    public boolean isEnchantable(@NotNull ItemStack stack) {
        return true;
    }

    @Override
    public boolean canApplyAtEnchantingTable(@NotNull ItemStack stack, @NotNull Enchantment enchantment) {
        return enchantment != Enchantments.MENDING && enchantment != Enchantments.UNBREAKING && super.canApplyAtEnchantingTable(stack, enchantment);
    }

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(@NotNull World world, @NotNull EntityPlayer player, @NotNull EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if(!world.isRemote && player instanceof EntityPlayerMP && !(player instanceof FakePlayer)) {
            if(this.isTeleporting(stack) || player.getCooldownTracker().hasCooldown(this)) {
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            }

            int currDimension = world.provider.getDimension();
            int waysBetweenId = ConfigHandlerTF.settings.dimensionId;

            if(player.isCreative() && player.isSneaking()) {
                //Creative teleporting
                this.startTeleport(world, player, stack, null, false);
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            }

            if(currDimension == waysBetweenId) {
                if(this.isOnPlatform(world, player)) {
                    //Teleporting from the platform to original dimension and position
                    this.startTeleport(world, player, stack, null, true);
                } else {
                    //Particles pointing to portal
                    this.pointToPortal(player);
                }

                PacketHandler.INSTANCE.sendTo(new PacketPlayerSwingArm(hand), (EntityPlayerMP) player);
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            } else {
                //Right-clicking a rift to teleport to The Ways Between
                RayTraceResult trace = PlayerHelper.rayTraceEntities(player, 1.0F);
                if(trace != null && trace.typeOfHit == RayTraceResult.Type.ENTITY && trace.entityHit instanceof EntityFluxRift) {
                    PacketHandler.INSTANCE.sendTo(new PacketPlayerSwingArm(hand), (EntityPlayerMP) player);
                    this.startTeleport(world, player, stack, (EntityFluxRift) trace.entityHit, false);
                    return new ActionResult<>(EnumActionResult.SUCCESS, stack);
                }
            }
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    public void onUpdate(@NotNull ItemStack stack, @NotNull World world, @NotNull Entity entity, int itemSlot, boolean isSelected) {
        super.onUpdate(stack, world, entity, itemSlot, isSelected);
        if(world.isRemote || !(entity instanceof EntityPlayerMP) || entity instanceof FakePlayer || !this.isTeleporting(stack)) {
            return;
        }

        EntityPlayerMP player = (EntityPlayerMP) entity;
        NBTTagCompound tag = stack.getTagCompound();

        if(tag == null) {
            return;
        }

        //Cancel teleporting if the player switches items or changes dimension
        if((player.getHeldItemMainhand() != stack && player.getHeldItemOffhand() != stack) || world.provider.getDimension() != tag.getInteger(TELEPORT_DIMENSION)
                || !tag.hasUniqueId(TELEPORT_OWNER) || !player.getUniqueID().equals(tag.getUniqueId(TELEPORT_OWNER))) {
            this.stopTeleport(stack);
            return;
        }

        int ticks = tag.getInteger(TELEPORT_TICKS) - 1;
        int riftId = tag.getInteger(TELEPORT_RIFT);
        boolean platform = tag.getBoolean(TELEPORT_PLATFORM);
        tag.setInteger(TELEPORT_TICKS, ticks);

        //Cancel if the targeted rift no longer exists
        if(riftId != -1) {
            Entity rift = world.getEntityByID(riftId);

            if(!(rift instanceof EntityFluxRift) || rift.isDead) {
                this.stopTeleport(stack);
                return;
            }
        }

        //Cancel if the player steps off the platform
        if(platform && !this.isOnPlatform(world, player)) {
            this.stopTeleport(stack);
            return;
        }

        //Update the teleportation animation
        if(ticks > 0 && ticks % 2 == 0) {
            float progress = 1.0F - (float) ticks / TELEPORT_DURATION;
            this.updateTeleportAnimation(world, player, riftId, platform, progress, false);
        }

        //Complete teleportation
        if(ticks <= 0) {
            this.updateTeleportAnimation(world, player, riftId, platform, 1.0F, true);
            this.stopTeleport(stack);

            if(world.provider.getDimension() == ConfigHandlerTF.settings.dimensionId) {
                this.leaveTheWaysBetween(world, player);
            } else {
                this.teleportToTheWaysBetween(world, player, stack);
            }
        }
    }

    public boolean isTeleporting(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.getInteger(TELEPORT_TICKS) > 0;
    }

    protected void startTeleport(World world, EntityPlayer player, ItemStack stack, @Nullable EntityFluxRift rift, boolean platform) {
        if(this.isTeleporting(stack) || player.getCooldownTracker().hasCooldown(this)) {
            return;
        }

        NBTTagCompound tag = stack.getTagCompound();

        if(tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }

        tag.setInteger(TELEPORT_TICKS, TELEPORT_DURATION);
        tag.setInteger(TELEPORT_DIMENSION, world.provider.getDimension());
        tag.setInteger(TELEPORT_RIFT, rift != null ? rift.getEntityId() : -1);
        tag.setBoolean(TELEPORT_PLATFORM, platform);
        tag.setUniqueId(TELEPORT_OWNER, player.getUniqueID());

        player.getCooldownTracker().setCooldown(this, 5 * 20);
        world.playSound(null, player.getPosition(), TASounds.ALTAR_SUMMON, SoundCategory.PLAYERS, 3.0F, 1.0F);
        this.updateTeleportAnimation(world, player, rift != null ? rift.getEntityId() : -1, platform, 0.0F, false);
    }

    protected void stopTeleport(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();

        if(tag != null) {
            tag.removeTag(TELEPORT_TICKS);
            tag.removeTag(TELEPORT_DIMENSION);
            tag.removeTag(TELEPORT_RIFT);
            tag.removeTag(TELEPORT_PLATFORM);
            //Remove Unique Id tag
            tag.removeTag(TELEPORT_OWNER + "Most");
            tag.removeTag(TELEPORT_OWNER + "Least");

            if(tag.isEmpty()) {
                stack.setTagCompound(null);
            }
        }
    }

    protected void updateTeleportAnimation(World world, EntityPlayer player, int riftId, boolean platform, float progress, boolean finished) {
        PacketHandler.INSTANCE.sendToAllAround(new PacketTeleportFX(world.provider.getDimension(), player.getEntityId(), riftId, platform, progress, finished, player.posX, player.posY, player.posZ),
                new NetworkRegistry.TargetPoint(world.provider.getDimension(), player.posX, player.posY, player.posZ, 48.0D)
        );
    }

    public void teleportToTheWaysBetween(World world, EntityPlayer player, ItemStack stack) {
        int waysBetweenId = ConfigHandlerTF.settings.dimensionId;
        World targetWorld = WorldHelper.getWorldObject(waysBetweenId, true);
        if(targetWorld != null) {
            player.changeDimension(waysBetweenId, new TeleporterWaysBetween(new SerializablePosition(player)));
        }
    }

    public void leaveTheWaysBetween(World world, EntityPlayer player) {
        //Teleporting from platform to original dimension and position
        SerializablePosition tpPosition = PlayerHelper.getSavedPlayerPosition(world.provider.getDimension(), player);
        if(tpPosition.isEmpty()) {
            ThaumicFracture.LOGGER.error("Unable to find saved teleport position for {}. Teleporting player to spawn.", player.getGameProfile().getName());
            World overworld = WorldHelper.getWorldObject(0, true);
            if(overworld == null) {
                return;
            }
            BlockPos spawnPos = player.getBedLocation(0);
            if(spawnPos == null) {
                spawnPos = overworld.getTopSolidOrLiquidBlock(overworld.getSpawnPoint());
            }
            tpPosition = new SerializablePosition(overworld, spawnPos);
        }
        PlayerHelper.teleportPlayer(player, tpPosition, false);
    }

    public void pointToPortal(EntityPlayer player) {
        //Particles pointing to portal
        BlockPos portalPos = player.world.findNearestStructure(LibNames.STRUCTURE_PORTAL, player.getPosition(), false);
        if (portalPos != null && player instanceof EntityPlayerMP) {
            double x = portalPos.getX() + 0.5D;
            double y = portalPos.getY() + 6.5D;
            double z = portalPos.getZ() + 0.5D;
            PacketHandler.INSTANCE.sendTo(new PacketPortalFX(x, y, z), (EntityPlayerMP) player);
            player.world.playSound(null, player.getPosition(), TASounds.IMPULSE_CANNON_BEAM_END, SoundCategory.PLAYERS, 1.5F, 1.5F);
            player.getCooldownTracker().setCooldown(this, 20);
        }
    }

    public boolean isOnPlatform(World world, EntityPlayer player) {
        return world.getBlockState(player.getPosition().down()).getBlock() instanceof BlockPortalFrame;
    }

    @Override
    public @NotNull IRarity getForgeRarity(@NotNull ItemStack stack) {
        return EnumRarity.EPIC;
    }

    @Override
    public boolean shouldCauseReequipAnimation(@NotNull ItemStack oldStack, @NotNull ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(@NotNull ItemStack stack, @Nullable World worldIn, @NotNull List<String> tooltip, @NotNull ITooltipFlag flagIn) {
        if(Minecraft.getMinecraft().player != null && Minecraft.getMinecraft().player.isCreative()) {
            tooltip.add(I18n.format("tooltip.thaumicfracture:fracture_knife.creative"));
        }
    }
}