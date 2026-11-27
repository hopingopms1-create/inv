package com.invbuttons;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Minecraft ke SAARE items ki list. Search karo, page badlo, item par click = icon select. */
public class ItemPickerScreen extends Screen {

    private static final int COLS = 9, ROWS = 5, PER = COLS * ROWS, CELL = 20;

    private final Screen parent;
    private final Consumer<String> onPick;
    private final List<Item> all = new ArrayList<>();
    private List<Item> filtered;
    private final ButtonWidget[] cells = new ButtonWidget[PER];

    private TextFieldWidget search;
    private ButtonWidget prev, next;
    private String query = "";
    private int page = 0;

    public ItemPickerScreen(Screen parent, Consumer<String> onPick) {
        super(Text.literal("Choose Icon"));
        this.parent = parent;
        this.onPick = onPick;
        for (Item it : Registries.ITEM) {
            if (it != Items.AIR) all.add(it);
        }
        this.filtered = new ArrayList<>(all);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int left = cx - (COLS * CELL) / 2;
        int top = 50;

        search = new TextFieldWidget(this.textRenderer, cx - 100, 24, 200, 18, Text.literal("Search"));
        search.setMaxLength(64);
        search.setPlaceholder(Text.literal("Search item (diamond, bed, ...)"));
        search.setText(query);
        search.setChangedListener(s -> {
            query = s;
            applyFilter();
            refresh();
        });
        addDrawableChild(search);
        setInitialFocus(search);

        for (int i = 0; i < PER; i++) {
            final int idx = i;
            int col = i % COLS, row = i / COLS;
            ButtonWidget b = ButtonWidget.builder(Text.literal(""), btn -> pick(idx))
                    .dimensions(left + col * CELL, top + row * CELL, CELL, CELL).build();
            cells[i] = b;
            addDrawableChild(b);
        }

        int by = top + ROWS * CELL + 6;
        prev = ButtonWidget.builder(Text.literal("<"), b -> {
            if (page > 0) page--;
            refresh();
        }).dimensions(left, by, 30, 20).build();
        addDrawableChild(prev);

        next = ButtonWidget.builder(Text.literal(">"), b -> {
            if ((page + 1) * PER < filtered.size()) page++;
            refresh();
        }).dimensions(left + COLS * CELL - 30, by, 30, 20).build();
        addDrawableChild(next);

        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), b -> close())
                .dimensions(cx - 40, by, 80, 20).build());

        applyFilter();
        refresh();
    }

    private void applyFilter() {
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Item> out = new ArrayList<>();
        for (Item it : all) {
            if (q.isEmpty()) {
                out.add(it);
                continue;
            }
            String id = Registries.ITEM.getId(it).getPath();
            String name = it.getName().getString().toLowerCase(Locale.ROOT);
            if (id.contains(q.replace(' ', '_')) || name.contains(q)) out.add(it);
        }
        filtered = out;
        page = 0;
    }

    private void refresh() {
        if (cells[0] == null) return;
        int maxPage = Math.max(0, (filtered.size() - 1) / PER);
        if (page > maxPage) page = maxPage;
        for (int i = 0; i < PER; i++) {
            int n = page * PER + i;
            boolean has = n < filtered.size();
            cells[i].visible = has;
            cells[i].active = has;
            if (has) cells[i].setTooltip(Tooltip.of(filtered.get(n).getName()));
        }
        prev.active = page > 0;
        next.active = (page + 1) * PER < filtered.size();
    }

    private void pick(int idx) {
        int n = page * PER + idx;
        if (n < 0 || n >= filtered.size()) return;
        onPick.accept(Registries.ITEM.getId(filtered.get(n)).toString());
        this.client.setScreen(parent);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 10, 0xFFFFFFFF);

        for (int i = 0; i < PER; i++) {
            ButtonWidget c = cells[i];
            if (c == null || !c.visible) continue;
            int n = page * PER + i;
            if (n >= filtered.size()) continue;
            ctx.drawItem(new ItemStack(filtered.get(n)), c.getX() + 2, c.getY() + 2);
        }

        int pages = Math.max(1, (filtered.size() + PER - 1) / PER);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Page " + (page + 1) + "/" + pages + "  (" + filtered.size() + " items)"),
                cx, 50 + ROWS * CELL + 32, 0xFFAAAAAA);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
