package io.github.mmyddd.questponder.client;

import net.createmod.ponder.api.element.PonderOverlayElement;
import net.createmod.ponder.api.registration.StoryBoardEntry;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.element.TextWindowElement;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.util.List;

final class QuestPonderPlayer extends PonderUI {

    private int finishedTicks;
    private final PreviewClock clock = new PreviewClock();

    PonderUI fullscreen(StoryBoardEntry entry) {
        var screen = new QuestPonderPlayer(entry);
        screen.seekToTime(getActiveScene().getCurrentTime());
        return screen;
    }

    void seek(float fraction) {
        var scene = getActiveScene();
        int target = Math.round(scene.getTotalTime() * fraction);
        if (target < scene.getCurrentTime()) scene.begin();
        scene.seekToTime(target);
        clock.seek(scene.getCurrentTime());
        finishedTicks = 0;
    }

    QuestPonderPlayer(StoryBoardEntry entry) {
        super(PonderIndex.getSceneAccess().compile(List.of(entry)));
        minecraft = Minecraft.getInstance();
        font = minecraft.font;
    }

    void advance(boolean loop) {
        var scene = getActiveScene();
        clock.advance(scene.getWorld());
        if (loop && scene.isFinished() && scene.getCurrentTime() >= scene.getTotalTime() && ++finishedTicks >= 30) {
            scene.begin();
            finishedTicks = 0;
        }
        scene.tick();
    }

    void rotate(double dx, double dy) {
        var transform = getActiveScene().getTransform();
        transform.xRotation.startWithValue(Mth.clamp(transform.xRotation.getValue() - dy, -85, 85));
        transform.yRotation.startWithValue(transform.yRotation.getValue() + dx);
    }

    void preview(GuiGraphics gui, int x, int y, int w, int h, float pt, boolean captions) {
        clock.interpolate(pt);
        gui.flush();
        width = Math.max(400, Math.round(270f * w / h));
        height = Math.round((float) width * h / w);
        // Ponder uses its own depth range and projection. Keep both out of FTB's scrolling GUI.
        Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        var sorting = RenderSystem.getVertexSorting();
        int framebuffer = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        boolean clipped = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        int[] clip = new int[4];
        if (clipped) GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, clip);
        var model = RenderSystem.getModelViewStack();
        model.pushPose();
        try {
            RenderSystem.disableScissor();
            var target = PreviewBuffer.acquire(width * 2, height * 2);
            target.clear(Minecraft.ON_OSX);
            target.bindWrite(true);
            model.setIdentity();
            model.translate(0, 0, -11000);
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, width, height, 0, 1000, 21000),
                    VertexSorting.ORTHOGRAPHIC_Z);
            GuiGraphics local = new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());
            renderScene(local, -1, -1, 0, pt);
            var scene = getActiveScene();
            scene.forEachVisible(PonderOverlayElement.class, element -> {
                if (captions || !(element instanceof TextWindowElement)) element.render(scene, this, local, pt);
            });
            local.flush();
        } finally {
            model.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(projection, sorting);
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer);
            RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
            if (clipped) RenderSystem.enableScissor(clip[0], clip[1], clip[2], clip[3]);
            Lighting.setupFor3DItems();
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, PreviewBuffer.target.getColorTextureId());
        var matrix = gui.pose().last().pose();
        var buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.vertex(matrix, x, y + h, 0).uv(0, 0).endVertex();
        buffer.vertex(matrix, x + w, y + h, 0).uv(1, 0).endVertex();
        buffer.vertex(matrix, x + w, y, 0).uv(1, 1).endVertex();
        buffer.vertex(matrix, x, y, 0).uv(0, 1).endVertex();
        BufferUploader.drawWithShader(buffer.end());
    }

    @Mod.EventBusSubscriber(modid = "questponder", value = Dist.CLIENT)
    public static final class PreviewBuffer {

        private static TextureTarget target;

        private static TextureTarget acquire(int w, int h) {
            if (target == null) {
                target = new TextureTarget(w, h, true, Minecraft.ON_OSX);
                target.setClearColor(0.075f, 0.10f, 0.15f, 1);
            } else if (target.width != w || target.height != h) {
                target.resize(w, h, Minecraft.ON_OSX);
            }
            return target;
        }

        @SubscribeEvent
        public static void close(ScreenEvent.Closing event) {
            if (target == null) return;
            target.destroyBuffers();
            target = null;
        }
    }
}
