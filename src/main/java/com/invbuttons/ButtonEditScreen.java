package com.invbuttons;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Ek button ko edit karo: naam, command, icon (saare items me se), style, size. */
public class ButtonEditScreen extends Screen {

    private final Screen parent;
    private final ButtonConfig.Entry e;

    private ButtonWidget styleBtn, sizeBtn;

    public ButtonEditScreen(Screen parent, ButtonConfig.Entry e) {
        super(Text.literal("Edit Button"));
        this.parent = parent;
        this.e = e;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int fx = cx - 100;

        TextFieldWidget nameField = new TextFieldWidget(this.textRenderer, fx, 38, 200, 20, Text.literal("Name"));
        nameField.setMaxLength(32);
        nameField.setText(e.name);
        nameField.setChangedListener(s -> e.name = s);
        addDrawableChild(nameField);

        TextFieldWidget cmdField = new TextFieldWidget(this.textRenderer, fx, 78, 200, 20, Text.literal("Command"));
        cmdField.setMaxLength(256);
        cmdField.setText(e.command);
        cmdField.setChangedListener(s -> e.command = s.startsWith("/") ? s.substring(1) : s);
        addDrawableChild(cmdField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Choose Icon (all items)"),
                b -> this.client.setScreen(new ItemPickerScreen(this, id -> e.item = id)))
                .dimensions(fx + 26, 108, 174, 20).build());

        styleBtn = ButtonWidget.builder(styleText(), b -> {
            e.style = Math.floorMod(e.style + 1, ButtonStyle.values().length);
            styleBtn.setMessage(styleText());
        }).dimensions(fx, 134, 200, 20).build();
        addDrawableChild(styleBtn);

        addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> setSize(e.size - 1))
                .dimensions(fx, 160, 20, 20).build());
        sizeBtn = ButtonWidget.builder(sizeText(), b -> { }).dimensions(fx + 22, 160, 156, 20).build();
        sizeBtn.active = false;
        addDrawableChild(sizeBtn);
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> setSize(e.size + 1))
                .dimensions(fx + 180, 160, 20, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), b -> {
            ButtonConfig.get().buttons.remove(e);
            ButtonConfig.save();
            this.client.setScreen(parent);
        }).dimensions(fx, 190, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(fx + 102, 190, 98, 20).build());
    }

    private Text styleText() {
        return Text.literal("Style: " + ButtonStyle.byId(e.style));
    }

    private Text sizeText() {
        return Text.literal("Size: " + e.size);
    }

    private void setSize(int px) {
        e.size = Math.max(10, Math.min(32, px));
        sizeBtn.setMessage(sizeText());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int fx = cx - 100;

        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 12, 0xFFFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Button name"), fx, 28, 0xFFAAAAAA);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Command (bina / ke)"), fx, 68, 0xFFAAAAAA);

        // current icon preview
        ctx.drawItem(new ItemStack(Registries.ITEM.get(Identifier.of(e.item))), fx + 4, 110);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(e.item), fx, 216, 0xFF777777);
    }

    @Override
    public void close() {
        ButtonConfig.save();
        this.client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
