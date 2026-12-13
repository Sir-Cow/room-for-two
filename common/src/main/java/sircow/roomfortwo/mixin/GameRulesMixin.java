package sircow.roomfortwo.mixin;

import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sircow.roomfortwo.gamerule.ModGameRules;

import java.util.Map;

@Mixin(GameRules.class)
public class GameRulesMixin {
    @Shadow @Final private static Map<GameRules.Key<?>, GameRules.Type<?>> GAME_RULE_TYPES;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void roomfortwo$registerGameRules(CallbackInfo ci) {
        ModGameRules.ONE_VILLAGER_PER_BED = roomfortwo$define("roomfortwo:one_villager_per_bed");
        ModGameRules.VILLAGERS_CAN_SHARE_BED_WITH_PLAYERS = roomfortwo$define("roomfortwo:villagers_can_share_bed_with_players");
    }

    @Unique
    private static GameRules.Key<GameRules.BooleanValue> roomfortwo$define(String name) {
        GameRules.Key<GameRules.BooleanValue> key = new GameRules.Key<>(name, GameRules.Category.MOBS);
        GAME_RULE_TYPES.put(key, GAME_RULE_TYPES.get(GameRules.RULE_DOENTITYDROPS));
        return key;
    }
}
