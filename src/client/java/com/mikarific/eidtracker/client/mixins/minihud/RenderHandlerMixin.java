package com.mikarific.eidtracker.client.mixins.minihud;

import com.mikarific.eidtracker.client.debug.DebugHelper;
import fi.dy.masa.minihud.config.InfoToggle;
import fi.dy.masa.minihud.event.RenderHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderHandler.class, remap = false)
public abstract class RenderHandlerMixin {
    @Shadow public abstract void addLine(String text);

    @Shadow @Final private Minecraft mc;

    @SuppressWarnings("resource")
    @Inject(method = "addLine(Lfi/dy/masa/minihud/config/InfoToggle;)V", at = @At("TAIL"))
    private void eidtracker$renderEntityID(InfoToggle type, CallbackInfo ci) {
        Entity entity = this.mc.getCameraEntity();
        Level world = entity != null ? entity.level() : null;
        if (world != null && this.mc.level != null) {
            boolean isChunkLoaded = this.mc.level.hasChunkAt(BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()));
            if (isChunkLoaded) {
                if (type.name().equals("CURRENT_ENTITY_ID")) {
                    this.addLine(DebugHelper.getEntityIDLine(true));
                }
            }
        }
    }
}
