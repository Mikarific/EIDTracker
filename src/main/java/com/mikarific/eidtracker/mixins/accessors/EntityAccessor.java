package com.mikarific.eidtracker.mixins.accessors;

import org.spongepowered.asm.mixin.Mixin;
//? if <=26.1.2 {
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.atomic.AtomicInteger;

@Mixin(Entity.class)
public interface EntityAccessor {
    @Accessor("ENTITY_COUNTER")
    static AtomicInteger eidtracker$getEntityCounter() {
        throw new AssertionError();
    }
}
//?} else {
/*import com.mikarific.eidtracker.utils.DummyClass;

@Mixin(DummyClass.class)
public interface EntityAccessor {}
*///?}
