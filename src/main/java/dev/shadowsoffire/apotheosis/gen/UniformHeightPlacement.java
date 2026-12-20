package dev.shadowsoffire.apotheosis.gen;

import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/**
 * Similar to a vanilla {@code minecraft:height_range} with a {@code minecraft:uniform} provider, but doesn't log errors.
 * Instead, it returns an empty range if the min/max is invalid. This handles dimensions with min y = 0.
 */
public class UniformHeightPlacement extends PlacementModifier {

    public static final MapCodec<UniformHeightPlacement> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
        .group(
            VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(p -> p.minInclusive),
            VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(p -> p.maxInclusive))
        .apply(inst, UniformHeightPlacement::new));

    public static final PlacementModifierType<UniformHeightPlacement> TYPE = () -> CODEC;

    protected final VerticalAnchor minInclusive;
    protected final VerticalAnchor maxInclusive;

    public UniformHeightPlacement(VerticalAnchor minInclusive, VerticalAnchor maxInclusive) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext ctx, RandomSource rand, BlockPos pos) {
        int min = this.minInclusive.resolveY(ctx);
        int max = this.maxInclusive.resolveY(ctx);
        if (min > max) {
            return Stream.empty();
        }
        return Stream.of(pos.atY(Mth.randomBetweenInclusive(rand, min, max)));
    }

    @Override
    public PlacementModifierType<?> type() {
        return TYPE;
    }

}
