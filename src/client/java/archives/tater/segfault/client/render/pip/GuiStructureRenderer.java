package archives.tater.segfault.client.render.pip;

import archives.tater.segfault.Segfault;
import archives.tater.segfault.client.BoundedBlockAndTintGetter;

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
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import org.jspecify.annotations.Nullable;

import java.util.List;

public class GuiStructureRenderer extends PictureInPictureRenderer<GuiStructureRenderer.State> {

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

        submitNodeCollector.submitBlockModel(poseStack, ChunkSectionLayerHelper::getMovingBlockRenderType, true, List.of(), renderState.structure.mesh, new int[]{}, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
    }

    @Override
    protected String getTextureLabel() {
        return Segfault.MOD_ID + ":structure";
    }

    public static StructureMesh bakeMesh(BlockStateModelSet models, BlockAndTintGetter level, BoundingBox box) {
        var mesh = mutableMesh;
        mesh.clear();
        var modelBlockRenderer = Renderer.get().altModelBlockRenderer(true, true, BlockColors.createDefault());
        var emitter = mesh.emitter();
        var boundedBlockGetter = new BoundedBlockAndTintGetter(level, box);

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
                    var model = models.get(state);
                    modelBlockRenderer.tesselateBlock(emitter, x, y, z, boundedBlockGetter, pos, state, model, state.getSeed(pos));
                }
            }
        }

        return new StructureMesh(mesh.immutableCopy(), xSpan, ySpan, zSpan);
    }

    public record StructureMesh(Mesh mesh, int sizeX, int sizeY, int sizeZ) {}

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
