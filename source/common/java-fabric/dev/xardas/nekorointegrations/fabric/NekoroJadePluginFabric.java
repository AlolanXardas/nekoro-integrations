package dev.xardas.nekorointegrations.fabric;

import dev.xardas.nekorointegrations.jade.CobblemonJade;
import net.fabricmc.loader.api.FabricLoader;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;

/**
 * Jade tooltips on Fabric (the "jade" entrypoint): only the Cobblemon catch chance, MineColonies and Domum
 * Ornamentum exist only on NeoForge. Only loaded by Jade; the Cobblemon part only when Cobblemon is installed.
 */
public final class NekoroJadePluginFabric implements IWailaPlugin {
    private static boolean cobblemon() {
        return FabricLoader.getInstance().isModLoaded("cobblemon");
    }

    @Override
    public void register(IWailaCommonRegistration registration) {
        if (cobblemon()) CobblemonJade.register(registration);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        if (cobblemon()) CobblemonJade.registerClient(registration);
    }
}
