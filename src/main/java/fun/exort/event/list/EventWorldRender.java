package fun.exort.event.list;

import fun.exort.event.Event;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;

public class EventWorldRender extends Event {
    private final RenderTickCounter tickCounter;
    private final boolean renderBlockOutline;
    private final MatrixStack matrices;

    public EventWorldRender(RenderTickCounter tickCounter, boolean renderBlockOutline, MatrixStack matrices) {
        this.tickCounter = tickCounter;
        this.renderBlockOutline = renderBlockOutline;
        this.matrices = matrices;
    }

    public RenderTickCounter getTickCounter() {
        return tickCounter;
    }

    public boolean isRenderBlockOutline() {
        return renderBlockOutline;
    }

    public MatrixStack getMatrices() {
        return matrices;
    }
}