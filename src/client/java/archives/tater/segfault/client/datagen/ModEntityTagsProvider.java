package archives.tater.segfault.client.datagen;

import archives.tater.segfault.registry.SegfaultModEntityTags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityTypeIds;

import java.util.concurrent.CompletableFuture;

public class ModEntityTagsProvider extends FabricTagsProvider.EntityTypeTagsProvider {
    public ModEntityTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(SegfaultModEntityTags.STRUCT_CAN_SAVE)
                .add(EntityTypeIds.CUSHION)
                .add(EntityTypeIds.ARMOR_STAND)
                .add(EntityTypeIds.PAINTING)
                .add(EntityTypeIds.ITEM_FRAME)
                .add(EntityTypeIds.GLOW_ITEM_FRAME);
    }
}
