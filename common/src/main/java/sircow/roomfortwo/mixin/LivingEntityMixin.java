package sircow.roomfortwo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sircow.roomfortwo.gamerule.ModGameRules;
import sircow.roomfortwo.trigger.ModTriggers;
import sircow.roomfortwo.util.BedOccupancyTracker;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow public abstract Optional<BlockPos> getSleepingPos();

    @Unique private Vec3 roomfortwo$preSleepPos;
    @Unique private boolean roomfortwo$wasSleeping;

    @Invoker("setPosToBed")
    protected abstract void roomfortwo$callSetPosToBed(BlockPos pos);

    @Inject(method = "startSleeping", at = @At("HEAD"))
    private void roomfortwo$onStartSleepingHead(BlockPos pos, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        this.roomfortwo$preSleepPos = self.position();
        this.roomfortwo$wasSleeping = self.isSleeping();
    }

    @Inject(method = "startSleeping", at = @At("TAIL"))
    private void roomfortwo$onStartSleepingTail(BlockPos pos, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        Vec3 enteringPos = this.roomfortwo$preSleepPos;
        this.roomfortwo$preSleepPos = null;

        if (this.roomfortwo$wasSleeping) return;
        if (!(self.level() instanceof ServerLevel serverLevel)) return;

        if (self instanceof Villager) enteringPos = BedOccupancyTracker.takeVillagerApproachPos(self.getId(), pos, enteringPos);

        BedOccupancyTracker.updateBedOccupancy(serverLevel, pos, -1, self.getId(), enteringPos);

        if (BedOccupancyTracker.getOccupantCount(serverLevel, pos) >= 2) {
            for (LivingEntity occupant : BedOccupancyTracker.getOccupants(serverLevel, pos)) {
                if (occupant instanceof ServerPlayer occupantPlayer) ModTriggers.BED_OCCUPANCY.trigger(occupantPlayer);
            }
        }
    }

    // compat for other mods that don't use the vanilla BedBlock
    @Inject(method = "startSleeping", at = @At("TAIL"))
    private void roomfortwo$clearOccupiedFlag(BlockPos pos, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self.level() instanceof ServerLevel)) return;

        BlockState state = self.level().getBlockState(pos);
        if (state.getBlock().getClass() == BedBlock.class || !state.hasProperty(BlockStateProperties.OCCUPIED)) return;

        if (state.getValue(BlockStateProperties.OCCUPIED)) {
            self.level().setBlock(pos, state.setValue(BlockStateProperties.OCCUPIED, false), 3);
        }
    }

    @Inject(method = "stopSleeping", at = @At("HEAD"))
    private void roomfortwo$onStopSleepingHead(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self.level() instanceof ServerLevel serverLevel)) return;

        BedOccupancyTracker.setCurrentlyLeaving(self.getId());
        self.getSleepingPos().ifPresent(pos ->
                BedOccupancyTracker.updateBedOccupancy(serverLevel, pos, self.getId(), -1, null)
        );
    }

    @Inject(method = "stopSleeping", at = @At("TAIL"))
    private void roomfortwo$onStopSleepingTail(CallbackInfo ci) {
        BedOccupancyTracker.clearCurrentlyLeaving();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void roomfortwo$enforceBedRules(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (!self.isSleeping() || !(self.level() instanceof ServerLevel serverLevel)) return;

        boolean oneVillagerPerBed = serverLevel.getGameRules().getBoolean(ModGameRules.ONE_VILLAGER_PER_BED);
        boolean villagersCanShareBedWithPlayers = serverLevel.getGameRules().getBoolean(ModGameRules.VILLAGERS_CAN_SHARE_BED_WITH_PLAYERS);
        if (!oneVillagerPerBed && villagersCanShareBedWithPlayers) return;

        self.getSleepingPos().ifPresent(pos -> BedOccupancyTracker.enforceBedRules(serverLevel, pos));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void roomfortwo$repinOccupantToMovedBed(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (!self.isSleeping()) return;
        if (self.level().isClientSide() && !(self instanceof Player player && player.isLocalPlayer())) return;

        self.getSleepingPos().ifPresent(this::roomfortwo$callSetPosToBed);
    }

    // store occupancy slot so it persists on leave + rejoin
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void roomfortwo$saveBedOccupantSlot(CompoundTag tag, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (!self.isSleeping()) return;

        Optional<BlockPos> sleepingPos = self.getSleepingPos();
        if (sleepingPos.isEmpty()) return;

        int slot = BedOccupancyTracker.getServerSlot(self.level(), sleepingPos.get(), self.getId());
        if (slot >= 0) tag.putInt("roomfortwo$bedSlot", slot);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void roomfortwo$restoreBedOccupantSlot(CompoundTag tag, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (!(self.level() instanceof ServerLevel serverLevel)) return;
        if (!tag.contains("roomfortwo$bedSlot") || !self.isSleeping()) return;

        int bedSlot = tag.getInt("roomfortwo$bedSlot");
        getSleepingPos().ifPresent(pos -> BedOccupancyTracker.restoreOccupant(serverLevel, pos, self.getId(), bedSlot));
    }

    @Redirect(method = "pushEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean roomfortwo$preventCrammingWhileInBed(LivingEntity self, DamageSource source, float amount) {
        return !self.isSleeping() && self.hurt(source, amount);
    }
}
