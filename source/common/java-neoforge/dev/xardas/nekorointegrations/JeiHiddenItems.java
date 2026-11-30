package dev.xardas.nekorointegrations;

import java.util.List;
import java.util.Optional;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Hides the crops that turn 1:1 into another mod's version (recipes in data/nekorointegrations/recipe/convert),
 * so JEI shows each crop once. Only loaded by JEI.
 */
@JeiPlugin
public final class JeiHiddenItems implements IModPlugin {
    /** Hidden item, then the item it turns into; hidden only when that item exists. */
    private static final String[][] HIDDEN = {
            {"croptopia:tomato", "farmersdelight:tomato"}, {"farm_and_charm:tomato", "farmersdelight:tomato"},
            {"croptopia:tomato_seed", "farmersdelight:tomato_seeds"}, {"farm_and_charm:tomato_seeds", "farmersdelight:tomato_seeds"},
            {"croptopia:onion", "farmersdelight:onion"}, {"farm_and_charm:onion", "farmersdelight:onion"},
            {"croptopia:onion_seed", "farmersdelight:onion"},
            {"croptopia:cabbage", "farmersdelight:cabbage"}, {"croptopia:cabbage_seed", "farmersdelight:cabbage_seeds"},
            {"croptopia:rice", "farmersdelight:rice"}, {"croptopia:rice_seed", "farmersdelight:rice"},
            {"croptopia:lettuce", "farm_and_charm:lettuce"}, {"croptopia:lettuce_seed", "farm_and_charm:lettuce_seeds"},
            {"croptopia:corn", "farm_and_charm:corn"}, {"croptopia:corn_seed", "farm_and_charm:corn"},
            {"croptopia:barley", "farm_and_charm:barley"}, {"croptopia:barley_seed", "farm_and_charm:barley_seeds"},
            {"croptopia:oat", "farm_and_charm:oat"}, {"croptopia:oat_seed", "farm_and_charm:oat_seeds"},
            {"croptopia:strawberry", "farm_and_charm:strawberry"}, {"croptopia:strawberry_seed", "farm_and_charm:strawberry"},
            {"croptopia:flour", "farm_and_charm:flour"}, {"croptopia:dough", "farm_and_charm:dough"},
            {"croptopia:hops", "brewery:hops"}};

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("nekorointegrations", "hidden_items");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        List<ItemStack> stacks = java.util.Arrays.stream(HIDDEN)
                .filter(pair -> BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(pair[1])))
                .map(pair -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(pair[0])))
                .flatMap(Optional::stream)
                .map(ItemStack::new)
                .toList();
        if (!stacks.isEmpty()) runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, stacks);
    }
}
