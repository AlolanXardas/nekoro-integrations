package dev.xardas.nekorointegrations.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Fabric entry point. Most of the mod is data (tags and recipes in the mod's resources). */
public final class NekoroIntegrationsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // fixes for other mods' broken data files (resourcepacks/fixes), always on, above the mods
        FabricLoader.getInstance().getModContainer("nekorointegrations").ifPresent(mod ->
                ResourceManagerHelper.registerBuiltinResourcePack(ResourceLocation.fromNamespaceAndPath("nekorointegrations", "fixes"),
                        mod, Component.literal("Nekoro Integrations fixes"), ResourcePackActivationType.ALWAYS_ENABLED));
    }
}
