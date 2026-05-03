package velli.usefulfletchingtable.client;

import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.behavior.AssignProfessionFromJobSite;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import velli.usefulfletchingtable.FletchingMenu;
import velli.usefulfletchingtable.UsefulFletchingTable;

import java.util.List;

public class FletchingScreen extends AbstractContainerScreen<FletchingMenu> {
    private final CyclingSlotBackground templateIcon = new CyclingSlotBackground(0);
    private final CyclingSlotBackground baseIcon = new CyclingSlotBackground(1);
    private final CyclingSlotBackground additionalIcon = new CyclingSlotBackground(2);
    private static final Identifier CONTAINER_TEXTURE = Identifier.fromNamespaceAndPath("useful-fletching-table", "textures/gui/container/fletching.png");
    private static final Identifier EMPTY_SLOT_ARROW = Identifier.fromNamespaceAndPath(
            UsefulFletchingTable.MOD_ID,
            "container/slot/arrow"
    );
    private static final Identifier EMPTY_SLOT_DUST = Identifier.fromNamespaceAndPath(
            UsefulFletchingTable.MOD_ID,
            "container/slot/dust"
    );
    private static final Identifier EMPTY_SLOT_EYE = Identifier.fromNamespaceAndPath(
            UsefulFletchingTable.MOD_ID,
            "container/slot/fermented_spider_eye"
    );

    private static final FletchingTooltipRenderer tooltipRenderer = new FletchingTooltipRenderer();

    public FletchingScreen(FletchingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.titleLabelX = 45;
        this.titleLabelY = 15;
        addRenderableOnly(tooltipRenderer);
        previousItem = ItemStack.EMPTY;
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        addRenderableOnly(tooltipRenderer);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE, this.leftPos, this.topPos, 0.0f, 0.0f, this.imageWidth, this.imageHeight, BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);
        this.templateIcon.extractRenderState(this.menu, graphics, a, this.leftPos, this.topPos);
        this.baseIcon.extractRenderState(this.menu, graphics, a, this.leftPos, this.topPos);
        this.additionalIcon.extractRenderState(this.menu, graphics, a, this.leftPos, this.topPos);
    }

    private static ItemStack previousItem = ItemStack.EMPTY;

    @Override
    protected void containerTick() {
        super.containerTick();
        this.templateIcon.tick(List.of(EMPTY_SLOT_ARROW));
        this.additionalIcon.tick(List.of(EMPTY_SLOT_DUST, EMPTY_SLOT_EYE));
        ItemStack resultItemStack = getMenu().getItems().get(getMenu().getResultSlot());
        if (resultItemStack.getItem() != Items.AIR) {
            tooltipRenderer.lines = resultItemStack.getTooltipLines(
                    Item.TooltipContext.of(minecraft.level), minecraft.player, TooltipFlag.Default.NORMAL
            );
        }

        if (resultItemStack.getItem() == Items.AIR && previousItem.getItem() == Items.AIR) tooltipRenderer.lines = List.of();
        tooltipRenderer.screen = this;
        previousItem = resultItemStack;
    }
}
