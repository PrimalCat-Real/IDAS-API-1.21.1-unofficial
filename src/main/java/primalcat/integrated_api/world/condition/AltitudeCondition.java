package primalcat.integrated_api.world.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import primalcat.integrated_api.world.structures.conditions.StructureContext;

public class AltitudeCondition extends StructureCondition {
    public static final MapCodec<AltitudeCondition> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(Codec.DOUBLE.optionalFieldOf("bottom_cutoff_y").forGetter((conditon) -> conditon.bottomCutoffY), Codec.DOUBLE.optionalFieldOf("top_cutoff_y").forGetter((conditon) -> conditon.topCutoffY)).apply(builder, AltitudeCondition::new));
    private Optional<Double> bottomCutoffY;
    private Optional<Double> topCutoffY;

    public AltitudeCondition(Optional<Double> bottomCutoffY, Optional<Double> topCutoffY) {
        this.bottomCutoffY = bottomCutoffY;
        this.topCutoffY = topCutoffY;
    }

    public StructureConditionType<?> type() {
        return StructureConditionType.ALTITUDE;
    }

    public boolean passes(StructureContext ctx) {
        if (this.bottomCutoffY.isPresent() && (double)ctx.pieceMinY() < (Double)this.bottomCutoffY.get()) {
            return false;
        } else {
            return !this.topCutoffY.isPresent() || !((double)ctx.pieceMaxY() > (Double)this.topCutoffY.get());
        }
    }
}
