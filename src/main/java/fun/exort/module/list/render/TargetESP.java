package fun.exort.module.list.render;

import com.mojang.blaze3d.systems.RenderSystem;
import fun.exort.ExortWare;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;
import fun.exort.module.settings.BooleanSetting;
import fun.exort.module.settings.ModeSetting;
import fun.exort.module.settings.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

@ModuleInformation(moduleName = "TargetESP", moduleCategory = ModuleCategory.VISUALS)
public class TargetESP extends Module {

    private static final Identifier RING_1 = Identifier.of("exortware", "textures/esp/target_ring_1.png");
    private static final Identifier RING_2 = Identifier.of("exortware", "textures/esp/target_ring_2.png");

    public final ModeSetting mode = new ModeSetting("Mode", this, "Cube", "Ring 1", "Ring 2", "Cube");

    public final BooleanSetting players = new BooleanSetting("Players", this, true);
    public final BooleanSetting monsters = new BooleanSetting("Monsters", this, false);
    public final BooleanSetting animals = new BooleanSetting("Animals", this, false);
    public final BooleanSetting invisibles = new BooleanSetting("Invisible", this, false);

    // Настройки куба (видны только в режиме Cube)
    public final NumberSetting cubeSize = new NumberSetting("Cube Size", this, 0.12, 0.05, 0.5, 0.01);
    public final NumberSetting cubeCount = new NumberSetting("Cube Count", this, 20, 8, 30, 1);
    public final NumberSetting rotationSpeed = new NumberSetting("Rotation Speed", this, 4.0, 0.5, 15.0, 0.5);
    public final NumberSetting orbitSpeed = new NumberSetting("Orbit Speed", this, 1.0, 0.2, 3.0, 0.1);

    // Настройки колец (видны только в режимах Ring 1 / Ring 2)
    public final NumberSetting ringSize = new NumberSetting("Ring Size", this, 1.5, 0.5, 5.0, 0.1);
    public final NumberSetting ringSpeed = new NumberSetting("Ring Speed", this, 2.0, 0.5, 10.0, 0.5);

    public final NumberSetting targetRange = new NumberSetting("Range", this, 6.0, 1.0, 12.0, 0.5);
    public final NumberSetting fov = new NumberSetting("FOV", this, 30.0, 10.0, 90.0, 1.0);

    private LivingEntity currentTarget = null;
    private float rotationY = 0.0f;
    private float rotationX = 0.0f;
    private float ringAngle = 0.0f;
    private float ringAngle2 = 0.0f;

    public TargetESP() {
        ExortWare.getInstance().getEventBus().register(this);
        addSetting(mode);
        addSetting(players);
        addSetting(monsters);
        addSetting(animals);
        addSetting(invisibles);
        addSetting(cubeSize);
        addSetting(cubeCount);
        addSetting(rotationSpeed);
        addSetting(orbitSpeed);
        addSetting(ringSize);
        addSetting(ringSpeed);
        addSetting(targetRange);
        addSetting(fov);

        // Видимость настроек в зависимости от режима
        updateSettingVisibility();
    }

    private void updateSettingVisibility() {
        String m = mode.getValue();
        boolean isCube = m.equals("Cube");
        boolean isRing = m.equals("Ring 1") || m.equals("Ring 2");

        cubeSize.setVisible(isCube);
        cubeCount.setVisible(isCube);
        rotationSpeed.setVisible(isCube);
        orbitSpeed.setVisible(isCube);

        ringSize.setVisible(isRing);
        ringSpeed.setVisible(isRing);
    }

    @Override
    public void onEnable() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(this::onWorldRender);
    }

    @Override
    public void onDisable() {
        currentTarget = null;
    }

    private void onWorldRender(WorldRenderContext context) {
        if (!isEnabled()) return;
        if (mc.world == null || mc.player == null) return;

        updateSettingVisibility();

        currentTarget = findTarget();
        if (currentTarget == null) return;

        rotationY += (float) rotationSpeed.getValue();
        rotationX += (float) rotationSpeed.getValue() * 0.375f;
        ringAngle += (float) ringSpeed.getValue();
        ringAngle2 -= (float) ringSpeed.getValue(); // В другую сторону!

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        float partialTicks = context.tickCounter().getTickDelta(false);
        Vec3d targetPos = getLerpedPos(currentTarget, partialTicks);
        Vec3d cameraPos = context.camera().getPos();

        String selectedMode = mode.getValue();

        if (selectedMode.equals("Cube")) {
            renderCube(matrices, targetPos, cameraPos, partialTicks);
        } else if (selectedMode.equals("Ring 1")) {
            renderRing(matrices, targetPos, cameraPos, partialTicks, RING_1, ringAngle);
        } else if (selectedMode.equals("Ring 2")) {
            renderRing(matrices, targetPos, cameraPos, partialTicks, RING_2, ringAngle2);
        }
    }

    private void renderCube(MatrixStack matrices, Vec3d targetPos, Vec3d cameraPos, float partialTicks) {
        matrices.push();
        matrices.translate(targetPos.x - cameraPos.x, targetPos.y - cameraPos.y, targetPos.z - cameraPos.z);

        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();

        float time = (mc.player.age + partialTicks) * 0.15f;
        float entityHeight = currentTarget.getHeight();
        float entityWidth = currentTarget.getWidth();
        float halfWidth = entityWidth * 0.5f;

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        int count = (int) cubeCount.getValue();
        float size = (float) cubeSize.getValue();
        float orbitSpeedVal = (float) orbitSpeed.getValue();

        int r = 0, g = 180, b = 255;

        for (int i = 0; i < count; i++) {
            float seed1 = (float) Math.sin(i * 1.7f + 0.3f) * 0.5f + 0.5f;
            float seed2 = (float) Math.cos(i * 2.3f + 0.7f) * 0.5f + 0.5f;
            float seed3 = (float) Math.sin(i * 3.1f + 1.1f) * 0.5f + 0.5f;

            float angleOffset = i * (360f / count) + seed1 * 12f;
            float angle = (time + mc.player.age) * orbitSpeedVal + angleOffset;
            float orbitRadius = halfWidth + 0.25f + seed3 * 0.15f;

            float x = orbitRadius * (float) Math.cos(Math.toRadians(angle));
            float z = orbitRadius * (float) Math.sin(Math.toRadians(angle));
            float bobbing = (float) Math.sin(time * 0.05f + i * 0.3f) * 0.1f;
            float y = seed2 * entityHeight * 1.05f + bobbing;

            addCube(buffer, matrices, x, y, z, size, r, g, b, rotationY, rotationX);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        matrices.pop();
    }

    private void renderRing(MatrixStack matrices, Vec3d targetPos, Vec3d cameraPos, float partialTicks, Identifier texture, float angle) {
        matrices.push();
        matrices.translate(targetPos.x - cameraPos.x, targetPos.y - cameraPos.y + currentTarget.getHeight() / 2.0, targetPos.z - cameraPos.z);

        // Billboard: лицом к камере
        Camera camera = mc.gameRenderer.getCamera();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));

        // Вращаем само кольцо
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));

        float size = (float) ringSize.getValue();

        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest(); // 🔥 Всегда поверх монстра!

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        Matrix4f m = matrices.peek().getPositionMatrix();

        buffer.vertex(m, -size, -size, 0).texture(0, 0).color(255, 255, 255, 200);
        buffer.vertex(m, size, -size, 0).texture(1, 0).color(255, 255, 255, 200);
        buffer.vertex(m, size, size, 0).texture(1, 1).color(255, 255, 255, 200);
        buffer.vertex(m, -size, size, 0).texture(0, 1).color(255, 255, 255, 200);

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        matrices.pop();
    }

    private void addCube(BufferBuilder buffer, MatrixStack matrices, float x, float y, float z,
                         float size, int r, int g, int b, float rotY, float rotX) {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(new Quaternionf().rotationY((float) Math.toRadians(rotY)));
        matrices.multiply(new Quaternionf().rotationX((float) Math.toRadians(rotX)));

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float s = size / 2f;
        int a = 255;

        addQuad(buffer, matrix, -s, -s, s, s, -s, s, s, s, s, -s, s, s, r, g, b, a);
        addQuad(buffer, matrix, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, -s, (int)(r*0.9), (int)(g*0.9), (int)(b*0.9), a);
        addQuad(buffer, matrix, -s, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, (int)(r*0.8), (int)(g*0.8), (int)(b*0.8), a);
        addQuad(buffer, matrix, s, -s, -s, s, s, -s, s, s, s, s, -s, s, (int)(r*0.8), (int)(g*0.8), (int)(b*0.8), a);
        addQuad(buffer, matrix, -s, s, -s, -s, s, s, s, s, s, s, s, -s, (int)Math.min(255, r*1.1), (int)Math.min(255, g*1.1), (int)Math.min(255, b*1.1), a);
        addQuad(buffer, matrix, -s, -s, -s, s, -s, -s, s, -s, s, -s, -s, s, (int)(r*0.7), (int)(g*0.7), (int)(b*0.7), a);

        matrices.pop();
    }

    private void addQuad(BufferBuilder buffer, Matrix4f matrix,
                         float x1, float y1, float z1, float x2, float y2, float z2,
                         float x3, float y3, float z3, float x4, float y4, float z4,
                         int r, int g, int b, int a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
        buffer.vertex(matrix, x3, y3, z3).color(r, g, b, a);

        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x3, y3, z3).color(r, g, b, a);
        buffer.vertex(matrix, x4, y4, z4).color(r, g, b, a);
    }

    private LivingEntity findTarget() {
        LivingEntity best = null;
        double bestDist = targetRange.getValue();

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity le)) continue;
            if (le == mc.player) continue;
            if (le.isDead()) continue;
            if (le.getHealth() <= 0) continue;
            if (le.isInvisible() && !invisibles.getValue()) continue;

            boolean isValid = false;
            if (le instanceof PlayerEntity && players.getValue()) isValid = true;
            if (le instanceof Monster && monsters.getValue()) isValid = true;
            if (le instanceof AnimalEntity && animals.getValue()) isValid = true;
            if (!isValid) continue;

            double dist = mc.player.distanceTo(le);
            if (dist < bestDist && isLookingAt(le)) {
                bestDist = dist;
                best = le;
            }
        }
        return best;
    }

    private boolean isLookingAt(Entity entity) {
        Vec3d eyes = mc.player.getEyePos();
        Vec3d lookVec = mc.player.getRotationVec(1.0f);
        Vec3d targetVec = entity.getBoundingBox().getCenter().subtract(eyes);
        targetVec = targetVec.normalize();
        double dot = lookVec.dotProduct(targetVec);
        double fovRad = Math.toRadians(fov.getValue());
        return dot > Math.cos(fovRad / 2.0);
    }

    private Vec3d getLerpedPos(LivingEntity entity, float partialTicks) {
        double x = entity.prevX + (entity.getX() - entity.prevX) * partialTicks;
        double y = entity.prevY + (entity.getY() - entity.prevY) * partialTicks;
        double z = entity.prevZ + (entity.getZ() - entity.prevZ) * partialTicks;
        return new Vec3d(x, y, z);
    }
}