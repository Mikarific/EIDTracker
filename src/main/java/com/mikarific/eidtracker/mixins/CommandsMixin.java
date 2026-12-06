package com.mikarific.eidtracker.mixins;

import com.mikarific.eidtracker.commands.EIDCommand;
import com.mikarific.eidtracker.mixins.accessors.CommandSelectionAccessor;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Shadow public abstract CommandDispatcher<CommandSourceStack> getDispatcher();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void eidtracker$registerCommand(Commands.CommandSelection selection, CommandBuildContext context, CallbackInfo ci) {
        EIDCommand.register(this.getDispatcher(), (CommandSelectionAccessor)(Object)selection);
    }
}
