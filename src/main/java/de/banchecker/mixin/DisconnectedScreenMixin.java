package de.banchecker.mixin;

import de.banchecker.BanCheckerState;
import de.banchecker.BanParser;
import de.banchecker.BanStore;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class DisconnectedScreenMixin {
    @Inject(method = "<init>(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/text/Text;Lnet/minecraft/network/DisconnectionInfo;)V", at = @At("RETURN"))
    private void banchecker$checkBan(Screen parent, Text title, DisconnectionInfo info, CallbackInfo ci) {
        if (BanCheckerState.lastAddress == null || info == null) return;
        String reason = info.reason().getString();
        Long expiry = BanParser.parse(reason);
        if (expiry != null) {
            BanStore.put(BanCheckerState.lastAddress, expiry);
            System.out.println("[BanChecker] Ban erkannt für " + BanCheckerState.lastAddress);
        }
    }
}
