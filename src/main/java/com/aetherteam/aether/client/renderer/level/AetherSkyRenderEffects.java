// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/level/AetherSkyRenderEffects.java）
package com.aetherteam.aether.client.renderer.level;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.attachment.AetherTimeAttachment;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * 天境 I 自定义天空盒渲染器（26.1.2 CustomSkyboxRenderer）。
 * 完整还原天境天空圆盘、经典/绿色日出日落光晕、太阳、八相位月亮与昼夜渐隐透明度以及星空。
 */
public class AetherSkyRenderEffects implements CustomSkyboxRenderer, AutoCloseable {
    private static final Identifier SUN_SPRITE = Identifier.withDefaultNamespace("sun");

    private GpuBuffer topSkyBuffer;
    private GpuBuffer sunriseBuffer;
    private GpuBuffer sunBuffer;
    private GpuBuffer moonBuffer;
    private GpuBuffer starBuffer;
    private TextureAtlas celestialsAtlas;
    private int starIndexCount;

    private void ensureBuffers() {
        Minecraft minecraft = Minecraft.getInstance();
        TextureAtlas atlas = minecraft.getAtlasManager().getAtlasOrThrow(AtlasIds.CELESTIALS);
        if (this.celestialsAtlas != atlas) {
            this.close();
            this.celestialsAtlas = atlas;
        }
        if (this.topSkyBuffer == null || this.topSkyBuffer.isClosed()) {
            this.topSkyBuffer = buildSkyDiscBuffer(16.0F);
        }
        if (this.sunriseBuffer == null || this.sunriseBuffer.isClosed()) {
            this.sunriseBuffer = buildSunriseFan();
        }
        if (this.sunBuffer == null || this.sunBuffer.isClosed()) {
            this.sunBuffer = buildCelestialQuad("Aether sun quad", this.celestialsAtlas.getSprite(SUN_SPRITE));
        }
        if (this.moonBuffer == null || this.moonBuffer.isClosed()) {
            this.moonBuffer = buildMoonPhases(this.celestialsAtlas);
        }
        if (this.starBuffer == null || this.starBuffer.isClosed()) {
            this.starBuffer = this.buildStars();
        }
    }

    private static GpuBuffer buildSkyDiscBuffer(float yy) {
        try (ByteBufferBuilder builder = ByteBufferBuilder.exactlySized(10 * DefaultVertexFormat.POSITION.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(builder, VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
            float x = Math.signum(yy) * 512.0F;
            bufferBuilder.addVertex(0.0F, yy, 0.0F);
            for (int i = -180; i <= 180; i += 45) {
                bufferBuilder.addVertex(x * Mth.cos(i * Mth.DEG_TO_RAD), yy, 512.0F * Mth.sin(i * Mth.DEG_TO_RAD));
            }
            try (MeshData meshData = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "Aether top sky buffer", GpuBuffer.USAGE_VERTEX, meshData.vertexBuffer());
            }
        }
    }

    private static GpuBuffer buildSunriseFan() {
        int vtxSize = DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(18 * vtxSize)) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
            int centerColor = ARGB.white(1.0F);
            int ringColor = ARGB.white(0.0F);
            bufferBuilder.addVertex(0.0F, 100.0F, 0.0F).setColor(centerColor);
            for (int i = 0; i <= 16; i++) {
                float angle = i * Mth.TWO_PI / 16.0F;
                float sinAngle = Mth.sin(angle);
                float cosAngle = Mth.cos(angle);
                bufferBuilder.addVertex(sinAngle * 120.0F, cosAngle * 120.0F, -cosAngle * 40.0F).setColor(ringColor);
            }
            try (MeshData mesh = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "Aether sunrise fan", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer buildCelestialQuad(String name, TextureAtlasSprite sprite) {
        VertexFormat format = DefaultVertexFormat.POSITION_TEX;
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(4 * format.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, format);
            bufferBuilder.addVertex(-1.0F, 0.0F, -1.0F).setUv(sprite.getU0(), sprite.getV0());
            bufferBuilder.addVertex(1.0F, 0.0F, -1.0F).setUv(sprite.getU1(), sprite.getV0());
            bufferBuilder.addVertex(1.0F, 0.0F, 1.0F).setUv(sprite.getU1(), sprite.getV1());
            bufferBuilder.addVertex(-1.0F, 0.0F, 1.0F).setUv(sprite.getU0(), sprite.getV1());
            try (MeshData mesh = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> name, GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer buildMoonPhases(TextureAtlas atlas) {
        MoonPhase[] phases = MoonPhase.values();
        VertexFormat format = DefaultVertexFormat.POSITION_TEX;
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(phases.length * 4 * format.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, format);
            for (MoonPhase phase : phases) {
                TextureAtlasSprite sprite = atlas.getSprite(Identifier.withDefaultNamespace("moon/" + phase.getSerializedName()));
                bufferBuilder.addVertex(-1.0F, 0.0F, -1.0F).setUv(sprite.getU1(), sprite.getV1());
                bufferBuilder.addVertex(1.0F, 0.0F, -1.0F).setUv(sprite.getU0(), sprite.getV1());
                bufferBuilder.addVertex(1.0F, 0.0F, 1.0F).setUv(sprite.getU0(), sprite.getV0());
                bufferBuilder.addVertex(-1.0F, 0.0F, 1.0F).setUv(sprite.getU1(), sprite.getV0());
            }
            try (MeshData mesh = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "Aether moon phases", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            }
        }
    }

    private GpuBuffer buildStars() {
        RandomSource random = RandomSource.createThreadLocalInstance(10842L);
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION.getVertexSize() * 1500 * 4)) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
            for (int i = 0; i < 1500; i++) {
                float x = random.nextFloat() * 2.0F - 1.0F;
                float y = random.nextFloat() * 2.0F - 1.0F;
                float z = random.nextFloat() * 2.0F - 1.0F;
                float starSize = 0.15F + random.nextFloat() * 0.1F;
                float lengthSq = Mth.lengthSquared(x, y, z);
                if (!(lengthSq <= 0.010000001F) && !(lengthSq >= 1.0F)) {
                    Vector3f starCenter = new Vector3f(x, y, z).normalize(100.0F);
                    float zRot = (float) (random.nextDouble() * Math.PI * 2.0);
                    Matrix3f rotation = new Matrix3f().rotateTowards(new Vector3f(starCenter).negate(), new Vector3f(0.0F, 1.0F, 0.0F)).rotateZ(-zRot);
                    bufferBuilder.addVertex(new Vector3f(starSize, -starSize, 0.0F).mul(rotation).add(starCenter));
                    bufferBuilder.addVertex(new Vector3f(starSize, starSize, 0.0F).mul(rotation).add(starCenter));
                    bufferBuilder.addVertex(new Vector3f(-starSize, starSize, 0.0F).mul(rotation).add(starCenter));
                    bufferBuilder.addVertex(new Vector3f(-starSize, -starSize, 0.0F).mul(rotation).add(starCenter));
                }
            }
            try (MeshData mesh = bufferBuilder.buildOrThrow()) {
                this.starIndexCount = mesh.drawState().indexCount();
                return RenderSystem.getDevice().createBuffer(() -> "Aether stars buffer", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_INDEX, mesh.vertexBuffer());
            }
        }
    }

    @Override
    public boolean renderSky(LevelRenderState levelRenderState, SkyRenderState skyRenderState, Matrix4fc modelViewMatrix, Runnable setupFog) {
        setupFog.run();
        var camera = levelRenderState.cameraRenderState;
        if (camera.fogType == FogType.LAVA || camera.fogType == FogType.POWDER_SNOW) {
            return true;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getCameraEntity() instanceof LivingEntity entity
                && (entity.hasEffect(MobEffects.BLINDNESS) || entity.hasEffect(MobEffects.DARKNESS))) {
            return true;
        }
        ClientLevel level = minecraft.level;
        if (level == null) {
            return false;
        }

        this.ensureBuffers();
        GpuTextureView colorTexture = minecraft.getMainRenderTarget().getColorTextureView();
        GpuTextureView depthTexture = minecraft.getMainRenderTarget().getDepthTextureView();
        RenderSystem.AutoStorageIndexBuffer quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);

        // 1. 渲染天境天空圆盘
        Vector4f skyColor = ARGB.vector4fFromARGB32(skyRenderState.skyColor);
        GpuBufferSlice skyTransforms = RenderSystem.getDynamicUniforms()
                .writeTransform(new Matrix4f(modelViewMatrix), skyColor, new Vector3f(), new Matrix4f());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Aether sky disc", colorTexture, OptionalInt.empty(), depthTexture, OptionalDouble.empty())) {
            renderPass.setPipeline(RenderPipelines.SKY);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", skyTransforms);
            renderPass.setVertexBuffer(0, this.topSkyBuffer);
            renderPass.draw(0, 10);
        }

        // 2. 渲染日出/日落扇形光晕（保留经典暖色与绿色日落配置选项）
        float timeOfDay = skyRenderState.sunAngle / Mth.TWO_PI;
        Vector4f sunriseColor = computeSunriseColor(timeOfDay, AetherConfig.CLIENT.green_sunset.get());
        if (sunriseColor != null && sunriseColor.w > 0.001F) {
            PoseStack poseStack = new PoseStack();
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float angle = Mth.sin(skyRenderState.sunAngle) < 0.0F ? 180.0F : 0.0F;
            poseStack.mulPose(Axis.ZP.rotationDegrees(angle + 90.0F));
            Matrix4f mat = new Matrix4f(modelViewMatrix).mul(poseStack.last().pose()).scale(1.0F, 1.0F, sunriseColor.w);
            GpuBufferSlice sunriseTransforms = RenderSystem.getDynamicUniforms()
                    .writeTransform(mat, sunriseColor, new Vector3f(), new Matrix4f());
            try (RenderPass renderPass = RenderSystem.getDevice()
                    .createCommandEncoder()
                    .createRenderPass(() -> "Aether sunrise sunset", colorTexture, OptionalInt.empty(), depthTexture, OptionalDouble.empty())) {
                renderPass.setPipeline(RenderPipelines.SUNRISE_SUNSET);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", sunriseTransforms);
                renderPass.setVertexBuffer(0, this.sunriseBuffer);
                renderPass.draw(0, 18);
            }
        }

        // 3. 计算天境日月昼夜渐隐透明度与雨天衰减
        long dayTime = level.getOverworldClockTime() % (long) AetherTimeAttachment.getTicksPerDay();
        float sunOpacity;
        float moonOpacity;
        float mult = AetherTimeAttachment.getTicksPerDayMultiplier();
        if (dayTime > 23800L * mult) {
            dayTime -= (long) (23800L * mult);
            sunOpacity = Math.min(dayTime * 0.00167F, 1.0F);
            moonOpacity = Math.max(1.0F - dayTime * 0.00167F, 0.0F);
        } else if (dayTime > 12800L * mult) {
            dayTime -= (long) (12800L * mult);
            sunOpacity = Math.max(1.0F - dayTime * 0.00167F, 0.0F);
            moonOpacity = Math.min(dayTime * 0.00167F, 1.0F);
        } else {
            sunOpacity = 1.0F;
            moonOpacity = 0.0F;
        }
        float rainBrightness = skyRenderState.rainBrightness;
        sunOpacity = Mth.clamp(sunOpacity * rainBrightness, 0.0F, 1.0F);
        moonOpacity = Mth.clamp(moonOpacity * rainBrightness, 0.0F, 1.0F);

        GpuBuffer quadIndexBuffer = quadIndices.getBuffer(6);

        // 4. 渲染太阳
        if (sunOpacity > 0.001F) {
            PoseStack sunPose = new PoseStack();
            sunPose.mulPose(Axis.YP.rotationDegrees(-90.0F));
            sunPose.mulPose(Axis.XP.rotation(skyRenderState.sunAngle));
            Matrix4f mat = new Matrix4f(modelViewMatrix).mul(sunPose.last().pose()).translate(0.0F, 100.0F, 0.0F).scale(30.0F, 1.0F, 30.0F);
            GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
                    .writeTransform(mat, new Vector4f(1.0F, 1.0F, 1.0F, sunOpacity), new Vector3f(), new Matrix4f());
            try (RenderPass renderPass = RenderSystem.getDevice()
                    .createCommandEncoder()
                    .createRenderPass(() -> "Aether sun", colorTexture, OptionalInt.empty(), depthTexture, OptionalDouble.empty())) {
                renderPass.setPipeline(RenderPipelines.CELESTIAL);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", transforms);
                renderPass.bindTexture("Sampler0", this.celestialsAtlas.getTextureView(), this.celestialsAtlas.getSampler());
                renderPass.setVertexBuffer(0, this.sunBuffer);
                renderPass.setIndexBuffer(quadIndexBuffer, quadIndices.type());
                renderPass.drawIndexed(0, 0, 6, 1);
            }
        }

        // 5. 渲染月亮（含八相位月相）
        if (moonOpacity > 0.001F) {
            PoseStack moonPose = new PoseStack();
            moonPose.mulPose(Axis.YP.rotationDegrees(-90.0F));
            moonPose.mulPose(Axis.XP.rotation(skyRenderState.moonAngle));
            Matrix4f mat = new Matrix4f(modelViewMatrix).mul(moonPose.last().pose()).translate(0.0F, 100.0F, 0.0F).scale(20.0F, 1.0F, 20.0F);
            GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
                    .writeTransform(mat, new Vector4f(1.0F, 1.0F, 1.0F, moonOpacity), new Vector3f(), new Matrix4f());
            int baseVertex = skyRenderState.moonPhase.index() * 4;
            try (RenderPass renderPass = RenderSystem.getDevice()
                    .createCommandEncoder()
                    .createRenderPass(() -> "Aether moon", colorTexture, OptionalInt.empty(), depthTexture, OptionalDouble.empty())) {
                renderPass.setPipeline(RenderPipelines.CELESTIAL);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", transforms);
                renderPass.bindTexture("Sampler0", this.celestialsAtlas.getTextureView(), this.celestialsAtlas.getSampler());
                renderPass.setVertexBuffer(0, this.moonBuffer);
                renderPass.setIndexBuffer(quadIndexBuffer, quadIndices.type());
                renderPass.drawIndexed(baseVertex, 0, 6, 1);
            }
        }

        // 6. 渲染星空
        float starBrightness = skyRenderState.starBrightness * rainBrightness;
        if (starBrightness > 0.001F && this.starIndexCount > 0) {
            PoseStack starPose = new PoseStack();
            starPose.mulPose(Axis.YP.rotationDegrees(-90.0F));
            starPose.mulPose(Axis.XP.rotation(skyRenderState.starAngle));
            Matrix4f mat = new Matrix4f(modelViewMatrix).mul(starPose.last().pose());
            GpuBuffer starIndexBuffer = quadIndices.getBuffer(this.starIndexCount);
            GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
                    .writeTransform(mat, new Vector4f(starBrightness, starBrightness, starBrightness, starBrightness), new Vector3f(), new Matrix4f());
            try (RenderPass renderPass = RenderSystem.getDevice()
                    .createCommandEncoder()
                    .createRenderPass(() -> "Aether stars", colorTexture, OptionalInt.empty(), depthTexture, OptionalDouble.empty())) {
                renderPass.setPipeline(RenderPipelines.STARS);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", transforms);
                renderPass.setVertexBuffer(0, this.starBuffer);
                renderPass.setIndexBuffer(starIndexBuffer, quadIndices.type());
                renderPass.drawIndexed(0, 0, this.starIndexCount, 1);
            }
        }

        return true;
    }

    private static Vector4f computeSunriseColor(float timeOfDay, boolean greenSunset) {
        float f1 = Mth.cos(timeOfDay * Mth.TWO_PI);
        if (f1 < -0.4F || f1 > 0.4F) {
            return null;
        }
        float f3 = f1 / 0.4F * 0.5F + 0.5F;
        float f4 = 1.0F - (1.0F - Mth.sin(f3 * Mth.PI)) * 0.99F;
        f4 *= f4;
        if (greenSunset) {
            return new Vector4f(f3 * 0.5F, f3 * f3 * 0.3F + 0.3F, f3 * f3 * 0.5F + 0.3F, f4);
        }
        return new Vector4f(f3 * 0.3F + 0.65F, f3 * f3 * 0.7F + 0.25F, f3 * f3 * 0.0F + 0.4F, f4);
    }

    @Override
    public void close() {
        closeQuietly(this.topSkyBuffer);
        closeQuietly(this.sunriseBuffer);
        closeQuietly(this.sunBuffer);
        closeQuietly(this.moonBuffer);
        closeQuietly(this.starBuffer);
        this.topSkyBuffer = null;
        this.sunriseBuffer = null;
        this.sunBuffer = null;
        this.moonBuffer = null;
        this.starBuffer = null;
    }

    private static void closeQuietly(GpuBuffer buffer) {
        if (buffer != null && !buffer.isClosed()) {
            buffer.close();
        }
    }
}
