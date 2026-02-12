package primalcat.integrated_api.modinit;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.templatesystem.PosRuleTestType;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTestType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.world.predicates.*;

public final class IAPredicates {
    public static final DeferredRegister<RuleTestType<?>> RULE_TEST =
            DeferredRegister.create(BuiltInRegistries.RULE_TEST, IntegratedAPI.MODID);
    public static final DeferredRegister<PosRuleTestType<?>> POS_RULE_TEST =
            DeferredRegister.create(BuiltInRegistries.POS_RULE_TEST, IntegratedAPI.MODID);

    public static final DeferredHolder<RuleTestType<?>, RuleTestType<MatterPhaseRuleTest>> MATTER_PHASE_RULE_TEST =
            RULE_TEST.register("matter_phase_rule_test", () -> () -> MatterPhaseRuleTest.CODEC);
    public static final DeferredHolder<PosRuleTestType<?>, PosRuleTestType<PieceOriginAxisAlignedLinearPosRuleTest>> PIECE_ORIGIN_AXIS_ALIGNED_LINEAR_POS_RULE_TEST =
            POS_RULE_TEST.register("piece_origin_axis_aligned_linear_pos_rule_test", () -> () -> PieceOriginAxisAlignedLinearPosRuleTest.CODEC);
    public static final DeferredHolder<PosRuleTestType<?>, PosRuleTestType<YValuePosRuleTest>> Y_VALUE_POS_RULE_TEST =
            POS_RULE_TEST.register("y_value_pos_rule_test", () -> () -> YValuePosRuleTest.CODEC);

    public static void register(IEventBus eventBus) {
        RULE_TEST.register(eventBus);
        POS_RULE_TEST.register(eventBus);
    }
}
