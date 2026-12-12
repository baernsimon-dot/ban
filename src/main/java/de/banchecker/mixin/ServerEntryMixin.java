package de.banchecker.mixin;

import de.banchecker.BanStore;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerServerListWidget.ServerEntry.class)
public abstract class ServerEntryMixin {

    @Shadow
    public abstract ServerInfo getServer();

    @Inject(
        method = "draw(Lnet/minecraft/client/gui/DrawContext;IILnet/minecraft/util/Identifier;)V",
        at = @At("TAIL")
    )
    private void banchecker$renderBan(
        DrawContext context,
        int x,
        int y,
        Identifier textureId,
        CallbackInfo ci
    ) {
        ServerInfo server = getServer();
        if (server == null) return;

        Long expiry = BanStore.get(server.address);
        if (expiry == null) return;

        context.fill(x, y, x + 4, y + 32, 0xFFFF3333);

        String label = expiry == -1L
            ? "Gebannt - Permanent"
            : "Gebannt";

        context.drawText(
            MinecraftClient.getInstance().textRenderer,
            Text.literal(label),
            x + 36,
            y + 22,
            0xFFFF5555,
            false
        );
    }
}
