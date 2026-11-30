package archives.tater.segfault.client.mixin.blockmodel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.block.BlockModelSet;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

@Mixin(BlockModelSet.class)
public interface BlockModelSetAccessor {
    @Accessor
    Map<BlockState, BlockModel> getBlockModelByStateCache();
}
