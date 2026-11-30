package archives.tater.segfault.mixin;

import archives.tater.segfault.menu.StructDesignerMenu;
import archives.tater.segfault.registry.SegfaultModEntityTags;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.function.Predicate;

@Mixin(StructureTemplate.class)
public class StructureTemplateMixin {
    @ModifyArg(
            method = "fillEntityList",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"),
            index = 2
    )
    private Predicate<Entity> captureStructEntitiesOnly(Predicate<Entity> par3) {
        if (!StructDesignerMenu.STRUCT_ENTITIES_SCOPE.isBound()) return par3;
        return par3.and(entity -> entity.is(SegfaultModEntityTags.STRUCT_CAN_SAVE));
    }
}
