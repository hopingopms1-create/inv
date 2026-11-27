package com.invbuttons;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

/**
 * /invbutton se khulne wali settings GUI.
 * Upar: Mod / Containers / Edit mode toggles.
 * Beech: har button ke liye ON/OFF toggle (pages me).
 */
public class InvButtonsScreen extends Screen {

    private static final int PER_PAGE = 4;
    private int page = 0;

    public InvButtonsScreen() {
        super(Text.literal("Inventory Buttons"));
    }

    private static Text onOff(String label, boolean on) {
        return Text.literal(label + ": ").append(Text.literal(on ? "ON" : "OFF").formatted(on
                ? net.minecraft.util.Formatting.GREEN : net.minecraft.util.Formatting.RED));
    }

    @Override
    protected void init() {
        ButtonConfig cfg = ButtonConfig.get();
        int cx = this.width / 2;

        // --- global toggles ---
        addDrawableChild(ButtonWidget.builder(onOff("Mod", cfg.enabled), b -> {
            cfg.enabled = !cfg.enabled;
            ButtonConfig.save();
            b.setMessage(onOff("Mod", cfg.enabled));
        }).dimensions(cx - 152, 34, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(onOff("Containers", cfg.showInContainers), b -> {
            cfg.showInContainers = !cfg.showInContainers;
            ButtonConfig.save();
            b.setMessage(onOff("Containers", cfg.showInContainers));
        }).dimensions(cx - 50, 34, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(onOff("Edit", InvButtonsMod.editMode), b -> {
            InvButtonsMod.editMode = !InvButtonsMod.editMode;
            b.setMessage(onOff("Edit", InvButtonsMod.editMode));
        }).dimensions(cx + 52, 34, 100, 20).build());

        // --- per-button toggles (paged) ---
        List<ButtonConfig.Entry> list = cfg.buttons;
        int pages = Math.max(1, (list.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);

        int start = page * PER_PAGE;
        for (int i = start; i < Math.min(list.size(), start + PER_PAGE); i++) {
            ButtonConfig.Entry e = list.get(i);
            int row = i - start;
            int rowY = 66 + row * 22;
            addDrawableChild(ButtonWidget.builder(rowText(i, e), b -> {
                e.enabled = !e.enabled;
                ButtonConfig.save();
                b.setMessage(rowText(list.indexOf(e), e));
            }).dimensions(cx - 152, rowY, 244, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("Edit"),
                    b -> this.client.setScreen(new ButtonEditScreen(this, e)))
                    .dimensions(cx + 96, rowY, 56, 20).build());
        }

        // --- paging ---
        ButtonWidget prev = ButtonWidget.builder(Text.literal("<"), b -> {
            page--;
            clearAndInit();
        }).dimensions(cx - 152, 66 + PER_PAGE * 22 + 2, 20, 20).build();
        prev.active = page > 0;
        addDrawableChild(prev);

        ButtonWidget next = ButtonWidget.builder(Text.literal(">"), b -> {
            page++;
            clearAndInit();
        }).dimensions(cx + 132, 66 + PER_PAGE * 22 + 2, 20, 20).build();
        next.active = page < pages - 1;
        addDrawableChild(next);

        // --- new button + done ---
        int by = 66 + PER_PAGE * 22 + 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("+ New Button"), b -> {
            ButtonConfig.Entry ne = new ButtonConfig.Entry("New Button", "spawn", "minecraft:paper",
                    180, (list.size() % 8) * 22);
            list.add(ne);
            ButtonConfig.save();
            page = (list.size() - 1) / PER_PAGE;
            this.client.setScreen(new ButtonEditScreen(this, ne));
        }).dimensions(cx - 128, by, 126, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(cx + 2, by, 126, 20).build());
    }

    private static Text rowText(int index, ButtonConfig.Entry e) {
        return onOff("#" + (index + 1) + " " + e.name + " §7(/" + e.command + ")§r", e.enabled);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 14, 0xFFFFFFFF);

        int pages = Math.max(1, (ButtonConfig.get().buttons.size() + PER_PAGE - 1) / PER_PAGE);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Page " + (page + 1) + "/" + pages), cx, 66 + PER_PAGE * 22 + 28, 0xFFAAAAAA);
        if (InvButtonsMod.editMode) {
            ctx.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Edit ON: inventory kholke buttons drag karo"), cx, 24, 0xFFFFFF55);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
