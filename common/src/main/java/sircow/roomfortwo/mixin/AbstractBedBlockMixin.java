package sircow.roomfortwo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sircow.roomfortwo.gamerule.ModGameRules;
import sircow.roomfortwo.util.BedOccupancyTracker;

@Mixin(AbstractBedBlock.class)
public class AbstractBedBlockMixin {
    @Redirect(method = "useWithoutItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;", ordinal = 4))
    private Comparable<?> roomfortwo$use(BlockState state, Property<?> property) {
        return false;
    }

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void roomfortwo$blockSleepingWithVillager(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (serverLevel.getGameRules().get(ModGameRules.VILLAGERS_CAN_SHARE_BED_WITH_PLAYERS)) return;

        BlockPos headPos = state.getValue(AbstractBedBlock.PART) != BedPart.HEAD ? pos.relative(state.getValue(AbstractBedBlock.FACING)) : pos;
        if (!BedOccupancyTracker.hasOccupantType(serverLevel, headPos, Villager.class)) return;

        player.sendOverlayMessage(Component.translatable("roomfortwo.message.villager_bed_occupied"));
        cir.setReturnValue(InteractionResult.SUCCESS_SERVER);
    }

    @Inject(method = "onStopSleeping", at = @At("HEAD"), cancellable = true)
    private void roomfortwo$preventDestroyWithOccupants(Level level, BlockPos blockPos, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) {
            int count = BedOccupancyTracker.getOccupantCount(serverLevel, blockPos);

            if (count > 0) {
                ci.cancel();
            }
        }
    }
}
