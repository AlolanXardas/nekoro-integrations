package dev.xardas.nekorointegrations.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;

import dev.xardas.nekorointegrations.create.SawCut;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A placed saw: the tree falls away from the saw. See CreateDynamicTreeMixin. */
@Mixin(value = SawBlockEntity.class, remap = false)
public abstract class CreateSawMixin {
    @Inject(method = "onBlockBroken", at = @At("HEAD"))
    private void nekorointegrations$side(BlockState broken, CallbackInfo ci) {
        BlockState saw = ((BlockEntity) (Object) this).getBlockState();
        if (saw.hasProperty(SawBlock.FACING)) {
            SawCut.set(saw.getValue(SawBlock.FACING).getOpposite());
        }
    }

    @Inject(method = "onBlockBroken", at = @At("RETURN"))
    private void nekorointegrations$clear(BlockState broken, CallbackInfo ci) {
        SawCut.clear();
    }
}
