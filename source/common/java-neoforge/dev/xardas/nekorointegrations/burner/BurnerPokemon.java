package dev.xardas.nekorointegrations.burner;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Create's Blaze Burner by registry id and block state names, so the mod compiles without Create. No Cobblemon here:
 * {@link BurnerPokemonLoot} uses this class even when Cobblemon is missing.
 */
public final class BurnerPokemon {
    /** Key in the burner item's custom data (and in the placed burner's kept components): the Pokemon's save data. */
    public static final String KEY = "nekorointegrations:pokemon";

    private static final ResourceLocation BURNER = ResourceLocation.fromNamespaceAndPath("create", "blaze_burner");
    private static final ResourceLocation EMPTY_BURNER = ResourceLocation.fromNamespaceAndPath("create", "empty_blaze_burner");

    private BurnerPokemon() {
    }

    public static boolean isBurner(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(BURNER);
    }

    public static boolean isEmptyBurner(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(EMPTY_BURNER);
    }

    public static boolean isBurner(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(BURNER);
    }

    public static ItemStack burnerItem() {
        return new ItemStack(BuiltInRegistries.ITEM.get(BURNER));
    }

    public static ItemStack emptyBurnerItem() {
        Item item = BuiltInRegistries.ITEM.get(EMPTY_BURNER);
        return new ItemStack(item);
    }

    /** The burner block without a blaze (Create's "empty" burner state, which has no block entity). */
    public static BlockState emptied(BlockState state) {
        Block block = state.getBlock();
        Property<?> heat = block.getStateDefinition().getProperty("blaze");
        return heat == null ? state : withValue(state, heat, "none");
    }

    private static <T extends Comparable<T>> BlockState withValue(BlockState state, Property<T> property, String name) {
        return property.getValue(name).map(value -> state.setValue(property, value)).orElse(state);
    }
}
