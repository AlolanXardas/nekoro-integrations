package dev.xardas.nekorointegrations.cobblemon;

import com.cobblemon.mod.common.advancement.CobblemonCriteria;
import com.cobblemon.mod.common.advancement.criterion.PokemonInteractContext;
import com.cobblemon.mod.common.api.item.PokemonSelectingItem;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.item.AprijuiceItem;
import com.cobblemon.mod.common.item.PokePuffItem;
import com.cobblemon.mod.common.item.RegionalFoodItem;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Cobblemon food (regional food, Poke Puffs, Aprijuice) without the party screen popping up. Cobblemon lets the player
 * eat it when hungry, and otherwise (full, or sneaking) gives it to the Pokemon the player looks at or opens the party
 * to pick one. Here: using it on an own Pokemon always feeds that Pokemon, using it in the air never opens the party
 * (PokemonFoodMixin), and the party opens only with the "Feed a Pokemon" key. Registered only with Cobblemon.
 */
public final class PokemonFood {
    /** Set while the key opens the party, so the mixin lets it through. Server thread only. */
    private static boolean partyAllowed;

    private PokemonFood() {
    }

    public static boolean isFood(Item item) {
        return item instanceof RegionalFoodItem || item instanceof PokePuffItem || item instanceof AprijuiceItem;
    }

    public static boolean partyAllowed() {
        return partyAllowed;
    }

    /** Cobblemon food on an own Pokemon: that Pokemon gets it, even when the player is hungry. */
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!isFood(stack.getItem()) || !(event.getTarget() instanceof PokemonEntity entity)) return;
        if (!player.getUUID().equals(entity.getOwnerUUID())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        PokemonSelectingItem item = (PokemonSelectingItem) stack.getItem();
        if (PlayerExtensionsKt.isInBattle(serverPlayer)) {
            // Cobblemon's own way, which handles battles
            item.use(serverPlayer, stack, true);
            return;
        }
        Pokemon pokemon = entity.getPokemon();
        InteractionResultHolder<ItemStack> result = item.applyToPokemon(serverPlayer, stack, pokemon);
        if (result != null) {
            // what Cobblemon does after feeding a looked-at Pokemon (advancements)
            CobblemonCriteria.POKEMON_INTERACT.trigger(serverPlayer, new PokemonInteractContext(
                    pokemon.getSpecies().getResourceIdentifier(), BuiltInRegistries.ITEM.getKey(stack.getItem())));
        }
    }

    /** The "Feed a Pokemon" key: the party screen (or the battle menu) for the food in that hand. */
    public static void onFeedKey(FeedPartyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            InteractionHand hand = payload.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            ItemStack stack = player.getItemInHand(hand);
            if (!isFood(stack.getItem())) return;
            PokemonSelectingItem item = (PokemonSelectingItem) stack.getItem();
            partyAllowed = true;
            try {
                if (PlayerExtensionsKt.isInBattle(player)) {
                    item.use(player, stack, true);
                } else {
                    item.interactGeneral(player, stack);
                }
            } finally {
                partyAllowed = false;
            }
        });
    }
}
