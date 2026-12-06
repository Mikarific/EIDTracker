package com.mikarific.eidtracker.client.debug;

//? if >1.21.8 {
/*import com.mikarific.eidtracker.client.utils.ClientCounterManager;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.NonNull;

public class DebugEntryEID implements DebugScreenEntry {
    public void display(@NonNull DebugScreenDisplayer displayer, Level level, LevelChunk clientChunk, LevelChunk serverChunk) {
        if (ClientCounterManager.currentEntityId != null) {
            displayer.addLine(DebugHelper.getEntityIDLine(false));
        }
    }
}
*///?} else {
public class DebugEntryEID {}
//?}
