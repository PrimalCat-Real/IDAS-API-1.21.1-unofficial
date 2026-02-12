package primalcat.integrated_api.world.forge;

import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import primalcat.integrated_api.modinit.IABiomeModifiers;

public record AdditionsTemperatureModifier(HolderSet<Biome> biomes, Holder<PlacedFeature> feature, GenerationStep.Decoration step, TEMPERATURE_RANGE temperatureRange) implements BiomeModifier {
    public static MapCodec<AdditionsTemperatureModifier> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(AdditionsTemperatureModifier::biomes), PlacedFeature.CODEC.fieldOf("feature").forGetter(AdditionsTemperatureModifier::feature), Decoration.CODEC.fieldOf("step").forGetter(AdditionsTemperatureModifier::step), StringRepresentable.fromEnum(TEMPERATURE_RANGE::values).fieldOf("biome_temperature_allowed").stable().forGetter(AdditionsTemperatureModifier::temperatureRange)).apply(builder, AdditionsTemperatureModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD && this.biomes.contains(biome)) {
            Biome rawBiome = biome.value();
            String biomeNamespace = biome.unwrapKey().map(ResourceKey::location).map(loc -> loc.getNamespace()).orElse("");
            String biomePath = biome.unwrapKey().map(ResourceKey::location).map(loc -> loc.getPath()).orElse("");
            float temperature = rawBiome.getBaseTemperature();
            switch (this.temperatureRange) {
                case WARM:
                    if (this.nameMatch(biomePath, "hot", "tropic", "warm") && !this.nameMatch(biomePath, "lukewarm") || !this.nameExactMatch(biomeNamespace, "minecraft") && temperature >= 1.5F) {
                        builder.getGenerationSettings().addFeature(this.step, this.feature);
                    }
                    break;
                case LUKEWARM:
                    if (this.nameMatch(biomePath, "lukewarm") || !this.nameExactMatch(biomeNamespace, "minecraft") && temperature >= 0.9F && temperature < 1.5F) {
                        builder.getGenerationSettings().addFeature(this.step, this.feature);
                    }
                    break;
                case NEUTRAL:
                    if (!this.nameMatch(biomePath, "hot", "tropic", "warm", "cold", "chilly", "frozen", "snow", "ice", "frost") || !this.nameExactMatch(biomeNamespace, "minecraft") && temperature >= 0.5F && temperature < 0.9F) {
                        builder.getGenerationSettings().addFeature(this.step, this.feature);
                    }
                    break;
                case COLD:
                    if (this.nameMatch(biomePath, "cold", "chilly") || !this.nameExactMatch(biomeNamespace, "minecraft") && temperature >= 0.0F && temperature < 0.5F) {
                        builder.getGenerationSettings().addFeature(this.step, this.feature);
                    }
                    break;
                case FROZEN:
                    if (this.nameMatch(biomePath, "frozen", "snow", "ice", "frost") || !this.nameExactMatch(biomeNamespace, "minecraft") && temperature < 0.0F) {
                        builder.getGenerationSettings().addFeature(this.step, this.feature);
                    }
            }
        }
    }

    private boolean nameMatch(String biomeName, String... targetMatch) {
        Stream<String> stream = Arrays.stream(targetMatch);
        Objects.requireNonNull(biomeName);
        return stream.anyMatch(biomeName::contains);
    }

    private boolean nameExactMatch(String biomeName, String... targetMatch) {
        return Arrays.asList(targetMatch).contains(biomeName);
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return IABiomeModifiers.ADDITIONS_TEMPERATURE_MODIFIER.get();
    }

    public enum TEMPERATURE_RANGE implements StringRepresentable {
        WARM("WARM"),
        LUKEWARM("LUKEWARM"),
        NEUTRAL("NEUTRAL"),
        COLD("COLD"),
        FROZEN("FROZEN");

        private final String name;
        private static final Map<String, TEMPERATURE_RANGE> BY_NAME = Util.make(Maps.newHashMap(), (hashMap) -> {
            TEMPERATURE_RANGE[] var1 = values();

            for(TEMPERATURE_RANGE type : var1) {
                hashMap.put(type.name, type);
            }

        });

        TEMPERATURE_RANGE(String name) {
            this.name = name;
        }

        public static TEMPERATURE_RANGE byName(String name) {
            return BY_NAME.get(name.toUpperCase(Locale.ROOT));
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
