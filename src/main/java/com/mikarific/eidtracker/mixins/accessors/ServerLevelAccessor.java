package com.mikarific.eidtracker.mixins.accessors;

import org.spongepowered.asm.mixin.Mixin;
//? if >26.1.2 {
/*import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.atomic.AtomicInteger;

@Mixin(ServerLevel.class)
public interface ServerLevelAccessor {
    @Accessor("ENTITY_COUNTER")
    static AtomicInteger eidtracker$getEntityCounter() {
        throw new AssertionError();
    }
}
*///?} else {
import com.mikarific.eidtracker.utils.DummyClass;

@Mixin(DummyClass.class)
public interface ServerLevelAccessor {}
//?}