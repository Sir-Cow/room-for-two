package sircow.roomfortwo.mixin;

import com.mojang.datafixers.DataFixer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sircow.roomfortwo.gamerule.ModGameRules;

import java.nio.file.Path;
import java.util.function.Predicate;
import java.util.stream.Stream;

@Mixin(PoiManager.class)
public class PoiManagerMixin {
    @Unique private ServerLevel roomfortwo$level;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void roomfortwo$captureLevel(RegionStorageInfo info, Path folder, DataFixer fixerUpper, boolean sync, RegistryAccess registryAccess, ChunkIOErrorReporter errorReporter, LevelHeightAccessor levelHeightAccessor, CallbackInfo ci) {
        if (levelHeightAccessor instanceof ServerLevel level) this.roomfortwo$level = level;
    }

    @Redirect(method = "getInRange", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/village/poi/PoiManager;getInSquare(Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy;)Ljava/util/stream/Stream;"))
    private Stream<PoiRecord> roomfortwo$uncapHomePoi(PoiManager instance, Predicate<Holder<PoiType>> predicate, BlockPos centre, int radius, PoiManager.Occupancy occupancy) {
        boolean oneVillagerPerBed = this.roomfortwo$level != null && this.roomfortwo$level.getGameRules().getBoolean(ModGameRules.ONE_VILLAGER_PER_BED);

        if (occupancy != PoiManager.Occupancy.HAS_SPACE || oneVillagerPerBed) {
            return instance.getInSquare(predicate, centre, radius, occupancy);
        }

        return instance.getInSquare(predicate, centre, radius, PoiManager.Occupancy.ANY).filter(record -> record.getPoiType().is(PoiTypes.HOME) || occupancy.getTest().test(record));
    }
}
