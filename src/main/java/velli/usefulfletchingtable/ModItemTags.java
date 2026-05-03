package velli.usefulfletchingtable;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModItemTags {

    public static final TagKey<Item> FLETCHING_MOD = bind("fletching_mod");

    private static TagKey<Item> bind(final String name) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(UsefulFletchingTable.MOD_ID, name));
    }

    public static void init() {}
}
