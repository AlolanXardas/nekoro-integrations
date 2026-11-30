package dev.xardas.nekorointegrations.cobblemon;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client side of PokemonFood: the "Feed a Pokemon" key (no default key). */
public final class PokemonFoodClient {
    public static final KeyMapping FEED_KEY = new KeyMapping("key.nekorointegrations.feed_pokemon",
            InputConstants.UNKNOWN.getValue(), "key.categories.nekorointegrations");

    private PokemonFoodClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(FEED_KEY));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> tick());
    }

    private static void tick() {
        while (FEED_KEY.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player == null || minecraft.screen != null) continue;
            if (PokemonFood.isFood(player.getMainHandItem().getItem())) {
                PacketDistributor.sendToServer(new FeedPartyPayload(false));
            } else if (PokemonFood.isFood(player.getOffhandItem().getItem())) {
                PacketDistributor.sendToServer(new FeedPartyPayload(true));
            }
        }
    }
}
