package primalcat.integrated_api.world.structures.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import primalcat.integrated_api.world.structures.action.StructureAction;
import primalcat.integrated_api.world.structures.action.StructureActionType;
import primalcat.integrated_api.world.structures.conditions.StructureCondition;
import primalcat.integrated_api.world.structures.conditions.StructureConditionType;
import primalcat.integrated_api.world.structures.conditions.StructureContext;
import primalcat.integrated_api.world.structures.pieces.assembler.PieceEntry;
import primalcat.integrated_api.world.structures.targetselector.StructureTargetSelector;
import primalcat.integrated_api.world.structures.targetselector.StructureTargetSelectorType;

public class StructureModifier {
    public static final Codec<StructureModifier> CODEC = RecordCodecBuilder.create((builder) -> builder.group(
            StructureConditionType.CONDITION_CODEC.fieldOf("condition").forGetter((modifier) -> modifier.condition),
            StructureActionType.ACTION_CODEC.listOf().fieldOf("actions").forGetter((modifier) -> modifier.actions),
            StructureTargetSelectorType.TARGET_SELECTOR_CODEC.fieldOf("target_selector").forGetter((modifier) -> modifier.targetSelector)
    ).apply(builder, StructureModifier::new));

    private final StructureCondition condition;
    private final List<StructureAction> actions;
    private final StructureTargetSelector targetSelector;

    public StructureModifier(StructureCondition condition, List<StructureAction> actions, StructureTargetSelector targetSelector) {
        this.condition = condition;
        this.actions = actions;
        this.targetSelector = targetSelector;
    }

    public boolean apply(StructureContext structureContext) {
        if (!this.condition.passes(structureContext)) {
            return false;
        } else {
            for (PieceEntry target : this.targetSelector.apply(structureContext)) {
                this.actions.forEach((action) -> action.apply(structureContext, target));
            }

            return true;
        }
    }
}
