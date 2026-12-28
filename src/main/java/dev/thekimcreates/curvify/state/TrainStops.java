package dev.thekimcreates.curvify.state;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.mtr.mapping.holder.World;
import org.mtr.mod.Init;
import org.mtr.mod.block.BlockPSDAPGDoorBase;

public final class TrainStops {
   private static final Map<Stop, Long> stops = new ConcurrentHashMap();

   private TrainStops() {
   }

   public static void mark(String dimension, String railId) {
      stops.put(new Stop(dimension, railId), System.nanoTime() + 3200000000L);
   }

   public static void expire() {
      long now = System.nanoTime();
      stops.values().removeIf((deadline) -> deadline < now);
   }

   public static void clear() {
      stops.clear();
   }

   public static void receive(ServerPlayerEntity player, BlockPos pos, int step) {
      ServerWorld world = player.getServerWorld();
      if (step >= 0 && step <= 32 && pos.isWithinDistance(player.getPos(), (double)48.0F) && world.isChunkLoaded(pos)) {
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() instanceof BlockPSDAPGDoorBase) {
            PanelIndex.Entry entry = CurvifyPlacementState.get(world).index.find(pos, state);
            if (entry != null && pos.equals(entry.pair())) {
               if ((Long)stops.getOrDefault(new Stop(Init.getWorldId(new World(world)), entry.railId), Long.MIN_VALUE) >= System.nanoTime()) {
                  entry.report(world.getTime(), step);
               }
            }
         }
      }
   }

   public static double opening(ServerWorld world, PanelIndex.Entry entry) {
      BlockPos base = entry.panel.base();
      if (!unlocked(world, base)) {
         return (double)0.0F;
      } else {
         for(int depth = 2; depth <= 3; ++depth) {
            if (world.isEmittingRedstonePower(base.down(depth), Direction.UP) || world.isEmittingRedstonePower(entry.other().down(depth), Direction.UP)) {
               return (double)1.0F;
            }
         }

         return entry.reported(world.getTime());
      }
   }

   private static boolean unlocked(ServerWorld world, BlockPos base) {
      BlockState state = world.getBlockState(base);
      return state.getProperties().stream().anyMatch((p) -> p.getName().equals("unlocked") && Boolean.TRUE.equals(state.get(p)));
   }

   private static record Stop(String dimension, String rail) {
   }
}
