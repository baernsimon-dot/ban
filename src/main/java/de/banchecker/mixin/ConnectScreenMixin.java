package de.banchecker.mixin;

import de.banchecker.BanCheckerState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin {
    @Inject(method = "connect", at = @At("HEAD"))
    private static void banchecker$captureServer(Screen screen, MinecraftClient client,
            ServerAddress address, ServerInfo info, boolean quickPlay,
            net.minecraft.client.network.CookieStorage cookieStorage, CallbackInfo ci) {
        if (info != null) BanCheckerState.lastAddress = ((ServerInfoAccessor) info).banchecker$getAddress();
    }
}
