package primalcat.integrated_api.mixins.features;

import primalcat.integrated_api.modinit.IATags;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.GeodeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({GeodeFeature.class})
public class NoGeodesInStructuresMixin {
    @Inject(
            method = {"place(Lnet/minecraft/world/level/levelgen/feature/FeaturePlaceContext;)Z"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void integrated_api_noGeodes(FeaturePlaceContext<GeodeConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
        if (context.level() instanceof WorldGenRegion worldGenRegion) {
            Registry<Structure> configuredStructureFeatureRegistry = context.level().registryAccess().registryOrThrow(Registries.STRUCTURE);
            ServerLevel serverLevel = worldGenRegion.getLevel();
            StructureManager structureManager = serverLevel.structureManager();

            for(Holder<Structure> configuredStructureFeature : configuredStructureFeatureRegistry.getTagOrEmpty(IATags.NO_GEODES)) {
                if (structureManager.getStructureWithPieceAt(context.origin(), configuredStructureFeature.value()).isValid()) {
                    cir.setReturnValue(false);
                    return;
                }
            }
        }
    }
}
