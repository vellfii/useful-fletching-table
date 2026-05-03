package velli.usefulfletchingtable.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import velli.usefulfletchingtable.ModBlocks;

@Mixin(BlockBehaviour.class)
public class BlockBehaviourMixin {
    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    public void useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (state.is(Blocks.FLETCHING_TABLE)) {
            if (!level.isClientSide()) {
                player.swing(InteractionHand.MAIN_HAND, true);
                player.openMenu(ModBlocks.FLETCHING_TABLE.defaultBlockState().getMenuProvider(level, pos));
                player.awardStat(Stats.INTERACT_WITH_SMITHING_TABLE);
                cir.setReturnValue(InteractionResult.CONSUME);
            }
        }
    }

    @Inject(method = "useItemOn", at = @At("TAIL"), cancellable = true)
    public void useItemOn(
            final ItemStack itemStack,
            final BlockState state,
            final Level level,
            final BlockPos pos,
            final Player player,
            final InteractionHand hand,
            final BlockHitResult hitResult,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (state.is(Blocks.FLETCHING_TABLE)) {
            player.swing(InteractionHand.MAIN_HAND, true);
            player.openMenu(ModBlocks.FLETCHING_TABLE.defaultBlockState().getMenuProvider(level, pos));
            player.awardStat(Stats.INTERACT_WITH_SMITHING_TABLE);
            cir.setReturnValue(InteractionResult.SUCCESS);
        } else {
            cir.setReturnValue(InteractionResult.TRY_WITH_EMPTY_HAND);
        }
    }
}
