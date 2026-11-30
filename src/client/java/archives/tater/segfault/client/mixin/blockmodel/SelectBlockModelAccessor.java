package archives.tater.segfault.client.mixin.blockmodel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.block.SelectBlockModel;

@Mixin(SelectBlockModel.class)
public interface SelectBlockModelAccessor<T> {
    @Accessor
    SelectBlockModel.ModelSelector<T> getModels();
}
