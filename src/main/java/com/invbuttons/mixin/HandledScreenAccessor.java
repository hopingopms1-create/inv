package com.invbuttons.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Inventory panel ki position/size padhne ke liye (recipe book khulne pe panel shift hota hai). */
@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {
    @Accessor("x") int invbuttons$getX();
    @Accessor("y") int invbuttons$getY();
    @Accessor("backgroundWidth") int invbuttons$getBackgroundWidth();
    @Accessor("backgroundHeight") int invbuttons$getBackgroundHeight();
}
