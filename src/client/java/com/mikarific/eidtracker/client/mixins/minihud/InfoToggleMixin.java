package com.mikarific.eidtracker.client.mixins.minihud;

import fi.dy.masa.minihud.config.InfoToggle;
import fi.dy.masa.minihud.info.InfoLineType;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mixin(value = InfoToggle.class, remap = false)
public abstract class InfoToggleMixin {
    @Shadow @Final @Mutable private static InfoToggle[] $VALUES;

    @SuppressWarnings("SameParameterValue")
    @Invoker("<init>")
    static InfoToggle eidtracker$invokeInit(String enumName, int enumOrdinal, String name, InfoLineType<?> type, boolean defaultValue, String defaultHotkey) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At(value = "FIELD", target = "Lfi/dy/masa/minihud/config/InfoToggle;$VALUES:[Lfi/dy/masa/minihud/config/InfoToggle;", shift = At.Shift.AFTER, opcode = Opcodes.PUTSTATIC))
    private static void eidtracker$addEntityID(CallbackInfo ci) {
        List<InfoToggle> infoToggles = new ArrayList<>(Arrays.asList($VALUES));
        infoToggles.add(eidtracker$invokeInit(
                "CURRENT_ENTITY_ID",
                $VALUES.length,
                "infoCurrentEntityID",
                null,
                false,
                ""
        ));
        $VALUES = infoToggles.toArray(new InfoToggle[0]);
    }
}
