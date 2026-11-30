package dev.xardas.nekorointegrations.jade;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade tooltips for the pack's mods. Only loaded by Jade; each part is registered only when its mod is installed,
 * so the classes that use that mod are never loaded without it.
 */
@WailaPlugin
public final class NekoroJadePlugin implements IWailaPlugin {
    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("nekorointegrations", path);
    }

    private static boolean loaded(String mod) {
        return ModList.get().isLoaded(mod);
    }

    @Override
    public void register(IWailaCommonRegistration registration) {
        if (loaded("cobblemon")) CobblemonJade.register(registration);
        if (loaded("minecolonies")) ColonyJade.register(registration);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        if (loaded("cobblemon")) CobblemonJade.registerClient(registration);
        if (loaded("minecolonies")) ColonyJade.registerClient(registration);
        if (loaded("domum_ornamentum")) DomumJade.registerClient(registration);
    }
}
