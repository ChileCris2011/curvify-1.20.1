package dev.thekimcreates.curvify.mixin;

import dev.thekimcreates.curvify.state.PanelIndex;
import net.minecraft.block.BlockState;
import net.minecraft.block.AbstractBlock.AbstractBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlockState.class)
public abstract class EdgeCullingMixin {
   @Inject(method = "getCullingFace", at = @At("HEAD"), cancellable = true)
   private void curvify$uncover(BlockView view, BlockPos pos, Direction face, CallbackInfoReturnable<VoxelShape> result) {
      if (PanelIndex.CLIENT.isEdge(pos, (BlockState)(Object)this)) {
         result.setReturnValue(VoxelShapes.empty());
      }
   }
}
