package de.banchecker.mixin;

import de.banchecker.BanStore;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerServerListWidget.ServerEntry.class)
public abstract class ServerEntryMixin {
    @Shadow @Final private ServerInfo server;
    @Shadow public abstract int getX();
    @Shadow public abstract int getY();
    @Shadow public abstract int getWidth();
    @Shadow public abstract int getHeight();

    @Inject(method = "render", at = @At("TAIL"))
    private void banchecker$drawBan(DrawContext context, int mouseX, int mouseY,
                                    boolean hovered, float deltaTicks, CallbackInfo ci) {
        Long expiry = BanStore.get(server.address);
        if (expiry == null) return;

        int x = getX();
        int y = getY();
        // Light red row tint without hiding the vanilla server information.
        context.fill(x, y, x + getWidth(), y + getHeight(), 0x30FF2020);

        String label = expiry == -1L ? "PERMANENT GEBANNT" : "Gebannt: " + remaining(expiry);
        context.drawText(MinecraftClient.getInstance().textRenderer,
                Text.literal(label), x + 36, y + 22, 0xFFFF5555, true);
    }

    @Unique
    private static String remaining(long expiry) {
        long seconds = Math.max(0, (expiry - System.currentTimeMillis()) / 1000L);
        long days = seconds / 86400; seconds %= 86400;
        long hours = seconds / 3600; seconds %= 3600;
        long minutes = seconds / 60; seconds %= 60;
        if (days > 0) return days + "T " + hours + "Std";
        if (hours > 0) return hours + "Std " + minutes + "Min";
        if (minutes > 0) return minutes + "Min " + seconds + "Sek";
        return seconds + "Sek";
    }
}
