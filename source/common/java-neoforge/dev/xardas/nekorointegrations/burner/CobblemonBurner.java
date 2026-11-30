package dev.xardas.nekorointegrations.burner;

import java.util.List;
import java.util.Set;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.api.storage.pc.PCStore;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Blaze Burners without blazes. An Empty Blaze Burner used on an own Slugma or Magcargo puts that Pokemon into the
 * burner, which then works like one with a blaze. The Pokemon's save data travels with the burner item and the placed
 * block; sneaking with an empty hand on the placed burner, or sneaking and using the item in the air, gives the
 * Pokemon back. Registered only when Create and Cobblemon are loaded.
 */
public final class CobblemonBurner {
    private static final Set<String> SPECIES = Set.of("cobblemon:slugma", "cobblemon:magcargo");

    private CobblemonBurner() {
    }

    /** Empty Blaze Burner on an own fire Pokemon: the Pokemon goes into the burner. */
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (!BurnerPokemon.isEmptyBurner(held) || !(event.getTarget() instanceof PokemonEntity entity)) return;
        Pokemon pokemon = entity.getPokemon();
        if (!SPECIES.contains(pokemon.getSpecies().getResourceIdentifier().toString())) return;
        if (!player.getUUID().equals(entity.getOwnerUUID())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!(player instanceof ServerPlayer serverPlayer) || entity.isBattling() || entity.isBusy()) return;

        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(serverPlayer);
        if (!inParty(party, pokemon)) return;
        RegistryAccess registries = serverPlayer.registryAccess();
        CompoundTag data = pokemon.saveToNBT(registries, new CompoundTag());
        Component lore = Component.translatable("nekorointegrations.burner.pokemon", pokemon.getDisplayName(false),
                pokemon.getLevel()).withStyle(style -> style.withItalic(false).withColor(ChatFormatting.GOLD));
        pokemon.recall();
        if (!party.remove(pokemon)) return;

        ItemStack burner = BurnerPokemon.burnerItem();
        CustomData.update(DataComponents.CUSTOM_DATA, burner, tag -> tag.put(BurnerPokemon.KEY, data));
        burner.set(DataComponents.LORE, new ItemLore(List.of(lore)));
        if (!player.isCreative()) held.shrink(1);
        if (held.isEmpty()) player.setItemInHand(event.getHand(), burner);
        else player.getInventory().placeItemBackInInventory(burner);
        effects(serverPlayer.serverLevel(), entity.blockPosition());
    }

    /** Sneaking with an empty hand on a placed burner that holds a Pokemon: the Pokemon comes back. */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || !event.getItemStack().isEmpty()) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!BurnerPokemon.isBurner(state) || !(player instanceof ServerPlayer serverPlayer)) return;
        BlockEntity be = level.getBlockEntity(pos);
        CompoundTag data = be == null ? null : pokemonData(be.components().get(DataComponents.CUSTOM_DATA));
        if (data == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!giveBack(serverPlayer, data)) return;
        level.setBlockAndUpdate(pos, BurnerPokemon.emptied(state));
        effects(serverPlayer.serverLevel(), pos);
    }

    /** Sneaking and using a burner item that holds a Pokemon in the air: the Pokemon comes back. */
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (!player.isShiftKeyDown() || !BurnerPokemon.isBurner(held)) return;
        CompoundTag data = pokemonData(held.get(DataComponents.CUSTOM_DATA));
        if (data == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!(player instanceof ServerPlayer serverPlayer) || !giveBack(serverPlayer, data)) return;
        ItemStack empty = BurnerPokemon.emptyBurnerItem();
        held.shrink(1);
        if (held.isEmpty()) player.setItemInHand(event.getHand(), empty);
        else player.getInventory().placeItemBackInInventory(empty);
        effects(serverPlayer.serverLevel(), player.blockPosition());
    }

    private static CompoundTag pokemonData(CustomData custom) {
        if (custom == null || !custom.contains(BurnerPokemon.KEY)) return null;
        return custom.copyTag().getCompound(BurnerPokemon.KEY);
    }

    private static boolean inParty(PlayerPartyStore party, Pokemon pokemon) {
        for (Pokemon member : party) {
            if (member != null && member.getUuid().equals(pokemon.getUuid())) return true;
        }
        return false;
    }

    /** Puts the saved Pokemon in the player's party, or the PC when the party is full. */
    private static boolean giveBack(ServerPlayer player, CompoundTag data) {
        Pokemon pokemon;
        try {
            pokemon = Pokemon.Companion.loadFromNBT(player.registryAccess(), data);
        } catch (RuntimeException e) {
            player.displayClientMessage(Component.translatable("nekorointegrations.burner.broken"), true);
            return false;
        }
        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(player);
        if (party.add(pokemon)) return true;
        PCStore pc = Cobblemon.INSTANCE.getStorage().getPC(player);
        if (pc.add(pokemon)) return true;
        player.displayClientMessage(Component.translatable("nekorointegrations.burner.no_room"), true);
        return false;
    }

    private static void effects(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.6f, 1.2f);
        level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 12, 0.25, 0.3, 0.25, 0.02);
    }
}
