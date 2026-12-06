package com.mikarific.eidtracker.mixins.accessors;

import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Commands.CommandSelection.class)
public interface CommandSelectionAccessor {
    @Accessor("includeIntegrated")
    boolean eidtracker$getIncludeIntegrated();

    @Accessor("includeDedicated")
    boolean eidtracker$getIncludeDedicated();
}
