package velli.usefulfletchingtable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import velli.usefulfletchingtable.records.TippingRecipeInput;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class FletchingMenu extends AbstractContainerMenu {
    public static final int TEMPLATE_SLOT = 0;
    public static final int BASE_SLOT = 1;
    public static final int ADDITIONAL_SLOT = 2;
    public static final int RESULT_SLOT = 3;
    public static final int TEMPLATE_SLOT_X_PLACEMENT = 8;
    public static final int BASE_SLOT_X_PLACEMENT = 26;
    public static final int ADDITIONAL_SLOT_X_PLACEMENT = 44;
    private static final int RESULT_SLOT_X_PLACEMENT = 98;
    public static final int SLOT_Y_PLACEMENT = 48;
    private Level level;
    private RecipePropertySet arrowItemTest;
    private RecipePropertySet materialItemTest;
    private RecipePropertySet modifierItemTest;
    private final DataSlot hasRecipeError = DataSlot.standalone();
    private static final int INVENTORY_SLOTS_PER_ROW = 9;
    private static final int INVENTORY_ROWS = 3;
    private static final int INPUT_SLOT_START = 0;
    protected final ContainerLevelAccess access;
    protected final Player player;
    protected final Container inputSlots;
    protected final ResultContainer resultSlots = new ResultContainer() {
        {
            Objects.requireNonNull(FletchingMenu.this);
        }

        @Override
        public void setChanged() {
            FletchingMenu.this.slotsChanged(this);
        }
    };
    private final int resultSlotIndex;

    protected boolean mayPickup(final Player player, final boolean hasItem) {
        return true;
    }

    protected void onTake(final Player player, final ItemStack carried) {
        carried.onCraftedBy(player, carried.getCount());
        this.resultSlots.awardUsedRecipes(player, this.getRelevantItems());
        this.shrinkStackInSlot(0);
        this.shrinkStackInSlot(1);
        this.shrinkStackInSlot(2);
        this.access.execute((level, pos) -> level.levelEvent(1044, pos, 0));
    }

    private List<ItemStack> getRelevantItems() {
        return List.of(this.inputSlots.getItem(0), this.inputSlots.getItem(1), this.inputSlots.getItem(2));
    }

    private void shrinkStackInSlot(final int slot) {
        ItemStack stack = this.inputSlots.getItem(slot);
        if (!stack.isEmpty()) {
            stack.shrink(1);
            this.inputSlots.setItem(slot, stack);
        }
    }

    protected boolean isValidBlock(final BlockState state) {
        return state.is(ModBlocks.FLETCHING_TABLE);
    }

    public FletchingMenu(final int containerId, final Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public FletchingMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
        this(containerId, inventory, access, inventory.player.level());
    }

    private FletchingMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access, final Level level) {
        this(ModMenuType.FLETCHING, containerId, inventory, access, createInputSlotDefinitions(level.recipeAccess()));
        this.level = level;
        this.arrowItemTest = level.recipeAccess().propertySet(ModRecipePropertySet.FLETCHING_ARROW);
        this.materialItemTest = level.recipeAccess().propertySet(ModRecipePropertySet.FLETCHING_MATERIAL);
        this.modifierItemTest = level.recipeAccess().propertySet(ModRecipePropertySet.FLETCHING_MODIFIER);
        this.addDataSlot(this.hasRecipeError).set(0);
    }

    private static ItemCombinerMenuSlotDefinition createInputSlotDefinitions(final RecipeAccess recipes) {
        RecipePropertySet arrowItemTest = recipes.propertySet(ModRecipePropertySet.FLETCHING_ARROW);
        RecipePropertySet materialItemTest = recipes.propertySet(ModRecipePropertySet.FLETCHING_MATERIAL);
        RecipePropertySet modifierItemTest = recipes.propertySet(ModRecipePropertySet.FLETCHING_MODIFIER);
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(0, 8+9+18, 48, materialItemTest::test)
                .withSlot(1, 26+9+18, 48, arrowItemTest::test)
                .withSlot(2, 44+9+18, 48, modifierItemTest::test)
                .withResultSlot(3, 98+9+18, 48)
                .build();
    }

    public FletchingMenu(
            @Nullable final MenuType<?> menuType,
            final int containerId,
            final Inventory inventory,
            final ContainerLevelAccess access,
            final ItemCombinerMenuSlotDefinition itemInputSlots
    ) {
        super(menuType, containerId);
        this.access = access;
        this.player = inventory.player;
        this.inputSlots = this.createContainer(itemInputSlots.getNumOfInputSlots());
        this.resultSlotIndex = itemInputSlots.getResultSlotIndex();
        this.createInputSlots(itemInputSlots);
        this.createResultSlot(itemInputSlots);
        this.addStandardInventorySlots(inventory, 8, 84);
    }

    private void createInputSlots(final ItemCombinerMenuSlotDefinition itemInputSlots) {
        for (final ItemCombinerMenuSlotDefinition.SlotDefinition slot : itemInputSlots.getSlots()) {
            this.addSlot(new Slot(this.inputSlots, slot.slotIndex(), slot.x(), slot.y()) {
                {
                    Objects.requireNonNull(FletchingMenu.this);
                }

                @Override
                public boolean mayPlace(final ItemStack itemStack) {
                    if (slot.slotIndex() == 0 && !isArrowItem(itemStack)) return false;
                    if (slot.slotIndex() == 1 && (isArrowItem(itemStack) || isModifierItem(itemStack))) return false;
                    if (slot.slotIndex() == 2 && !isModifierItem(itemStack)) return false;
                    return true;
                }

                private boolean isArrowItem(ItemStack stack) {
                    return stack.is(ItemTags.ARROWS);
                }

                private boolean isModifierItem(ItemStack stack) {
                    return stack.is(ModItemTags.FLETCHING_MOD);
                }
            });
        }
    }

    private void createResultSlot(final ItemCombinerMenuSlotDefinition itemInputSlots) {
        this.addSlot(new Slot(this.resultSlots, itemInputSlots.getResultSlot().slotIndex(), itemInputSlots.getResultSlot().x(), itemInputSlots.getResultSlot().y()) {
            {
                Objects.requireNonNull(FletchingMenu.this);
            }
            @Override
            public boolean mayPlace(final ItemStack itemStack) {
                return false;
            }

            @Override
            public boolean mayPickup(final Player player) {
                return FletchingMenu.this.mayPickup(player, this.hasItem());
            }

            @Override
            public void onTake(final Player player, final ItemStack carried) {
                FletchingMenu.this.onTake(player, carried);
            }

        });
    }

    public void createResult() {
        TippingRecipeInput input = this.createRecipeInput();
        Optional<RecipeHolder<TippingRecipe>> foundRecipe;
        if (this.level instanceof ServerLevel serverLevel) {
            foundRecipe = serverLevel.recipeAccess().getRecipeFor(TippingRecipe.TIPPING_RECIPE_TYPE, input, serverLevel);
        } else {
            foundRecipe = Optional.empty();
        }

        foundRecipe.ifPresentOrElse(recipe -> {
            ItemStack result = ((TippingRecipe)recipe.value()).assemble(input);
            this.resultSlots.setRecipeUsed(recipe);
            this.resultSlots.setItem(0, result);
        }, () -> {
            this.resultSlots.setRecipeUsed(null);
            this.resultSlots.setItem(0, ItemStack.EMPTY);
        });
    }

    private TippingRecipeInput createRecipeInput() {
        return new TippingRecipeInput(this.inputSlots.getItem(0), this.inputSlots.getItem(1), this.inputSlots.getItem(2));
    }

    private SimpleContainer createContainer(final int size) {
        return new SimpleContainer(size) {
            {
                Objects.requireNonNull(FletchingMenu.this);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                FletchingMenu.this.slotsChanged(this);
            }
        };
    }

    @Override
    public void slotsChanged(final Container container) {
        super.slotsChanged(container);
        if (container == this.inputSlots) {
            this.createResult();
        }
    }

    @Override
    public void removed(final Player player) {
        super.removed(player);
        clearContainer(player, inputSlots);
    }

    @Override
    public boolean stillValid(final Player player) {
        return this.access.evaluate((level, pos) -> !this.isValidBlock(level.getBlockState(pos)) ? false : player.isWithinBlockInteractionRange(pos, 4.0), true);
    }

    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            int inventorySlotStart = this.getInventorySlotStart();
            int useRowSlotEnd = this.getUseRowEnd();
            if (slotIndex == this.getResultSlot()) {
                stack.getItem().onCraftedBy(stack, player);
                if (!this.moveItemStackTo(stack, inventorySlotStart, useRowSlotEnd, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(stack, clicked);
            } else if (slotIndex >= 0 && slotIndex < this.getResultSlot()) {
                if (!this.moveItemStackTo(stack, inventorySlotStart, useRowSlotEnd, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.canMoveIntoInputSlots(stack) && slotIndex >= this.getInventorySlotStart() && slotIndex < this.getUseRowEnd()) {
                if (!this.moveItemStackTo(stack, 0, this.getResultSlot(), false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= this.getInventorySlotStart() && slotIndex < this.getInventorySlotEnd()) {
                if (!this.moveItemStackTo(stack, this.getUseRowStart(), this.getUseRowEnd(), false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= this.getUseRowStart()
                    && slotIndex < this.getUseRowEnd()
                    && !this.moveItemStackTo(stack, this.getInventorySlotStart(), this.getInventorySlotEnd(), false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stack.getCount() == clicked.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stack);
            if (slotIndex == 0) {
                player.drop(stack, false);
            }
        }

        return clicked;
    }

    protected boolean canMoveIntoInputSlots(final ItemStack stack) {
        return true;
//        if (this.materialItemTest.test(stack) && !this.getSlot(0).hasItem()) {
//            return true;
//        } else {
//            return this.arrowItemTest.test(stack) && !this.getSlot(1).hasItem() ? true : this.modifierItemTest.test(stack) && !this.getSlot(2).hasItem();
//        }
    }

    public boolean hasRecipeError() {
        return this.hasRecipeError.get() > 0;
    }

    public int getResultSlot() {
        return this.resultSlotIndex;
    }

    private int getInventorySlotStart() {
        return this.getResultSlot() + 1;
    }

    private int getInventorySlotEnd() {
        return this.getInventorySlotStart() + 27;
    }

    private int getUseRowStart() {
        return this.getInventorySlotEnd();
    }

    private int getUseRowEnd() {
        return this.getUseRowStart() + 9;
    }
}
