package velli.usefulfletchingtable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import velli.usefulfletchingtable.records.TippingRecipeInput;

import java.util.Optional;

public class TippingRecipe implements Recipe<@NotNull TippingRecipeInput> {

    public static final MapCodec<TippingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        ItemStackTemplate.CODEC.fieldOf("result").forGetter(TippingRecipe::getResult),
                        Ingredient.CODEC.fieldOf("arrowItem").forGetter(TippingRecipe::getArrowItem),
                        Ingredient.CODEC.fieldOf("materialItem").forGetter(TippingRecipe::getMaterialItem),
                        Ingredient.CODEC.optionalFieldOf("modifierItem").forGetter(TippingRecipe::getModifierItem)
                ).apply(instance, TippingRecipe::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, TippingRecipe> STREAM_CODEC = StreamCodec.composite(
            ItemStackTemplate.STREAM_CODEC,
            TippingRecipe::getResult,
            Ingredient.CONTENTS_STREAM_CODEC,
            TippingRecipe::getArrowItem,
            Ingredient.CONTENTS_STREAM_CODEC,
            TippingRecipe::getMaterialItem,
            Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC,
            TippingRecipe::getModifierItem,
            TippingRecipe::new
    );

    public static final RecipeSerializer<TippingRecipe> TIPPING_RECIPE_SERIALIZER = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER,
            Identifier.fromNamespaceAndPath(UsefulFletchingTable.MOD_ID, "tipping"),
            new RecipeSerializer<>(TippingRecipe.CODEC, TippingRecipe.STREAM_CODEC)
    );

    public static final RecipeType<TippingRecipe> TIPPING_RECIPE_TYPE = Registry.register(
            BuiltInRegistries.RECIPE_TYPE,
            Identifier.fromNamespaceAndPath(UsefulFletchingTable.MOD_ID, "tipping"),
            new RecipeType<TippingRecipe>() { }
    );

    private final ItemStackTemplate result;
    private final Ingredient arrowItem;
    private final Ingredient materialItem;
    private final Optional<Ingredient> modifierItem;

    public TippingRecipe(ItemStackTemplate result, Ingredient arrowItem, Ingredient materialItem, Optional<Ingredient> modifierItem) {
        this.arrowItem = arrowItem;
        this.materialItem = materialItem;
        this.modifierItem = modifierItem;

        this.result = result;
    }



    public ItemStackTemplate getResult() {
        return result;
    }

    public Ingredient getArrowItem() {
        return arrowItem;
    }

    public Ingredient getMaterialItem() {
        return materialItem;
    }

    public Optional<Ingredient> getModifierItem() {
        return modifierItem;
    }


    @Override
    public boolean matches(TippingRecipeInput input, Level level) {
        boolean arrowItemPass = arrowItem.test(input.arrowItem());
        boolean materialItemPass = materialItem.test(input.materialItem());
        boolean modifierItemPass;
        if (modifierItem.isPresent()) {
            modifierItemPass = modifierItem.get().test(input.modifierItem());
        } else {
            modifierItemPass = input.modifierItem().getItem() == Items.AIR;
        }
        return arrowItemPass && materialItemPass && modifierItemPass;
    }

    @Override
    public ItemStack assemble(TippingRecipeInput input) {
        return result.create().copy();
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "tipping";
    }

    @Override
    public RecipeSerializer<? extends Recipe<TippingRecipeInput>> getSerializer() {
        return TippingRecipe.TIPPING_RECIPE_SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<TippingRecipeInput>> getType() {
        return TippingRecipe.TIPPING_RECIPE_TYPE;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return null;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
