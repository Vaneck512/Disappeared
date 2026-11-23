package ru.vaneck.disappeared.screen.widgets;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3x2fStack;
import ru.vaneck.disappeared.files.SoundInstanceRecord;
import ru.vaneck.disappeared.files.SoundResourcesCache;
import ru.vaneck.disappeared.sound.SoundManager;

import java.util.List;

public class SoundListWidget extends ContainerObjectSelectionList<SoundListWidget.SoundListEntry> {

    private boolean scrolling;

    public SoundListWidget(Minecraft minecraft, int x, int width, int height, int y, int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
        this.setX(x);

        SoundResourcesCache.ALL_SOUNDS.forEach(record -> addEntry(new SoundListEntry(record)));
    }

    @Override
    protected void renderListBackground(GuiGraphics guiGraphics) {
    }

    @Override
    protected void renderListSeparators(GuiGraphics guiGraphics) {
    }

    public int scrollbarWidth() {
        return 12;
    }

    @Override
    protected int scrollBarX() {
        return super.scrollBarX() - 13;
    }

    @Override
    public int getRight() {
        return super.getRight();
    }

    @Override
    public int getRowWidth() {
        return this.width - this.scrollbarWidth() - 4;
    }

    @Override
    public boolean updateScrolling(@NotNull MouseButtonEvent event) {
        this.scrolling = this.scrollbarVisible() && this.isValidClickButton(event.buttonInfo()) && this.isOverScrollbar(event.x(), event.y());
        return super.updateScrolling(event);
    }

    @Override
    public void onRelease(@NotNull MouseButtonEvent event) {
        super.onRelease(event);
        this.scrolling = false;
    }

    @Override
    protected boolean isOverScrollbar(double mouseX, double mouseY) {
        return mouseX >= (double)this.scrollBarX() && mouseX <= (double)(this.scrollBarX() + scrollbarWidth()) && mouseY >= (double)this.getY() && mouseY < (double)this.getBottom();
    }

    private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("widget/scroller");
    private static final ResourceLocation SCROLLER_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("widget/scroller_background");

    @Override
    protected void renderScrollbar(GuiGraphics guiGraphics, int mouseX, int mouseY) {

        if (this.scrollbarVisible()) {
            guiGraphics.enableScissor(scrollBarX(), scrollBarY()+2, scrollBarX()+scrollbarWidth()-1, scrollBarY()+scrollerHeight());
            int i = this.scrollBarX();
            int j = this.scrollerHeight();
            int k = this.scrollBarY();
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND_SPRITE, i, this.getY(), scrollbarWidth(), this.getHeight());
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_SPRITE, i, k, scrollbarWidth(), j);
            if (this.isOverScrollbar((double)mouseX, (double)mouseY)) {
            guiGraphics.requestCursor(this.scrolling ? CursorTypes.RESIZE_NS : CursorTypes.POINTING_HAND);
            }
            guiGraphics.disableScissor();
        }

    }

    public boolean isScrollable() {
        return scrollbarVisible();
    }

    public static class SoundListEntry extends ContainerObjectSelectionList.Entry<SoundListEntry> {
        private static int count = 0;
        private final int id;
        private final SoundInstanceRecord soundInstanceRecord;
        private final SliderCFGWidget volumeSlider;
        private final IconButtonWidget playButton;
        private final Checkbox activeCheckbox;

        public SoundListEntry(SoundInstanceRecord record) {
            super();
            count++;
            this.id = count;
            this.soundInstanceRecord = record;

            this.activeCheckbox = Checkbox.builder(Component.empty(), Minecraft.getInstance().font)
                    .pos(0, 0)
                    .selected(soundInstanceRecord.active)
                    .onValueChange((cb, b) -> soundInstanceRecord.active = b)
                    .build();

            this.playButton = new IconButtonWidget(0, 0, 17, 17,
                    ResourceLocation.parse("disappeared:textures/gui/icon/play_icon.png"), b -> {
                        SoundManager.stopAll();

                        SoundManager.playSound(
                                soundInstanceRecord.path, instance -> {
                                    instance.setVolume(soundInstanceRecord.volume);
                                    instance.setRelative(true);
                                }
                        );
            }) {
                @Override
                protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
                    super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
                    int iconX = getX() + width / 2 - 8;
                    int iconY = getY() + height / 2 - 9;

                    Matrix3x2fStack poseStack = guiGraphics.pose();
                    poseStack.pushMatrix();

                    poseStack.translate(iconX, iconY);

                    float scale = 17.0F / 24.0F;
                    poseStack.scale(scale, scale);

                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ICON, 0, 0, 0, 0, 24, 24, 24, 24);

                    poseStack.popMatrix();
                }
            };

            this.volumeSlider = new SliderCFGWidget(0, 0, 100, 20, Component.literal("Volume"), soundInstanceRecord.volume, soundInstanceRecord);
        }

        @Override
        public void renderContent(GuiGraphics guiGraphics, int mouseX, int mouseY, boolean b, float partialTick) {
            int left = getX();
            int top = getY();
            int right = left + getWidth();
            int bottom = top + getHeight();

            int color1 = 0x15FFFFFF;
            int color2 = 0x25FFFFFF;
            int color3 = 0x40FFFFFF;

            int color = isMouseOver(mouseX, mouseY) ? color3 :  (id % 2 == 0 ? color1 : color2);
            guiGraphics.fill(left, top, right, bottom, color);

            activeCheckbox.setPosition(right - 25, bottom - 25);
            activeCheckbox.renderWidget(guiGraphics, mouseX, mouseY, partialTick);

            playButton.setPosition(right - 45, bottom - 25);
            playButton.render(guiGraphics, mouseX, mouseY, partialTick);

            volumeSlider.setPosition(left + 5, bottom - 25);
            volumeSlider.renderWidget(guiGraphics, mouseX, mouseY, partialTick);

            String rawName = soundInstanceRecord.fileName;
            int maxLength = 35;
            String fileName;

            if (rawName.length() > maxLength) {
                String dots = "...";
                int charsToKeep = (maxLength - dots.length()) / 2;
                int endChars = maxLength - dots.length() - charsToKeep;

                fileName = rawName.substring(0, charsToKeep)
                        + dots
                        + rawName.substring(rawName.length() - endChars);
            } else {
                fileName = rawName;
            }

            guiGraphics.drawString(Minecraft.getInstance().font, fileName, left + 5, top + 5, 0xFFFFFFFF, !isMouseOver(mouseX, mouseY));

        }

        @Override
        public int getContentRight() {
            return super.getContentRight() - 13;
        }

        @Override
        public int getWidth() {
            return super.getWidth() - 13;
        }

        @Override
        public @NotNull List<? extends NarratableEntry> narratables() {
            return List.of(this.activeCheckbox, this.volumeSlider, this.playButton);
        }

        @Override
        public @NotNull List<? extends GuiEventListener> children() {
            return List.of(this.activeCheckbox, this.volumeSlider, this.playButton);
        }
    }
}

