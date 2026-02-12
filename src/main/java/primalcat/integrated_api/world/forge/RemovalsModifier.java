package primalcat.integrated_api.world.forge;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import primalcat.integrated_api.modinit.IABiomeModifiers;

public record RemovalsModifier(HolderSet<Biome> biomes, Holder<PlacedFeature> feature, GenerationStep.Decoration step) implements BiomeModifier {
    public static MapCodec<RemovalsModifier> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(RemovalsModifier::biomes), PlacedFeature.CODEC.fieldOf("feature").forGetter(RemovalsModifier::feature), Decoration.CODEC.fieldOf("step").forGetter(RemovalsModifier::step)).apply(builder, RemovalsModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.REMOVE && this.biomes.contains(biome)) {
            builder.getGenerationSettings().getFeatures(this.step).remove(this.feature);
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return IABiomeModifiers.REMOVALS_MODIFIER.get();
    }
}
