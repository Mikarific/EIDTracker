package com.mikarific.eidtracker.mixins;

import com.mikarific.eidtracker.utils.TweakerooHelper;
import org.spongepowered.asm.mixin.Mixin;
//? if <=26.1.2 {
import com.mikarific.eidtracker.commands.EIDCommand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.atomic.AtomicInteger;

@Mixin(Entity.class)
public class EntityMixin {
    @Unique private static final AtomicInteger CLIENT_ENTITY_COUNTER = new AtomicInteger();

    @Redirect(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/atomic/AtomicInteger;incrementAndGet()I"))
    private int eidtracker$singleplayerEntityIdFix(AtomicInteger SERVER_ENTITY_COUNTER, EntityType<?> entityType, Level level) {
        if (level.isClientSide() && (EIDCommand.singleplayerEntityIdFix || TweakerooHelper.getTweak("TWEAK_SINGLEPLAYER_ENTITY_ID_FIX"))) {
            return CLIENT_ENTITY_COUNTER.incrementAndGet();
        } else {
            return SERVER_ENTITY_COUNTER.incrementAndGet();
        }
    }
}
//?} else {
/*import com.mikarific.eidtracker.utils.DummyClass;

@Mixin(DummyClass.class)
public class EntityMixin {}
*///?}
