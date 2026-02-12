package primalcat.integrated_api.world.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import primalcat.integrated_api.utils.PlatformHooks;
import primalcat.integrated_api.world.structures.conditions.StructureContext;

public class ModLoadedCondition extends StructureCondition {
    public static final MapCodec<ModLoadedCondition> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(Codec.STRING.fieldOf("modid").forGetter((conditon) -> conditon.modId)).apply(builder, ModLoadedCondition::new));
    private final String modId;

    public ModLoadedCondition(String modId) {
        this.modId = modId;
    }

    public StructureConditionType<?> type() {
        return StructureConditionType.MOD_LOADED;
    }

    public boolean passes(StructureContext ctx) {
        return PlatformHooks.isModLoaded(this.modId);
    }
}

