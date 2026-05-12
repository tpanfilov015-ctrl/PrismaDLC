package fun.exort.util;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;

public class RenderUtils {

    // Отрисовка проволочного куба для BlockESP (блоки)
    public static void drawBlockBox(MatrixStack matrices, BlockPos pos, VertexConsumer buffer, float r, float g, float b, float a) {
        float x = pos.getX();
        float y = pos.getY();
        float z = pos.getZ();
        Matrix4f m = matrices.peek().getPositionMatrix();

        // Нижний квадрат
        line(buffer, m, x, y, z, x + 1, y, z, r, g, b, a);
        line(buffer, m, x + 1, y, z, x + 1, y, z + 1, r, g, b, a);
        line(buffer, m, x + 1, y, z + 1, x, y, z + 1, r, g, b, a);
        line(buffer, m, x, y, z + 1, x, y, z, r, g, b, a);

        // Верхний квадрат
        line(buffer, m, x, y + 1, z, x + 1, y + 1, z, r, g, b, a);
        line(buffer, m, x + 1, y + 1, z, x + 1, y + 1, z + 1, r, g, b, a);
        line(buffer, m, x + 1, y + 1, z + 1, x, y + 1, z + 1, r, g, b, a);
        line(buffer, m, x, y + 1, z + 1, x, y + 1, z, r, g, b, a);

        // Вертикальные линии
        line(buffer, m, x, y, z, x, y + 1, z, r, g, b, a);
        line(buffer, m, x + 1, y, z, x + 1, y + 1, z, r, g, b, a);
        line(buffer, m, x + 1, y, z + 1, x + 1, y + 1, z + 1, r, g, b, a);
        line(buffer, m, x, y, z + 1, x, y + 1, z + 1, r, g, b, a);
    }

    // Отрисовка проволочного куба для PlayerESP/TargetESP (Entity)
    public static void drawEntityBox(MatrixStack matrices, Box box, VertexConsumer buffer, float r, float g, float b, float a) {
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        Matrix4f m = matrices.peek().getPositionMatrix();

        // Нижнее кольцо
        line(buffer, m, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        line(buffer, m, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        line(buffer, m, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        line(buffer, m, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);

        // Верхнее кольцо
        line(buffer, m, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffer, m, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        line(buffer, m, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(buffer, m, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);

        // Вертикальные стойки
        line(buffer, m, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        line(buffer, m, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffer, m, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        line(buffer, m, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
    }

    private static void line(VertexConsumer buffer, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        buffer.vertex(m, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(m, x2, y2, z2).color(r, g, b, a);
    }
}