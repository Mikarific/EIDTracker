package com.mikarific.eidtracker.client.mixins;

import com.mikarific.eidtracker.client.utils.ClientCounterManager;
//? if <=26.1.2
import com.mikarific.eidtracker.commands.EIDCommand;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Inject(method = "handleLogin", at = @At("RETURN"))
    private void eidtracker$estimateCounterFromLogin(ClientboundLoginPacket packet, CallbackInfo ci) {
        ClientCounterManager.source = ClientCounterManager.CounterSource.ESTIMATE;
        ClientCounterManager.currentEntityId = packet.playerId();
        ClientCounterManager.entityIdLoggerExists = false;
        //? if <=26.1.2
        EIDCommand.singleplayerEntityIdFix = false;
    }

    @Inject(method = "handleAddEntity", at = @At("RETURN"))
    private void eidtracker$estimateCounterFromAddEntity(ClientboundAddEntityPacket packet, CallbackInfo ci) {
        if (ClientCounterManager.source != ClientCounterManager.CounterSource.ESTIMATE && ClientCounterManager.source != ClientCounterManager.CounterSource.CARPETTIS) return;
        if (ClientCounterManager.currentEntityId == null) return;

        int current = ClientCounterManager.currentEntityId;
        int next = packet.getId();

        if (Integer.compareUnsigned(next, current) > 0 || (current < 0 && current >= -1000000 && next >= 0)) ClientCounterManager.currentEntityId = next;
    }

    @Inject(method = "handleCommandSuggestions", at = @At("RETURN"))
    private void eidtracker$doesEntityIdLoggerExist(ClientboundCommandSuggestionsPacket packet, CallbackInfo ci) {
        if (packet.id() != Integer.MIN_VALUE) return;
        if (packet.suggestions().stream().noneMatch(suggestion -> suggestion.text().equals("entityIdCounter"))) return;
        ClientCounterManager.entityIdLoggerExists = true;
    }

    @Inject(method = "handleTabListCustomisation", at = @At("RETURN"))
    private void eidtracker$getCounterFromCarpetTIS(ClientboundTabListPacket packet, CallbackInfo ci) {
        if (ClientCounterManager.source == ClientCounterManager.CounterSource.EIDTRACKER) return;
        if (!ClientCounterManager.entityIdLoggerExists) return;
        boolean currentlyLogging = false;
        if (!packet.footer().getString().isEmpty()) {
            String text = ChatFormatting.stripFormatting(packet.footer().getString());
            String[] lines = text.split("\n");
            for (String line : lines) {
                Matcher matcher = Pattern.compile("^EID (?<eid>-?[0-9]+) [0-9]+[.,][0-9]{2}%").matcher(line);
                if (matcher.find()) {
                    currentlyLogging = true;
                    if (ClientCounterManager.source != ClientCounterManager.CounterSource.CARPETTIS) ClientCounterManager.source = ClientCounterManager.CounterSource.CARPETTIS;
                    ClientCounterManager.currentEntityId = Integer.parseInt(matcher.group("eid"));
                }
            }
        }
        if (!currentlyLogging && ClientCounterManager.source == ClientCounterManager.CounterSource.CARPETTIS) {
            ClientCounterManager.source = ClientCounterManager.CounterSource.ESTIMATE;
        }
    }
}
