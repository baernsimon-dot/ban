package de.banchecker.mixin;

import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;

@Mixin(MultiplayerServerListWidget.ServerEntry.class)
public abstract class ServerEntryMixin {
}
