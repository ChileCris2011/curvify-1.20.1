package dev.thekimcreates.curvify.mixin;

import dev.thekimcreates.curvify.state.PanelIndex;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.AbstractBlock.AbstractBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlockState.class)
public abstract class EdgeShapeMixin {
   @Inject(
      method = {
            "getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;",
            "getOutlineShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;"
      },
      at = @At("RETURN"),
      cancellable = true
   )
   private void curvify$edge(BlockView view, BlockPos pos, ShapeContext context, CallbackInfoReturnable<VoxelShape> result) {
      this.curvify$apply(view, pos, result);
   }

   @Inject(
      method = "getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/shape/VoxelShape;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void curvify$cachedEdge(BlockView view, BlockPos pos, CallbackInfoReturnable<VoxelShape> result) {
      this.curvify$apply(view, pos, result);
   }

   private void curvify$apply(BlockView view, BlockPos pos, CallbackInfoReturnable<VoxelShape> result) {
      BlockState state = (BlockState)(Object)this;
      if (PanelIndex.candidate(state.getBlock())) {
         PanelIndex index = PanelIndex.forView(view);
         if (index != null) {
            PanelIndex.Entry entry = index.find(pos, state);
            if (entry != null && pos.getY() == entry.panel.base().getY() - 1) {
               result.setReturnValue(entry.warp((VoxelShape)result.getReturnValue()));
            }
         }
      }
   }
}
