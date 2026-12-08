package dev.xardas.nekorocobblemonminecolonies;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

/** MineColonies herders that keep, breed and butcher Pokemon (config/Nekoro/CobblemonMineColonies/herders.json). */
@Mod(NekoroCobblemonMineColonies.MOD_ID)
public final class NekoroCobblemonMineColonies {
    public static final String MOD_ID = "nekorocobblemonminecolonies";
    public static final Logger LOGGER = LogUtils.getLogger();

    public NekoroCobblemonMineColonies(IEventBus modBus) {
        CmcConfig.load();
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> CmcConfig.load());
    }
}
