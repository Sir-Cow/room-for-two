package sircow.roomfortwo.gamerule;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;
import sircow.roomfortwo.Constants;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.ToIntFunction;

public class ModGameRules {
    private static final Map<Identifier, GameRule<?>> RULES = new LinkedHashMap<>();

    public static final GameRule<Boolean> ONE_VILLAGER_PER_BED = defineBoolean("one_villager_per_bed", GameRuleCategory.MOBS, true);
    public static final GameRule<Boolean> VILLAGERS_CAN_SHARE_BED_WITH_PLAYERS = defineBoolean("villagers_can_share_bed_with_players", GameRuleCategory.MOBS, true);

    private static GameRules gameRules;

    public static Map<Identifier, GameRule<?>> getRules() {
        return RULES;
    }

    public static void bind(GameRules rules) {
        gameRules = rules;
    }

    public static boolean oneVillagerPerBed() {
        return gameRules == null || gameRules.get(ONE_VILLAGER_PER_BED);
    }

    private static GameRule<Boolean> defineBoolean(String path, GameRuleCategory category, boolean defaultValue) {
        return define(
                path,
                category,
                GameRuleType.BOOL,
                BooleanArgument.INSTANCE,
                GameRuleTypeVisitor::visitBoolean,
                Codec.BOOL,
                value -> value ? 1 : 0,
                defaultValue
        );
    }

    private static GameRule<Integer> defineInteger(String path, GameRuleCategory category, int defaultValue, int min, int max) {
        return define(
                path,
                category,
                GameRuleType.INT,
                new IntegerArgument(MinMaxBounds.Ints.between(min, max).bounds()),
                GameRuleTypeVisitor::visitInteger,
                Codec.intRange(min, max),
                value -> value,
                defaultValue
        );
    }

    private static <T> GameRule<T> define(String path, GameRuleCategory category, GameRuleType type, SerializableArgument.ContextFree<T> argument, GameRules.VisitorCaller<T> visitor, Codec<T> codec, ToIntFunction<T> commandResult, T defaultValue) {
        GameRule<T> rule = new GameRule<>(
                category,
                type,
                argument,
                visitor,
                codec,
                commandResult,
                defaultValue,
                FeatureFlagSet.of()
        );

        RULES.put(Constants.id(path), rule);
        return rule;
    }
}