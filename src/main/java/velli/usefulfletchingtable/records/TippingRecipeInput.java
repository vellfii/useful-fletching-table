package velli.usefulfletchingtable.records;

import net.minecraft.world.item.AirItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeInput;

public record TippingRecipeInput(ItemStack arrowItem, ItemStack materialItem, ItemStack modifierItem) implements RecipeInput {

    @Override
    public ItemStack getItem(int index) {
        return switch (index) {
            case 0 -> arrowItem;
            case 1 -> materialItem;
            case 2 -> modifierItem;
            default -> ItemStack.EMPTY;
        };
    }

    @Override
    public int size() {
        return 3;
    }
}
