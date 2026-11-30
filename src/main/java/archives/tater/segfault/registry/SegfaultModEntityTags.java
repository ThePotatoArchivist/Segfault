package archives.tater.segfault.registry;

import archives.tater.segfault.Segfault;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public interface SegfaultModEntityTags {
    TagKey<EntityType<?>> STRUCT_CAN_SAVE = create("struct_can_save");

    private static TagKey<EntityType<?>> create(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, Segfault.id(path));
    }
}
