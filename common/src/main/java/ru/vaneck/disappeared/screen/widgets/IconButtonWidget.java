package ru.vaneck.disappeared.screen.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class IconButtonWidget extends Button {
    public final ResourceLocation ICON;

    public IconButtonWidget(int x, int y, int width, int height, ResourceLocation icon, OnPress onPress) {
        super(x, y, width, height, Component.empty(), onPress, smp->Component.empty());
        this.ICON = icon;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
//        this.extractDefaultSprite(guiGraphicsExtractor);
//        this.extractDefaultLabel(guiGraphicsExtractor.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        int x = getX()+width/2 - 8;
        int y = getY()+height/2 - 8;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ICON, x, y, 0, 0, 16, 16, 16, 16);
    }

    public IconButtonWidget withTooltip(Tooltip tooltip) {
        this.setTooltip(tooltip);
        return this;
    }
}
