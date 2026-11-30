package archives.tater.segfault.client.mixin.blockmodel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.block.model.SpecialBlockModelWrapper;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

import org.joml.Matrix4fc;

@Mixin(SpecialBlockModelWrapper.class)
public interface SpecialBlockModelWrapperAccessor<T> {
    @Accessor
    SpecialModelRenderer<T> getSpecialRenderer();

    @Accessor
    Matrix4fc getTransformation();
}
