package com.mikarific.eidtracker.mixins;

import com.mikarific.eidtracker.commands.EIDCommand;
import com.mikarific.eidtracker.mixins.accessors.EntityAccessor;
import com.mikarific.eidtracker.networking.packets.CounterPayload;
import com.mikarific.eidtracker.utils.TrackerManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Shadow public abstract boolean isDedicatedServer();
    @Shadow private PlayerList playerList;
    @Shadow private int tickCount;

    @Unique private int currentEntityID = 0;

    @Inject(at = @At("RETURN"), method = "tickServer")
    private void eidtracker$onEndTick(CallbackInfo ci) {
        if (this.isDedicatedServer()) {
            for (UUID uuid : EIDCommand.subscribers) {
                ServerPlayer player = this.playerList.getPlayer(uuid);
                if (player != null) {
                    int newCurrentEntityID = EntityAccessor.eidtracker$getEntityCounter().get();
                    if (currentEntityID != newCurrentEntityID) {
                        currentEntityID = newCurrentEntityID;
                        ServerPlayNetworking.send(player, new CounterPayload(newCurrentEntityID));
                    }
                }
            }
        }
        TrackerManager.updateTracker(this.tickCount);
    }
}
