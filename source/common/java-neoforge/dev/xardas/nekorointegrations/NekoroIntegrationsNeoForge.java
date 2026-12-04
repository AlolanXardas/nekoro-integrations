package dev.xardas.nekorointegrations;

import com.mojang.serialization.MapCodec;

import dev.xardas.nekorointegrations.burner.BurnerPokemonLoot;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** NeoForge entry point. Most of the mod is data (tags and recipes in the mod's resources). */
@Mod("nekorointegrations")
public final class NekoroIntegrationsNeoForge {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "nekorointegrations");

    static {
        LOOT_MODIFIERS.register("burner_pokemon", () -> BurnerPokemonLoot.CODEC);
    }

    public NekoroIntegrationsNeoForge(IEventBus modBus) {
        LOOT_MODIFIERS.register(modBus);
        // fixes for other mods' broken data files, as a data pack above the mods so it replaces their files
        modBus.addListener((AddPackFindersEvent event) -> event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath("nekorointegrations", "resourcepacks/fixes"), PackType.SERVER_DATA,
                Component.literal("Nekoro Integrations fixes"), PackSource.BUILT_IN, true, Pack.Position.TOP));
        ModList mods = ModList.get();
        if (mods.isLoaded("create") && mods.isLoaded("cobblemon")) {
            // CobblemonBurner uses Cobblemon classes, so it is only touched when both mods are present
            NeoForge.EVENT_BUS.register(dev.xardas.nekorointegrations.burner.CobblemonBurner.class);
        }
        if (mods.isLoaded("cobblemon")) cobblemon(modBus);
    }

    /** Cobblemon food: feeding Pokemon without the party screen popping up (cobblemon\PokemonFood). */
    private static void cobblemon(IEventBus modBus) {
        NeoForge.EVENT_BUS.register(dev.xardas.nekorointegrations.cobblemon.PokemonFood.class);
        // optional: a client without the mod can still join
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1").optional()
                .playToServer(dev.xardas.nekorointegrations.cobblemon.FeedPartyPayload.TYPE,
                        dev.xardas.nekorointegrations.cobblemon.FeedPartyPayload.STREAM_CODEC,
                        dev.xardas.nekorointegrations.cobblemon.PokemonFood::onFeedKey));
        if (FMLEnvironment.dist.isClient()) dev.xardas.nekorointegrations.cobblemon.PokemonFoodClient.init(modBus);
    }
}
