package dev.thekimcreates.curvify.mixin;

import dev.thekimcreates.curvify.state.PanelIndex;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class EdgeNeighborMixin {
   @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
   private static void curvify$expose(
      BlockState state, BlockView view, BlockPos pos, Direction direction, BlockPos neighbor, CallbackInfoReturnable<Boolean> result
   ) {
      if (PanelIndex.CLIENT.hasAnchor(neighbor) && PanelIndex.CLIENT.isEdge(neighbor, view.getBlockState(neighbor))) {
         result.setReturnValue(true);
      }
   }
}
