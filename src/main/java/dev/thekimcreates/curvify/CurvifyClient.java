package dev.thekimcreates.curvify;

import dev.thekimcreates.curvify.client.CurvifyClientNetworking;
import dev.thekimcreates.curvify.client.CurvedPsdModel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CurvifyClient implements ClientModInitializer {
    
    public static final Logger LOGGER = LoggerFactory.getLogger("Curvify");

    @Override
    public void onInitializeClient() {
        CurvifyClientNetworking.registerReceivers();
        CurvedPsdModel.register();

        if (FabricLoader.getInstance().isModLoaded("sodium")
                && !FabricLoader.getInstance().isModLoaded("indium")) {
            LOGGER.warn(
                    "[Curvify] Sodium detected without Indium. " +
                            "Install Indium for curved PSD rendering support " +
                            "when using Sodium 0.5.x.");
        }
    }
}
