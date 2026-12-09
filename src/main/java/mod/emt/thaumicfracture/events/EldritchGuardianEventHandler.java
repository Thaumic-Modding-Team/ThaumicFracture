package mod.emt.thaumicfracture.events;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.registry.ModDimensionsTF;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import thecodex6824.thaumicaugmentation.api.event.EntityInOuterLandsEvent;

@Mod.EventBusSubscriber(modid = ThaumicFracture.MOD_ID)
public class EldritchGuardianEventHandler {
    @SuppressWarnings("deprecation")
    @SubscribeEvent
    public static void onEntityInOuterLands(EntityInOuterLandsEvent event) {
        if (event.getEntity().world.provider.getDimension() == ModDimensionsTF.WAYS_BETWEEN.getId()) {
            event.setResult(Event.Result.ALLOW);
        }
    }
}
