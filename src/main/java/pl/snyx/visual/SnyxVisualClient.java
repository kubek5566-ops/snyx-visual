package pl.snyx.visual;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SnyxVisualClient implements ClientModInitializer {
    public static final String MOD_ID = "snyxvisual";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Snyx Visual wystartował.");
    }
}