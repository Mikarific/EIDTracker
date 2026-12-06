package com.mikarific.eidtracker.client.mixins.tweakeroo;

import org.spongepowered.asm.mixin.Mixin;
//? if <=26.1.2 {
import fi.dy.masa.tweakeroo.config.FeatureToggle;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


@Mixin(value = FeatureToggle.class, remap = false)
public class FeatureToggleMixin {
    @Shadow @Final @Mutable private static FeatureToggle[] $VALUES;

    @SuppressWarnings("SameParameterValue")
    @Invoker("<init>")
    //? if >1.21.10 {
    /*static FeatureToggle eidtracker$invokeInit(String enumName, int enumOrdinal, String name, boolean defaultValue, boolean singlePlayer, boolean withServux, String defaultHotkey) {
        throw new AssertionError();
    }
    *///?} else {
    static FeatureToggle eidtracker$invokeInit(String enumName, int enumOrdinal, String name, boolean defaultValue, boolean singlePlayer, String defaultHotkey) {
        throw new AssertionError();
    }
    //?}

    @Inject(method = "<clinit>", at = @At(value = "FIELD", target = "Lfi/dy/masa/tweakeroo/config/FeatureToggle;$VALUES:[Lfi/dy/masa/tweakeroo/config/FeatureToggle;", shift = At.Shift.AFTER, opcode = Opcodes.PUTSTATIC))
    private static void eidtracker$addSingleplayerEntityIdFix(CallbackInfo ci) {
        List<FeatureToggle> featureToggles = new ArrayList<>(Arrays.asList($VALUES));
        featureToggles.add(eidtracker$invokeInit(
                "TWEAK_SINGLEPLAYER_ENTITY_ID_FIX",
                $VALUES.length,
                "tweakSingleplayerEntityIdFix",
                false,
                true,
                //? if >1.21.10
                //false,
                ""
        ));
        $VALUES = featureToggles.toArray(new FeatureToggle[0]);
    }
}
//?} else {
/*import com.mikarific.eidtracker.utils.DummyClass;

@Mixin(DummyClass.class)
public class FeatureToggleMixin {}
*///?}
