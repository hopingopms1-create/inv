package com.invbuttons;

import net.minecraft.client.gui.DrawContext;

/** Textures ki jagah code se draw hote hain, isliye resource pack ki zarurat nahi. */
public enum ButtonStyle {
    VANILLA, DARK, TRANSPARENT, OUTLINE, ACCENT;

    public static ButtonStyle byId(int id) {
        ButtonStyle[] v = values();
        return v[Math.floorMod(id, v.length)];
    }

    public void draw(DrawContext c, int x, int y, int s, boolean hovered) {
        int x2 = x + s, y2 = y + s;
        switch (this) {
            case VANILLA -> {
                c.fill(x, y, x2, y2, 0xFF000000);
                c.fill(x + 1, y + 1, x2 - 1, y2 - 1, 0xFFFFFFFF);
                c.fill(x + 2, y + 2, x2 - 1, y2 - 1, 0xFF555555);
                c.fill(x + 2, y + 2, x2 - 2, y2 - 2, hovered ? 0xFFDCDCFF : 0xFFC6C6C6);
            }
            case DARK -> {
                c.fill(x, y, x2, y2, 0xFF0B0B0F);
                c.fill(x + 1, y + 1, x2 - 1, y2 - 1, hovered ? 0xFF3A3A46 : 0xFF23232B);
            }
            case TRANSPARENT -> c.fill(x, y, x2, y2, hovered ? 0x80FFFFFF : 0x50000000);
            case OUTLINE -> {
                int col = hovered ? 0xFFFFFFFF : 0xFFAAAAAA;
                c.fill(x, y, x2, y + 1, col);
                c.fill(x, y2 - 1, x2, y2, col);
                c.fill(x, y, x + 1, y2, col);
                c.fill(x2 - 1, y, x2, y2, col);
                if (hovered) c.fill(x + 1, y + 1, x2 - 1, y2 - 1, 0x30FFFFFF);
            }
            case ACCENT -> {
                c.fill(x, y, x2, y2, hovered ? 0xFFFFD54F : 0xFFFF9800);
                c.fill(x + 1, y + 1, x2 - 1, y2 - 1, hovered ? 0xFF5A3B00 : 0xFF3A2600);
            }
        }
    }
}
