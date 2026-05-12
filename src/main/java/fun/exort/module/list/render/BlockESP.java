package fun.exort.module.list.render;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import fun.exort.ExortWare;
import fun.exort.event.list.EventUpdate;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;
import fun.exort.module.settings.BooleanSetting;
import fun.exort.module.settings.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

@ModuleInformation(moduleName = "BlockESP", moduleCategory = ModuleCategory.VISUALS)
public class BlockESP extends Module {
    private final List<BlockPos> blocks = new ArrayList<>();
    private int timer = 0;

    // Настройки вверху
    public final NumberSetting radius = new NumberSetting("Radius", this, 20, 5, 50, 1);
    public final NumberSetting updateDelay = new NumberSetting("Update Delay", this, 40, 10, 100, 5);

    // Нужные блоки
    public final BooleanSetting diamond = new BooleanSetting("Diamond", this, true);
    public final BooleanSetting deepslateDiamond = new BooleanSetting("Deepslate Diamond", this, true);
    public final BooleanSetting gold = new BooleanSetting("Gold", this, true);
    public final BooleanSetting deepslateGold = new BooleanSetting("Deepslate Gold", this, true);
    public final BooleanSetting netherite = new BooleanSetting("Ancient Debris", this, true);
    public final BooleanSetting chests = new BooleanSetting("Chests", this, true);
    public final BooleanSetting shulkerBox = new BooleanSetting("Shulker Box", this, true);
    public final BooleanSetting barrel = new BooleanSetting("Barrel", this, true);

    public BlockESP() {
        ExortWare.getInstance().getEventBus().register(this);
        // Ползунки вверх
        addSetting(radius);
        addSetting(updateDelay);
        // Блоки
        addSetting(diamond);
        addSetting(deepslateDiamond);
        addSetting(gold);
        addSetting(deepslateGold);
        addSetting(netherite);
        addSetting(chests);
        addSetting(shulkerBox);
        addSetting(barrel);
    }

    @Override
    public void onEnable() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(this::onWorldRender);
        blocks.clear();
    }

    @Override
    public void onDisable() {
        blocks.clear();
    }

    @Subscribe
    public void onUpdate(EventUpdate event) {
        if (!isEnabled()) return;
        if (mc.world == null || mc.player == null) return;

        timer++;
        if (timer >= updateDelay.getIntValue()) {
            timer = 0;
            updateBlocks();
        }
    }

    private void updateBlocks() {
        List<BlockPos> found = new ArrayList<>();
        BlockPos center = mc.player.getBlockPos();
        int r = radius.getIntValue();

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = center.add(x, y, z);
                    Block block = mc.world.getBlockState(pos).getBlock();

                    if (matchesBlock(block)) {
                        found.add(pos);
                    }
                }
            }
        }

        synchronized (blocks) {
            blocks.clear();
            blocks.addAll(found);
        }
    }

    private boolean matchesBlock(Block block) {
        if (diamond.getValue() && block == Blocks.DIAMOND_ORE) return true;
        if (deepslateDiamond.getValue() && block == Blocks.DEEPSLATE_DIAMOND_ORE) return true;
        if (gold.getValue() && block == Blocks.GOLD_ORE) return true;
        if (deepslateGold.getValue() && block == Blocks.DEEPSLATE_GOLD_ORE) return true;
        if (netherite.getValue() && block == Blocks.ANCIENT_DEBRIS) return true;
        if (chests.getValue() && block == Blocks.CHEST) return true;
        if (shulkerBox.getValue() && isShulkerBox(block)) return true;
        if (barrel.getValue() && block == Blocks.BARREL) return true;

        return false;
    }

    private boolean isShulkerBox(Block block) {
        return block == Blocks.SHULKER_BOX ||
                block == Blocks.WHITE_SHULKER_BOX ||
                block == Blocks.ORANGE_SHULKER_BOX ||
                block == Blocks.MAGENTA_SHULKER_BOX ||
                block == Blocks.LIGHT_BLUE_SHULKER_BOX ||
                block == Blocks.YELLOW_SHULKER_BOX ||
                block == Blocks.LIME_SHULKER_BOX ||
                block == Blocks.PINK_SHULKER_BOX ||
                block == Blocks.GRAY_SHULKER_BOX ||
                block == Blocks.LIGHT_GRAY_SHULKER_BOX ||
                block == Blocks.CYAN_SHULKER_BOX ||
                block == Blocks.PURPLE_SHULKER_BOX ||
                block == Blocks.BLUE_SHULKER_BOX ||
                block == Blocks.BROWN_SHULKER_BOX ||
                block == Blocks.GREEN_SHULKER_BOX ||
                block == Blocks.RED_SHULKER_BOX ||
                block == Blocks.BLACK_SHULKER_BOX;
    }

    private void onWorldRender(WorldRenderContext context) {
        if (!isEnabled()) return;
        if (mc.world == null || mc.player == null) return;

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        Vec3d cameraPos = context.camera().getPos();

        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        synchronized (blocks) {
            if (blocks.isEmpty()) return;
            for (BlockPos pos : blocks) {
                float x = (float) (pos.getX() - cameraPos.x);
                float y = (float) (pos.getY() - cameraPos.y);
                float z = (float) (pos.getZ() - cameraPos.z);

                Block block = mc.world.getBlockState(pos).getBlock();
                float r = 1f, g = 0f, b = 0f;

                if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) {
                    r = 0f; g = 0.7f; b = 1f; // голубой
                } else if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE) {
                    r = 1f; g = 0.84f; b = 0f; // золотой
                } else if (block == Blocks.ANCIENT_DEBRIS) {
                    r = 0.3f; g = 0f; b = 0.3f; // фиолетовый
                } else if (block == Blocks.CHEST) {
                    r = 1f; g = 0.65f; b = 0f; // оранжево-золотой
                } else if (isShulkerBox(block)) {
                    r = 0.6f; g = 0f; b = 0.6f; // фиолетовый
                } else if (block == Blocks.BARREL) {
                    r = 0.55f; g = 0.27f; b = 0.07f; // коричневый
                }

                drawBox(buffer, matrices, x, y, z, r, g, b, 1f);
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private void drawBox(BufferBuilder buffer, MatrixStack matrices, float x, float y, float z,
                         float r, float g, float b, float a) {
        float x2 = x + 1;
        float y2 = y + 1;
        float z2 = z + 1;

        Matrix4f matrix = matrices.peek().getPositionMatrix();

        line(buffer, matrix, x, y, z, x2, y, z, r, g, b, a);
        line(buffer, matrix, x2, y, z, x2, y, z2, r, g, b, a);
        line(buffer, matrix, x2, y, z2, x, y, z2, r, g, b, a);
        line(buffer, matrix, x, y, z2, x, y, z, r, g, b, a);

        line(buffer, matrix, x, y2, z, x2, y2, z, r, g, b, a);
        line(buffer, matrix, x2, y2, z, x2, y2, z2, r, g, b, a);
        line(buffer, matrix, x2, y2, z2, x, y2, z2, r, g, b, a);
        line(buffer, matrix, x, y2, z2, x, y2, z, r, g, b, a);

        line(buffer, matrix, x, y, z, x, y2, z, r, g, b, a);
        line(buffer, matrix, x2, y, z, x2, y2, z, r, g, b, a);
        line(buffer, matrix, x2, y, z2, x2, y2, z2, r, g, b, a);
        line(buffer, matrix, x, y, z2, x, y2, z2, r, g, b, a);
    }

    private void line(BufferBuilder buffer, Matrix4f matrix,
                      float x1, float y1, float z1, float x2, float y2, float z2,
                      float r, float g, float b, float a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
    }
}