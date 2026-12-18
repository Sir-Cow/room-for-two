package sircow.roomfortwo.mixin;

import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.SleepInBed;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sircow.roomfortwo.util.BedOccupancyTracker;

import java.util.Optional;

@Mixin(SleepInBed.class)
public class SleepInBedMixin {
    @Unique private boolean roomfortwo$bedBlocked;

    @Inject(method = "checkExtraStartConditions", at = @At("HEAD"))
    private void roomfortwo$computeBedBlocked(ServerLevel level, LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        Optional<GlobalPos> home = entity.getBrain().getMemory(MemoryModuleType.HOME);

        this.roomfortwo$bedBlocked = !entity.isSleeping()
                && home.isPresent()
                && home.get().dimension().equals(level.dimension())
                && BedOccupancyTracker.isVillagerBedBlocked(level, home.get().pos());
    }

    @Redirect(method = "checkExtraStartConditions", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValueOrElse(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Comparable;"))
    private Comparable<?> roomfortwo$useBlockedState(BlockState state, Property<?> property, Comparable<?> defaultValue) {
        return this.roomfortwo$bedBlocked;
    }
}
