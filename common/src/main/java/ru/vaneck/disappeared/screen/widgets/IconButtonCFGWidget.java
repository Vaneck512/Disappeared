package ru.vaneck.disappeared.screen.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import ru.vaneck.disappeared.DisappearedConstants;
import ru.vaneck.disappeared.config.DisappearedConfiguration;
import ru.vaneck.disappeared.keys.DisappearedKeys;
import ru.vaneck.disappeared.config.model.VConfigEntry;

public class IconButtonCFGWidget extends Button {
    private final VConfigEntry<Boolean> vConfigEntry;
    private final ResourceLocation icon;
    private final ResourceLocation DISABLED_OVERLAY = ResourceLocation.fromNamespaceAndPath(DisappearedConstants.MOD_ID, "textures/gui/icon/disabled_overlay.png");
    public static final DisappearedConfiguration CONFIGURATION = DisappearedConfiguration.CONFIGURATION;
    private Component defaultTooltipMessage;

    public IconButtonCFGWidget(int x, int y, int width, int height, ResourceLocation icon, VConfigEntry<Boolean> configEntry) {
        super(x, y, width, height, Component.empty(), b->{}, b->Component.empty());
        this.vConfigEntry = configEntry;
        this.icon = icon;
    }

    @Override
    public void onPress(@NotNull InputWithModifiers input) {
        super.onPress(input);
        this.vConfigEntry.setValue(!this.vConfigEntry.getValue());
    }

    @Override
    public boolean isActive() {
        if (!CONFIGURATION.ENABLE_MOD.getValue())
            return false;
        return super.isActive();
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
//        this.extractDefaultSprite(guiGraphicsExtractor);
//        this.extractDefaultLabel(guiGraphicsExtractor.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        int x = getX()+width/2 - 8;
        int y = getY()+height/2 - 8;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0, 0, 16, 16, 16, 16);
        if (!vConfigEntry.getValue() || !isActive())
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, DISABLED_OVERLAY, x, y, 0, 0, 16, 16, 16, 16);

    }

    public IconButtonCFGWidget withTooltip(Component tooltipMessage) {
        Component message;
        defaultTooltipMessage = tooltipMessage;
        if (!CONFIGURATION.ENABLE_MOD.getValue()) {
            Component key = DisappearedKeys.TOGGLE_ALL.getTranslatedKeyMessage();
            message = Component.nullToEmpty(
                    Component.translatable("disappeared.gui_components.tooltip.enable_mod_hotkey")
                            .getString().formatted(key.getString())
            );
        } else {
            message = tooltipMessage;
        }
        Tooltip tooltip = Tooltip.create(message);
        this.setTooltip(tooltip);
        return this;
    }

    public Component getDefaultTooltipMessage() {
        return defaultTooltipMessage;
    }
}
