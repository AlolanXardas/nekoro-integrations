package dev.xardas.nekorointegrations.mixin;

import java.util.function.BiConsumer;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.dtteam.dynamictrees.api.network.BranchDestructionData;
import com.dtteam.dynamictrees.block.branch.BranchBlock;
import com.dtteam.dynamictrees.block.branch.TrunkShellBlock;
import com.dtteam.dynamictrees.tree.TreeHelper;
import com.simibubi.create.compat.dynamictrees.DynamicTree;
import com.simibubi.create.content.kinetics.saw.SawBlock;

import dev.xardas.nekorointegrations.create.SawCut;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create 6 ships its Dynamic Trees compat as an empty stub, so the saw only takes a single branch block of a Dynamic
 * Trees tree. This fills both methods: the saw sees branches and trunk shells (the outer blocks of thick trunks), and
 * cutting one fells the whole tree with Dynamic Trees' own drops. Ported from Dynamic Trees - Create by PixellCubed
 * (MIT), without its falling tree animation.
 */
@Mixin(value = DynamicTree.class, remap = false)
public abstract class CreateDynamicTreeMixin {
    @Shadow
    private BlockPos startCutPos;

    @Inject(method = "isDynamicBranch", at = @At("HEAD"), cancellable = true)
    private static void nekorointegrations$isBranch(Block block, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(TreeHelper.isBranch(block) || block instanceof TrunkShellBlock);
    }

    @Inject(method = "destroyBlocks", at = @At("HEAD"), cancellable = true)
    private void nekorointegrations$fell(Level level, ItemStack toDamage, @Nullable Player player,
                                         BiConsumer<BlockPos, ItemStack> drop, CallbackInfo ci) {
        ci.cancel();
        Direction side = SawCut.take();
        BlockPos sawAt = startCutPos;
        BlockPos cut = startCutPos;
        BlockState state = level.getBlockState(cut);
        BranchBlock branch = TreeHelper.getBranch(state);
        if (branch == null && state.getBlock() instanceof TrunkShellBlock shell) {
            TrunkShellBlock.ShellMuse muse = shell.getMuse(level, state, cut);
            if (muse != null) {
                cut = muse.pos();
                branch = TreeHelper.getBranch(level.getBlockState(cut));
            }
        }
        if (branch == null) {
            return;
        }
        if (side == null || side.getAxis().isVertical()) {
            side = sawBeside(level, sawAt);
        }
        if (side == null) {
            side = Direction.Plane.HORIZONTAL.getRandomDirection(level.random);
        }
        level.levelEvent(null, 2001, cut, Block.getId(level.getBlockState(cut)));
        BranchDestructionData tree = branch.destroyBranchFromNode(level, cut, side, false, player);
        BlockPos at = cut;
        for (ItemStack stack : tree.species.getBranchesDrops(level, tree.woodVolume)) {
            drop.accept(at, stack);
        }
        for (BranchBlock.ItemStackPos leaves : tree.leavesDrops) {
            drop.accept(at.offset(leaves.pos), leaves.stack);
        }
    }

    /** A placed saw next to the cut block: its side. */
    @Nullable
    private static Direction sawBeside(Level level, BlockPos pos) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(d)).getBlock() instanceof SawBlock) {
                return d;
            }
        }
        return null;
    }
}
