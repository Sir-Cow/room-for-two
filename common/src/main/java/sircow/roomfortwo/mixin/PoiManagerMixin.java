package sircow.roomfortwo.mixin;

import com.mojang.datafixers.DataFixer;
import net.minecraft.core.HolderGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sircow.roomfortwo.gamerule.ModGameRules;

import java.nio.file.Path;

@Mixin(PoiManager.class)
public class PoiManagerMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void roomfortwo$bindGameRules(RegionStorageInfo info, Path folder, DataFixer fixerUpper, boolean sync, HolderGetter.Provider registryAccess, ServerLevel level, CallbackInfo ci) {
        ModGameRules.bind(level.getGameRules());
    }
}
