package sircow.roomfortwo.mixin;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.SetClosestHomeAsWalkTarget;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import org.apache.commons.lang3.mutable.MutableLong;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sircow.roomfortwo.util.BedOccupancyTracker;

@Mixin(SetClosestHomeAsWalkTarget.class)
public class SetClosestHomeAsWalkTargetMixin {
    @Unique private static ServerLevel roomfortwo$level;

    @Inject(method = "lambda$create$4", at = @At("HEAD"))
    private static void roomfortwo$captureLevel(MutableLong lastUpdate, Long2LongMap batchCache, MemoryAccessor walkTarget, float speedModifier, ServerLevel level, PathfinderMob body, long timestamp, CallbackInfoReturnable<Boolean> cir) {
        roomfortwo$level = level;
    }

    @Redirect(method = "lambda$create$4", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/declarative/MemoryAccessor;set(Ljava/lang/Object;)V"))
    private static void roomfortwo$skipBlockedBed(MemoryAccessor accessor, Object value) {
        ServerLevel level = roomfortwo$level;

        if (level != null && value instanceof WalkTarget walkTarget && BedOccupancyTracker.isVillagerBedBlocked(level, walkTarget.getTarget().currentBlockPosition())) {
            return;
        }

        accessor.set(value);
    }
}
