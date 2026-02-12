package primalcat.integrated_api.world.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.level.block.Rotation;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.world.structures.conditions.StructureContext;

public class RotationCondition extends StructureCondition {
    public static final MapCodec<RotationCondition> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(Rotation.CODEC.listOf().fieldOf("rotations").forGetter((conditon) -> conditon.validRotations)).apply(builder, RotationCondition::new));
    private final List<Rotation> validRotations;

    public RotationCondition(List<Rotation> validRotations) {
        this.validRotations = validRotations;
    }

    public StructureConditionType<?> type() {
        return StructureConditionType.ROTATION;
    }

    public boolean passes(StructureContext ctx) {
        Rotation rotation = ctx.rotation();
        if (rotation == null) {
            IntegratedAPI.LOGGER.error("Missing required field 'rotation' for rotation condition!");
        }

        return rotation == null ? false : this.validRotations.contains(rotation);
    }
}

