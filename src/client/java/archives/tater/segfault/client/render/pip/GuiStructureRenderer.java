package archives.tater.segfault.client.render.pip;

import archives.tater.segfault.Segfault;
import archives.tater.segfault.client.BoundedBlockAndTintGetter;
import archives.tater.segfault.client.mixin.blockmodel.*;
import archives.tater.segfault.util.LazyDerived;

import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.renderer.v1.render.ChunkSectionLayerHelper;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelSet;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import com.google.common.collect.ImmutableList;
import org.jetbrains.annotations.Unmodifiable;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

import static net.minecraft.util.Util.toMap;

public class GuiStructureRenderer extends PictureInPictureRenderer<GuiStructureRenderer.State> {

    private static final LazyDerived<BlockModelSet, Map<BlockState, SpecialBlockModelWrapperAccessor<?>>> SPECIAL_MODELS = new LazyDerived<>(
            blockModelSet -> ((BlockModelSetAccessor) blockModelSet).getBlockModelByStateCache().entrySet().stream()
                    .<Map.Entry<BlockState, SpecialBlockModelWrapperAccessor<?>>>mapMulti((entry, yield) -> {
                        var specialModel = getSpecialModel(entry.getValue());
                        if (specialModel != null)
                            yield.accept(Map.entry(entry.getKey(), specialModel));
                    })
                    .collect(toMap())
    );

    private static final MutableMesh mutableMesh = Renderer.get().mutableMesh();

    private final Minecraft minecraft;

    public GuiStructureRenderer(PictureInPictureRendererRegistry.Context context) {
        this.minecraft = context.minecraft();
    }

    @Override
    public Class<State> getRenderStateClass() {
        return State.class;
    }

    @Override
    protected void renderToTexture(State renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        minecraft.gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);

        poseStack.translate(0, (renderState.y0 - renderState.y1) / renderState.scale / 2f, 0);
        poseStack.scale(-1, -1, 1);
        poseStack.rotate(Axis.XP.rotationDegrees(-renderState.xRot));
        poseStack.rotate(Axis.YP.rotationDegrees(-renderState.yRot));
        poseStack.translate(
                -renderState.structure.sizeX / 2f,
                -renderState.structure.sizeY / 2f,
                -renderState.structure.sizeZ / 2f
        );

        renderState.structure.submit(submitNodeCollector, poseStack);
    }

    @Override
    protected String getTextureLabel() {
        return Segfault.MOD_ID + ":structure";
    }

    public static StructureMesh bakeMesh(ModelManager modelManager, BlockAndTintGetter level, BoundingBox box) {
        var blockModels = modelManager.getBlockModelSet();
        var blockStateModels = modelManager.getBlockStateModelSet();

        var mesh = mutableMesh;
        mesh.clear();
        var modelBlockRenderer = Renderer.get().altModelBlockRenderer(true, true, BlockColors.createDefault());
        var emitter = mesh.emitter();
        var boundedBlockGetter = new BoundedBlockAndTintGetter(level, box);
        var specialModels = ImmutableList.<StructureMesh.Special>builder();

        var xSpan = box.getXSpan();
        var ySpan = box.getYSpan();
        var zSpan = box.getZSpan();
        var pos = new BlockPos.MutableBlockPos();
        for (var x = 0; x < xSpan; x++) {
            pos.setX(box.minX() + x);
            for (var y = 0; y < ySpan; y++) {
                pos.setY(box.minY() + y);
                for (var z = 0; z < zSpan; z++) {
                    pos.setZ(box.minZ() + z);

                    var state = level.getBlockState(pos);
                    if (state.isAir()) continue;
                    var model = blockStateModels.get(state);
                    modelBlockRenderer.tesselateBlock(emitter, x, y, z, boundedBlockGetter, pos, state, model, state.getSeed(pos));

                    var specialModel = SPECIAL_MODELS.apply(blockModels).get(state);
                    if (specialModel != null)
                        specialModels.add(new StructureMesh.Special(specialModel.getSpecialRenderer(), specialModel.getTransformation(), x, y, z));
                }
            }
        }

        return new StructureMesh(mesh.immutableCopy(), specialModels.build(), xSpan, ySpan, zSpan);
    }

    private static @Nullable SpecialBlockModelWrapperAccessor<?> getSpecialModel(@Nullable BlockModel model) {
        return switch (model) {
            case SpecialBlockModelWrapperAccessor<?> special -> special;
            case CompositeBlockModelAccessor composite -> getSpecialModel(composite.getCustom());
            case ConditionalBlockModelAccessor conditional -> getSpecialModel(conditional.getOnFalse());
            case SelectBlockModelAccessor<?> select -> getSpecialModel(select.getModels().get(null));
            case null, default -> null;
        };
    }

    public record StructureMesh(Mesh mesh, @Unmodifiable List<Special> specialModels, int sizeX, int sizeY, int sizeZ) {
        public void submit(SubmitNodeCollector submitNodeCollector, PoseStack poseStack) {
            submitNodeCollector.submitBlockModel(poseStack, ChunkSectionLayerHelper::getMovingBlockRenderType, true, List.of(), mesh, new int[]{}, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            for (var special : specialModels)
                special.submit(poseStack, submitNodeCollector);
        }

        public record Special(SpecialModelRenderer<?> renderer, Matrix4fc transformation, int posX, int posY, int posZ) {
            public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
                poseStack.pushPose();
                poseStack.translate(posX, posY, posZ);
                poseStack.mulPose(transformation);
                renderer.submit(null, poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, false, 0);
                poseStack.popPose();
            }
        }
    }

    public record State(
            StructureMesh structure,
            float yRot,
            float xRot,
            int x0,
            int y0,
            int x1,
            int y1,
            float scale,
            @Nullable ScreenRectangle scissorArea,
            @Nullable ScreenRectangle bounds
    ) implements PictureInPictureRenderState {
        public State(
                StructureMesh structure,
                float yRot,
                float xRot,
                int x0,
                int y0,
                int x1,
                int y1,
                float scale,
                @Nullable ScreenRectangle scissorArea
        ) {
            this(structure, yRot, xRot, x0, y0, x1, y1, scale, scissorArea, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea));
        }
    }
}
