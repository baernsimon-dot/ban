package de.banchecker;

import net.fabricmc.api.ClientModInitializer;

public final class BanCheckerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BanStore.load();
    }
}
