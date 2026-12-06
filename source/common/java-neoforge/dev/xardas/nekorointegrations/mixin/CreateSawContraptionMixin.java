package dev.xardas.nekorointegrations.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.saw.SawMovementBehaviour;

import dev.xardas.nekorointegrations.create.SawCut;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A saw on a moving contraption: the tree falls away from the saw, in the contraption's current rotation. */
@Mixin(value = SawMovementBehaviour.class, remap = false)
public abstract class CreateSawContraptionMixin {
    @Inject(method = "onBlockBroken", at = @At("HEAD"))
    private void nekorointegrations$side(MovementContext context, BlockPos pos, BlockState broken, CallbackInfo ci) {
        if (context.state == null || !context.state.hasProperty(SawBlock.FACING)) {
            return;
        }
        Vec3 facing = Vec3.atLowerCornerOf(context.state.getValue(SawBlock.FACING).getNormal());
        if (context.rotation != null) {
            facing = context.rotation.apply(facing);
        }
        SawCut.set(Direction.getNearest(facing.x, facing.y, facing.z).getOpposite());
    }

    @Inject(method = "onBlockBroken", at = @At("RETURN"))
    private void nekorointegrations$clear(MovementContext context, BlockPos pos, BlockState broken, CallbackInfo ci) {
        SawCut.clear();
    }
}
