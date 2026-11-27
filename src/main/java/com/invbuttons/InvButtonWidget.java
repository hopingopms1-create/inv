package com.invbuttons;

import com.invbuttons.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.DrawnTextConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Ek inventory button. Click = command chalao.
 * Edit mode me: left-click dabake drag karo, chhodte hi position save.
 *
 * 1.21.11 fixes:
 *  - ButtonWidget ke andar nested class "Text" hai, isliye net.minecraft.text.Text fully-qualified likha hai.
 *  - render/renderWidget/drawButton final hain, isliye drawIcon() me apna drawing kiya.
 *  - DrawContext.drawBorder hat gaya, isliye fill() se border banaya.
 */
public class InvButtonWidget extends ButtonWidget.Text {

    private final ButtonConfig.Entry entry;
    private final HandledScreen<?> screen;
    private final ItemStack icon;

    private boolean dragging, prevDown;
    private int grabX, grabY;

    public InvButtonWidget(HandledScreen<?> screen, ButtonConfig.Entry entry) {
        super(0, 0, entry.size, entry.size, net.minecraft.text.Text.literal(entry.name),
                btn -> InvButtonsMod.press(entry), DEFAULT_NARRATION_SUPPLIER);
        this.entry = entry;
        this.screen = screen;
        this.icon = new ItemStack(Registries.ITEM.get(Identifier.of(entry.item)));
        this.setAlpha(0f); // vanilla button background chhupa do, hum apna style draw karte hain
        setTooltip(Tooltip.of(net.minecraft.text.Text.literal(
                entry.name + "  \u00a77(/" + strip(entry.command) + ")")));
    }

    private static String strip(String c) {
        return c.startsWith("/") ? c.substring(1) : c;
    }

    // render()/renderWidget() final hain. Vanilla renderWidget drawIcon() ko call karta hai,
    // isliye position, drag aur poora drawing yahin hota hai. (Vanilla background alpha 0 hai.)
    @Override
    protected void drawIcon(DrawContext ctx, int mouseX, int mouseY, float delta) {
        HandledScreenAccessor acc = (HandledScreenAccessor) screen;
        int px = acc.invbuttons$getX(), py = acc.invbuttons$getY();

        if (InvButtonsMod.editMode) handleDrag(mouseX, mouseY, px, py);

        setX(px + entry.x);
        setY(py + entry.y);
        setWidth(entry.size);
        setHeight(entry.size);

        boolean hovered = mouseX >= getX() && mouseX < getX() + entry.size
                && mouseY >= getY() && mouseY < getY() + entry.size;

        ButtonStyle.byId(entry.style).draw(ctx, getX(), getY(), entry.size, hovered);
        ctx.drawItem(icon, getX() + (entry.size - 16) / 2, getY() + (entry.size - 16) / 2);

        if (InvButtonsMod.editMode) {
            int col = dragging ? 0xFF55FF55 : 0xFFFFFF55;
            int x1 = getX() - 1, y1 = getY() - 1;
            int x2 = getX() + entry.size + 1, y2 = getY() + entry.size + 1;
            ctx.fill(x1, y1, x2, y1 + 1, col);
            ctx.fill(x1, y2 - 1, x2, y2, col);
            ctx.fill(x1, y1, x1 + 1, y2, col);
            ctx.fill(x2 - 1, y1, x2, y2, col);
        }
    }

    // Vanilla label nahi chahiye.
    @Override
    protected void drawLabel(DrawnTextConsumer drawer) { }

    private void handleDrag(int mouseX, int mouseY, int px, int py) {
        long win = MinecraftClient.getInstance().getWindow().getHandle();
        boolean down = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean over = mouseX >= getX() && mouseX < getX() + entry.size
                && mouseY >= getY() && mouseY < getY() + entry.size;

        if (down && !prevDown && over) { // sirf click ki shuruaat pe pakdo
            dragging = true;
            grabX = mouseX - getX();
            grabY = mouseY - getY();
        }
        if (dragging && down) {
            entry.x = mouseX - grabX - px;
            entry.y = mouseY - grabY - py;
        }
        if (dragging && !down) {
            dragging = false;
            ButtonConfig.save();
        }
        prevDown = down;
    }
}
