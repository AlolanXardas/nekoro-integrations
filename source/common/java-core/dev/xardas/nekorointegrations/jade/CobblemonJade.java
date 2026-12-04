package dev.xardas.nekorointegrations.jade;

import java.util.Locale;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.pokeball.catching.CatchRateModifier;
import com.cobblemon.mod.common.api.pokedex.CaughtCount;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.item.PokeBallItem;
import com.cobblemon.mod.common.pokeball.PokeBall;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.status.PersistentStatus;
import com.cobblemon.mod.common.pokemon.status.PersistentStatusContainer;
import com.cobblemon.mod.common.pokemon.status.statuses.persistent.BurnStatus;
import com.cobblemon.mod.common.pokemon.status.statuses.persistent.FrozenStatus;
import com.cobblemon.mod.common.pokemon.status.statuses.persistent.ParalysisStatus;
import com.cobblemon.mod.common.pokemon.status.statuses.persistent.PoisonBadlyStatus;
import com.cobblemon.mod.common.pokemon.status.statuses.persistent.PoisonStatus;
import com.cobblemon.mod.common.pokemon.status.statuses.persistent.SleepStatus;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.config.IPluginConfig;

/**
 * Catch chance of a wild Pokemon with the Poke Ball in the player's hand, shown in Jade (nothing without a ball).
 * Worked out on the server, which knows the battle, the player's Pokedex and every ball's conditions; it follows
 * Cobblemon's own capture calculation (CobblemonCaptureCalculator) without its random rolls.
 */
public final class CobblemonJade implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    private static final CobblemonJade CATCH_CHANCE = new CobblemonJade();
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("nekorointegrations", "catch_chance");
    private static final String CHANCE = "nekoro_catch_chance";
    private static final String BALL = "nekoro_catch_ball";
    private static boolean warned;

    private CobblemonJade() { }

    public static void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(CATCH_CHANCE, PokemonEntity.class);
    }

    public static void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(CATCH_CHANCE, PokemonEntity.class);
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        if (!(accessor.getEntity() instanceof PokemonEntity entity) || !(accessor.getPlayer() instanceof ServerPlayer player)) return;
        try {
            Pokemon pokemon = entity.getPokemon();
            if (!pokemon.isWild()) return;
            // only while a ball is in hand, like Jade shows harvest info for the held tool
            PokeBall ball = heldBall(player);
            if (ball == null) return;
            data.putFloat(CHANCE, chance(player, entity, pokemon, ball));
            data.putString(BALL, BuiltInRegistries.ITEM.getKey(ball.item()).toString());
        } catch (Exception e) {
            // a Cobblemon update that changes the calculation only hides this line
            if (!warned) LogUtils.getLogger().warn("Nekoro Integrations: catch chance not available", e);
            warned = true;
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(CHANCE)) return;
        float chance = data.getFloat(CHANCE);
        ItemStack ball = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(data.getString(BALL))));
        ChatFormatting color = chance >= 0.6f ? ChatFormatting.GREEN : chance >= 0.25f ? ChatFormatting.YELLOW : ChatFormatting.RED;
        tooltip.add(Component.translatable("nekorointegrations.jade.catch_chance",
                Component.literal(percent(chance)).withStyle(color),
                ball.getHoverName().copy().withStyle(ChatFormatting.GRAY)));
    }

    private static String percent(float chance) {
        if (chance >= 0.995f) return "100%";
        if (chance <= 0) return "0%";
        if (chance < 0.1f) return String.format(Locale.ROOT, "%.1f%%", chance * 100);
        return Math.round(chance * 100) + "%";
    }

    private static PokeBall heldBall(ServerPlayer player) {
        if (player.getMainHandItem().getItem() instanceof PokeBallItem item) return item.getPokeBall();
        if (player.getOffhandItem().getItem() instanceof PokeBallItem item) return item.getPokeBall();
        return null;
    }

    /** The chance that one throw catches the Pokemon: critical capture (one shake) or four shakes. */
    static float chance(ServerPlayer player, PokemonEntity entity, Pokemon pokemon, PokeBall ball) {
        CatchRateModifier modifier = ball.getCatchRateModifier();
        if (modifier.isGuaranteed()) return 1;
        int maxHealth = Math.max(1, pokemon.getMaxHealth());
        float inBattle = entity.getBattleId() != null ? 1.0f : 0.5f;
        float base = (3f * maxHealth - 2f * pokemon.getCurrentHealth()) * pokemon.getForm().getCatchRate() * inBattle;
        float bonus = modifier.isValid(player, pokemon) ? modifier.value(player, pokemon) : 1.0f;
        float rate = ((Number) modifier.behavior(player, pokemon).getMutator().invoke(base, bonus)).floatValue() / (3f * maxHealth);
        rate *= statusBonus(pokemon);
        int level = pokemon.getLevel();
        if (level < 13) rate *= Math.max((36 - 2 * level) / 10, 1);
        if (rate <= 0) return 0;

        double shake = Math.min(1.0, Math.round(65536.0 / Math.pow(255.0 / rate, 0.1875)) / 65537.0);
        int caught = ((Number) Cobblemon.INSTANCE.getPlayerDataManager().getPokedexData(player)
                .getGlobalCalculatedValue(CaughtCount.INSTANCE)).intValue();
        double critical = Math.min(1.0, Math.max(0, Math.round(rate * criticalMultiplier(caught) / 6f)) / 256.0);
        return (float) (critical * shake + (1 - critical) * Math.pow(shake, 4));
    }

    private static float statusBonus(Pokemon pokemon) {
        PersistentStatusContainer container = pokemon.getStatus();
        PersistentStatus status = container == null ? null : container.getStatus();
        if (status instanceof SleepStatus || status instanceof FrozenStatus) return 2.5f;
        if (status instanceof ParalysisStatus || status instanceof BurnStatus || status instanceof PoisonStatus
                || status instanceof PoisonBadlyStatus) return 1.5f;
        return 1;
    }

    /** Critical captures become more likely the more Pokemon the player has caught. */
    private static float criticalMultiplier(int caught) {
        if (caught <= 30) return 0;
        if (caught <= 150) return 0.5f;
        if (caught <= 300) return 1;
        if (caught <= 450) return 1.5f;
        if (caught <= 600) return 2;
        return 2.5f;
    }
}
