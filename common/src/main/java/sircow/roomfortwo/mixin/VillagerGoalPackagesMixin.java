package sircow.roomfortwo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sircow.roomfortwo.util.BedOccupancyTracker;

@Mixin(VillagerGoalPackages.class)
public class VillagerGoalPackagesMixin {
    @Unique private static boolean roomfortwo$bedBlocked;

    @Inject(method = "validateBedPoi", at = @At("HEAD"))
    private static void roomfortwo$overrideBedBlocked(ServerLevel level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        roomfortwo$bedBlocked = BedOccupancyTracker.isVillagerBedBlocked(level, pos);
    }

    @Redirect(method = "validateBedPoi", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValueOrElse(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Comparable;"))
    private static Comparable<?> roomfortwo$useBlockedState(BlockState state, Property<?> property, Comparable<?> defaultValue) {
        return roomfortwo$bedBlocked;
    }
}
