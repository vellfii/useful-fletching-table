package velli.usefulfletchingtable;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipePropertySet;

public class ModRecipePropertySet {
    public static final ResourceKey<? extends Registry<RecipePropertySet>> TYPE_KEY = ResourceKey.createRegistryKey(
        Identifier.fromNamespaceAndPath(UsefulFletchingTable.MOD_ID, "recipe_property_set")
    );
    public static final ResourceKey<RecipePropertySet> FLETCHING_ARROW = registerKey("fletching_arrow");
    public static final ResourceKey<RecipePropertySet> FLETCHING_MATERIAL = registerKey("fletching_material");
    public static final ResourceKey<RecipePropertySet> FLETCHING_MODIFIER = registerKey("fletching_modifier");

    private static ResourceKey<RecipePropertySet> registerKey(final String name) {
        return ResourceKey.create(TYPE_KEY, Identifier.fromNamespaceAndPath(UsefulFletchingTable.MOD_ID, name));
    }

    public static void init() {};
}
