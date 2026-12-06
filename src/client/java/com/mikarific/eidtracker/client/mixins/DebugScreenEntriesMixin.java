package com.mikarific.eidtracker.client.mixins;

//? if >1.21.8 {
/*import com.mikarific.eidtracker.EIDTracker;
import com.mikarific.eidtracker.client.debug.DebugEntryEID;
import net.minecraft.client.gui.components.debug.*;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(DebugScreenEntries.class)
public class DebugScreenEntriesMixin {
    @Mutable @Shadow @Final public static Map<DebugScreenProfile, Map<ResourceLocation, DebugScreenEntryStatus>> PROFILES;

    @Shadow private static ResourceLocation register(ResourceLocation resourceLocation, DebugScreenEntry debugScreenEntry) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Unique private static final ResourceLocation CURRENT_ENTITY_ID = register(ResourceLocation.fromNamespaceAndPath(EIDTracker.MOD_ID, "current_entity_id"), new DebugEntryEID());

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void eidtracker$addDebugEntry(CallbackInfo ci) {
        Map<DebugScreenProfile, Map<ResourceLocation, DebugScreenEntryStatus>> profiles = new HashMap<>(PROFILES);
        Map<ResourceLocation, DebugScreenEntryStatus> defaultProfile = new HashMap<>(profiles.get(DebugScreenProfile.DEFAULT));

        //? if <=1.21.10
        defaultProfile.put(CURRENT_ENTITY_ID, DebugScreenEntryStatus.IN_F3);
        //? else
        //defaultProfile.put(CURRENT_ENTITY_ID, DebugScreenEntryStatus.IN_OVERLAY);
        profiles.put(DebugScreenProfile.DEFAULT, Map.copyOf(defaultProfile));
        PROFILES = Map.copyOf(profiles);
    }
}
*///?} else {
import org.spongepowered.asm.mixin.Mixin;
import com.mikarific.eidtracker.utils.DummyClass;

@Mixin(DummyClass.class)
public class DebugScreenEntriesMixin {}
//?}
