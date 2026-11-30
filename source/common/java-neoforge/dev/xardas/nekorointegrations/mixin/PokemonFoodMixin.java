package dev.xardas.nekorointegrations.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.cobblemon.mod.common.item.AprijuiceItem;
import com.cobblemon.mod.common.item.PokePuffItem;
import com.cobblemon.mod.common.item.RegionalFoodItem;

import dev.xardas.nekorointegrations.cobblemon.PokemonFood;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;

/** Cobblemon food opens the party screen only through the "Feed a Pokemon" key (see PokemonFood). */
@Mixin(value = {RegionalFoodItem.class, PokePuffItem.class, AprijuiceItem.class}, remap = false)
public abstract class PokemonFoodMixin {
    @Inject(method = "interactGeneral", at = @At("HEAD"), cancellable = true)
    private void nekorointegrations$noParty(ServerPlayer player, ItemStack stack,
                                            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!PokemonFood.partyAllowed()) cir.setReturnValue(InteractionResultHolder.pass(stack));
    }
}
