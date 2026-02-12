package primalcat.integrated_api.world.structures.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

public interface StructureConditionType<C extends StructureCondition> {
    Map<ResourceLocation, StructureConditionType<?>> CONDITION_TYPES_BY_NAME = new HashMap<>();
    Map<StructureConditionType<?>, ResourceLocation> NAME_BY_CONDITION_TYPES = new HashMap<>();

    Codec<StructureConditionType<?>> CONDITION_TYPE_CODEC = ResourceLocation.CODEC.flatXmap(
            (resourceLocation) -> Optional.ofNullable(CONDITION_TYPES_BY_NAME.get(resourceLocation))
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Unknown structure condition type: " + resourceLocation)),
            (conditionType) -> Optional.ofNullable(NAME_BY_CONDITION_TYPES.get(conditionType))
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "No ID found for structure condition type " + conditionType + ". Is it registered?"))
    );


    Codec<StructureCondition> CONDITION_CODEC = CONDITION_TYPE_CODEC.dispatch("type", StructureCondition::type, StructureConditionType::codec);

    StructureConditionType<StructureCondition> ALWAYS_TRUE = register("always_true", MapCodec.unit(StructureCondition.ALWAYS_TRUE));

    static <C extends StructureCondition> StructureConditionType<C> register(ResourceLocation resourceLocation, MapCodec<C> codec) {
        StructureConditionType<C> conditionType = () -> codec;
        CONDITION_TYPES_BY_NAME.put(resourceLocation, conditionType);
        NAME_BY_CONDITION_TYPES.put(conditionType, resourceLocation);
        return conditionType;
    }

    private static <C extends StructureCondition> StructureConditionType<C> register(String id, MapCodec<C> codec) {
        return register(ResourceLocation.fromNamespaceAndPath("integrated_api", id), codec);
    }

    MapCodec<C> codec();
}
