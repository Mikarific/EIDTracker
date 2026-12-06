package com.mikarific.eidtracker.client.mixins;

import org.spongepowered.asm.mixin.Mixin;
//? if <=1.21.8 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mikarific.eidtracker.client.debug.DebugHelper;
import com.mikarific.eidtracker.client.utils.ClientCounterManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;

import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.stream.IntStream;

@Mixin(DebugScreenOverlay.class)
public class DebugScreenOverlayMixin {
    @Shadow @Final private Minecraft minecraft;

    @ModifyReturnValue(method = "getGameInformation", at = @At("RETURN"))
    private List<String> eidtracker$addEntityID(List<String> original) {
        int index = IntStream.range(0, original.size()).filter(i -> original.get(i).startsWith("P: ")).findFirst().orElse(-1);
        if (index != -1 && ClientCounterManager.currentEntityId != null) {
            original.add(index + 1, DebugHelper.getEntityIDLine(false));
        }
        return original;
    }

    @ModifyReturnValue(method = "getSystemInformation", at = @At("RETURN"))
    private List<String> eidtracker$addLookingAtEntityID(List<String> original) {
        Entity entity = this.minecraft.crosshairPickEntity;
        if (entity != null) {
            int index = IntStream.range(0, original.size()).filter(i -> original.get(i).contains("Targeted Entity")).findFirst().orElse(-1);
            if (index != -1) {
                original.add(index + 2, DebugHelper.getLookingAtEntityIDLine(entity));
            }
        }
        return original;
    }
}
//?} else {
/*import com.mikarific.eidtracker.utils.DummyClass;

@Mixin(DummyClass.class)
public class DebugScreenOverlayMixin {}
*///?}
