package velli.usefulfletchingtable.client;

import com.mojang.authlib.minecraft.client.MinecraftClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;

import java.util.List;

public class FletchingTooltipRenderer implements Renderable {
    public List<Component> lines = List.of();
    public Screen screen;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
    List<ClientTooltipComponent> clientLines = lines.stream().map(Component::getVisualOrderText).map(ClientTooltipComponent::create).toList();

        int longestLine = 0;
        for (ClientTooltipComponent line : clientLines) {
            longestLine = Math.max(longestLine, line.getWidth(screen.getFont()));
        }

        if (!lines.isEmpty()) {
            graphics.tooltip(
                    screen.getFont(),
                    clientLines,
                    screen.width / 2 + 28, screen.height / 2 - 30 - lines.size() * 9 - lines.size(),
                    DefaultTooltipPositioner.INSTANCE, null
            );
        }
    }
}
