package dev.thekimcreates.curvify.mixin;

import dev.thekimcreates.curvify.state.PanelIndex;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.BlockState;
import org.mtr.mapping.holder.BlockView;
import org.mtr.mapping.holder.ShapeContext;
import org.mtr.mapping.holder.VoxelShape;
import org.mtr.mod.block.BlockPSDAPGGlassEndBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockPSDAPGGlassEndBase.class, remap = false)
public abstract class GlassEndMixin {
   @Inject(method = "getOutlineShape2", at = @At("HEAD"), cancellable = true)
   private void curvify$end(BlockState state, BlockView view, BlockPos pos, ShapeContext context, CallbackInfoReturnable<VoxelShape> result) {
      PanelIndex index = PanelIndex.forView((net.minecraft.world.BlockView)view.data);
      net.minecraft.util.shape.VoxelShape shape = index == null
         ? null
         : index.shape((net.minecraft.util.math.BlockPos)pos.data, (net.minecraft.block.BlockState)state.data);
      if (shape != null) {
         result.setReturnValue(new VoxelShape(shape));
      }
   }
}
