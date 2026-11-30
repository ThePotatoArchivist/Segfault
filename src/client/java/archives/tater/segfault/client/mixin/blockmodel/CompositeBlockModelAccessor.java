package archives.tater.segfault.client.mixin.blockmodel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.CompositeBlockModel;

@Mixin(CompositeBlockModel.class)
public interface CompositeBlockModelAccessor {
    @Accessor
    BlockModel getCustom();
}
