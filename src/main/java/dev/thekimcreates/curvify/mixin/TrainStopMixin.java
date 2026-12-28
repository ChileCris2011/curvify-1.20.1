package dev.thekimcreates.curvify.mixin;

import dev.thekimcreates.curvify.state.TrainStops;
import org.mtr.core.data.PathData;
import org.mtr.core.data.TransportMode;
import org.mtr.core.data.Vehicle;
import org.mtr.core.data.VehicleExtraData;
import org.mtr.core.generated.data.VehicleSchema;
import org.mtr.core.simulation.Simulator;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Vehicle.class, remap = false)
public abstract class TrainStopMixin extends VehicleSchema {
   private TrainStopMixin() {
      super(TransportMode.TRAIN, null);
   }

   @Inject(method = "simulateStopped", at = @At("RETURN"))
   private void curvify$stop(long millis, ObjectArrayList<?> positions, int index, CallbackInfo ci) {
      if (this.data instanceof Simulator simulator) {
         Vehicle train = (Vehicle)(Object)this;
         VehicleExtraData extra = train.vehicleExtraData;
         if (!train.isMoving() && extra.getDoorMultiplier() > 0) {
            for (int i = index; i >= 0 && i < extra.immutablePath.size(); i--) {
               PathData path = (PathData)extra.immutablePath.get(i);
               if (path.getEndDistance() < this.railProgress - extra.getTotalVehicleLength()) {
                  break;
               }

               if (path.getStartDistance() < this.railProgress) {
                  TrainStops.mark(simulator.dimension, path.getRail().getHexId());
               }
            }
         }
      }
   }
}
