package archives.tater.segfault.client;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import org.jspecify.annotations.Nullable;

public record BoundedBlockAndTintGetter(BlockAndTintGetter getter, BoundingBox box) implements BlockAndTintGetter {

    @Override
    public int getHeight() {
        return getter.getHeight();
    }

    @Override
    public int getMinY() {
        return getter.getMinY();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
        return box.isInside(pos) ? getter.getBlockEntity(pos) : null;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return box.isInside(pos) ? getter.getBlockState(pos) : Blocks.AIR.defaultBlockState();
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return box.isInside(pos) ? getter.getFluidState(pos) : Fluids.EMPTY.defaultFluidState();
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return getter.getLightEngine();
    }

    @Override
    public CardinalLighting cardinalLighting() {
        return getter.cardinalLighting();
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver color) {
        return box.isInside(pos) ? getter.getBlockTint(pos, color) : -1;
    }
}
