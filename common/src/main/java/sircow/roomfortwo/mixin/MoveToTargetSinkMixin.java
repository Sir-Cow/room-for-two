package sircow.roomfortwo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sircow.roomfortwo.util.BedOccupancyTracker;

import java.util.Optional;

@Mixin(MoveToTargetSink.class)
public class MoveToTargetSinkMixin {
    @Inject(method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;)Z", at = @At("HEAD"), cancellable = true)
    private void roomfortwo$skipBlockedBedStart(ServerLevel level, Mob mob, CallbackInfoReturnable<Boolean> cir) {
        if (roomfortwo$isBlockedBed(level, mob)) {
            mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            mob.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canStillUse(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;J)Z", at = @At("HEAD"), cancellable = true)
    private void roomfortwo$stopBlockedBedTarget(ServerLevel level, Mob mob, long time, CallbackInfoReturnable<Boolean> cir) {
        if (roomfortwo$isBlockedBed(level, mob)) {
            cir.setReturnValue(false);
        }
    }

    @Unique
    private static boolean roomfortwo$isBlockedBed(ServerLevel level, Mob mob) {
        Optional<WalkTarget> walkTarget = mob.getBrain().getMemory(MemoryModuleType.WALK_TARGET);
        if (walkTarget.isEmpty()) return false;

        BlockPos pos = walkTarget.get().getTarget().currentBlockPosition();
        if (!level.getBlockState(pos).is(BlockTags.BEDS)) return false;

        return BedOccupancyTracker.isVillagerBedBlocked(level, pos);
    }
}
