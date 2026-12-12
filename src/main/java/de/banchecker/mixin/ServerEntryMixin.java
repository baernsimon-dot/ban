package de.banchecker.mixin;

import de.banchecker.BanStore;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerServerListWidget.ServerEntry.class)
public abstract class ServerEntryMixin {

    @Shadow
    public abstract ServerInfo getServer();

    @Inject(method = "render", at = @At("TAIL"))
    private void banchecker$renderBan(
            DrawContext context,
            int mouseX,
            int mouseY,
            boolean hovered,
            float deltaTicks,
            CallbackInfo ci
    ) {
        ServerInfo server = getServer();
        if (server == null) return;

        Long expiry = BanStore.get(server.address);
        if (expiry == null) return;

        EntryListWidget.Entry<?> entry =
                (EntryListWidget.Entry<?>) (Object) this;

        int x = entry.getX();
        int y = entry.getY();

        // Rote Markierung am linken Rand
        context.fill(x, y, x + 3, y + entry.getHeight(), 0xFFFF3333);

        String label;

        if (expiry == -1L) {
            label = "Gebannt - Permanent";
        } else {
            long seconds = Math.max(0, (expiry - System.currentTimeMillis()) / 1000);
            long days = seconds / 86400;
            long hours = (seconds % 86400) / 3600;
            long minutes = (seconds % 3600) / 60;

            label = "Gebannt - noch ";
            if (days > 0) label += days + "d ";
            if (hours > 0) label += hours + "h ";
            if (minutes > 0 || (days == 0 && hours == 0)) label += minutes + "min";
        }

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
