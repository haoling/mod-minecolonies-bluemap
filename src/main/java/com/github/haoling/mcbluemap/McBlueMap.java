package com.github.haoling.mcbluemap;

import de.bluecolored.bluemap.api.BlueMapAPI;
import net.minecraft.server.MinecraftServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** MineColonies の村を BlueMap に重ねる。サーバー専用。 */
@Mod(value = McBlueMap.MOD_ID, dist = Dist.DEDICATED_SERVER)
public class McBlueMap {
    public static final String MOD_ID = "mcbluemap";
    private static final Logger LOG = LoggerFactory.getLogger(MOD_ID);
    /** 続けて失敗できる回数。超えたら、サーバーを守るため、次の起動まで更新を止める。 */
    private static final int MAX_FAILURES = 3;

    private static volatile MinecraftServer server;
    private static volatile BlueMapAPI api;
    private static int ticks;
    private static int failures;
    private static boolean disabled;

    public McBlueMap(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        NeoForge.EVENT_BUS.register(McBlueMap.class);
        BlueMapAPI.onEnable(a -> {
            api = a;
            refresh();
        });
        BlueMapAPI.onDisable(a -> api = null);
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        server = event.getServer();
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        server = null;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (disabled) {
            return;
        }
        if (++ticks < Config.INTERVAL_SECONDS.get() * 20) {
            return;
        }
        ticks = 0;
        refresh();
    }

    private static void refresh() {
        BlueMapAPI a = api;
        MinecraftServer s = server;
        if (a == null || s == null || disabled) {
            return;
        }
        // MineColonies や BlueMap の版が違っても、サーバー全体が落ちないようにする。
        try {
            ColonyOverlay.update(a, s);
            failures = 0;
        } catch (Throwable t) {
            LOG.error("村の地図の更新に失敗しました", t);
            if (++failures >= MAX_FAILURES) {
                disabled = true;
                LOG.error("{} 回続けて失敗したので、次の起動まで更新を止めます", MAX_FAILURES);
            }
        }
    }
}
