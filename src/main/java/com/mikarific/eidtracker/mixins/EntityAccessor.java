package com.mikarific.eidtracker.mixins;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityAccessor {
    @Accessor("CURRENT_ID")
    static int getCurrentId() {
        throw new AssertionError();
    }

    @Accessor("CURRENT_ID")
    static void setCurrentId(int value) {
        throw new AssertionError();
    }
}