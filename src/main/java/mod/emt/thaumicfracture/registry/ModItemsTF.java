package mod.emt.thaumicfracture.registry;


import mod.emt.thaumicfracture.items.ItemFractureKnife;
import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

public class ModItemsTF {
    public static ItemFractureKnife FRACTURE_KNIFE;

    public static final List<Item> MOD_ITEMS = new ArrayList<>();

    public static void initItems() {
        MOD_ITEMS.add(FRACTURE_KNIFE = new ItemFractureKnife());
    }
}
