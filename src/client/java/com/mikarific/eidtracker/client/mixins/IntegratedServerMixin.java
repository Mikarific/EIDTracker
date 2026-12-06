package com.mikarific.eidtracker.client.mixins;

import com.mikarific.eidtracker.client.utils.ClientCounterManager;
import com.mikarific.eidtracker.mixins.accessors.EntityAccessor;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IntegratedServer.class)
public class IntegratedServerMixin {
    @Inject(at = @At("RETURN"), method = "tickServer")
    private void eidtracker$onEndTick(CallbackInfo ci) {
        ClientCounterManager.source = ClientCounterManager.CounterSource.EIDTRACKER;
        ClientCounterManager.currentEntityId = EntityAccessor.eidtracker$getEntityCounter().get();
    }
}
