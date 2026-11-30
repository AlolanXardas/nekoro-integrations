package dev.xardas.nekorointegrations.burner;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * A Blaze Burner holding a Pokemon drops an item that still holds it (broken, blown up or picked up with a wrench).
 * Create's loot table drops a plain Blaze Burner, so the Pokemon would be lost. Knows nothing about Cobblemon or
 * Create: it only copies the item data the burner block kept from its item.
 */
public final class BurnerPokemonLoot extends LootModifier {
    public static final MapCodec<BurnerPokemonLoot> CODEC =
            RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, BurnerPokemonLoot::new));

    public BurnerPokemonLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        BlockEntity be = context.getParamOrNull(LootContextParams.BLOCK_ENTITY);
        if (be == null) return loot;
        CustomData data = be.components().get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(BurnerPokemon.KEY)) return loot;
        for (ItemStack stack : loot) {
            if (BurnerPokemon.isBurner(stack)) {
                stack.set(DataComponents.CUSTOM_DATA, data);
                var lore = be.components().get(DataComponents.LORE);
                if (lore != null) stack.set(DataComponents.LORE, lore);
                break;
            }
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
