package sircow.roomfortwo.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sircow.roomfortwo.gamerule.ModGameRules;

import java.util.function.Predicate;

@Mixin(PoiManager.Occupancy.class)
public class OccupancyMixin {
    @ModifyReturnValue(method = "getTest", at = @At("RETURN"))
    private Predicate<? super PoiRecord> roomfortwo$allowOccupiedBeds(Predicate<? super PoiRecord> original) {
        if ((PoiManager.Occupancy) (Object) this != PoiManager.Occupancy.HAS_SPACE || ModGameRules.oneVillagerPerBed()) {
            return original;
        }

        return record -> record.getPoiType().is(PoiTypes.HOME) || original.test(record);
    }
}
