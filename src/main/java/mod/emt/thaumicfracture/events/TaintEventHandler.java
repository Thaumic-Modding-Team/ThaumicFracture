package mod.emt.thaumicfracture.events;

import com.invadermonky.thaumicapi.api.event.world.SustainTaintEvent;
import com.invadermonky.thaumicapi.api.event.world.TaintFibreSpreadEvent;
import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.registry.ModDimensionsTF;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = ThaumicFracture.MOD_ID)
public class TaintEventHandler {
    @SubscribeEvent
    public static void onSustainTaint(SustainTaintEvent event) {
        if (event.getWorld().provider.getDimension() == ModDimensionsTF.WAYS_BETWEEN.getId()) {
            event.setCanSustainTaint(true);
        }
    }

    @SubscribeEvent
    public static void onTaintFibreSpread(TaintFibreSpreadEvent event) {
        if (event.getWorld().provider.getDimension() == ModDimensionsTF.WAYS_BETWEEN.getId()) {
            event.setResult(TaintFibreSpreadEvent.Result.ALLOW);
        }
    }
}
