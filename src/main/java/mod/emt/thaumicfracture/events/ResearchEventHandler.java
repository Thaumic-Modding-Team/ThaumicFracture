package mod.emt.thaumicfracture.events;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import thaumcraft.api.capabilities.IPlayerKnowledge;
import thaumcraft.api.capabilities.ThaumcraftCapabilities;

@Mod.EventBusSubscriber(modid = ThaumicFracture.MOD_ID)
public class ResearchEventHandler {
    @SubscribeEvent
    public static void checkResearch(TickEvent.PlayerTickEvent event) {
        if(event.player.ticksExisted % 40 == 0 && event.player instanceof EntityPlayerMP && event.player.dimension == ConfigHandlerTF.theWaysBetween.dimensionId) {
            EntityPlayerMP player = (EntityPlayerMP) event.player;
            if(!ThaumcraftCapabilities.knowsResearchStrict(player, "m_ENTER_THE_WAYS_BETWEEN")) {
                IPlayerKnowledge knowledge = ThaumcraftCapabilities.getKnowledge(player);
                if(knowledge.addResearch("m_ENTER_THE_WAYS_BETWEEN")) {
                    knowledge.sync(player);
                    player.sendStatusMessage(new TextComponentTranslation("chat.thaumicfracture:entered_the_ways_between").setStyle(new Style().setColor(TextFormatting.DARK_PURPLE)), true);
                }
            }
        }
    }
}
