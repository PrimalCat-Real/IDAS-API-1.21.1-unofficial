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

public record AdditionsModifier(HolderSet<Biome> biomes, Holder<PlacedFeature> feature, GenerationStep.Decoration step) implements BiomeModifier {
    public static MapCodec<AdditionsModifier> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(AdditionsModifier::biomes), PlacedFeature.CODEC.fieldOf("feature").forGetter(AdditionsModifier::feature), Decoration.CODEC.fieldOf("step").forGetter(AdditionsModifier::step)).apply(builder, AdditionsModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD && this.biomes.contains(biome)) {
            builder.getGenerationSettings().addFeature(this.step, this.feature);
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return IABiomeModifiers.ADDITIONS_MODIFIER.get();
    }
}

