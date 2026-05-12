package fun.exort.module.list.render.hud;

import com.google.common.eventbus.Subscribe;
import fun.exort.event.list.EventHUD;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;
import fun.exort.module.settings.BooleanSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;

@ModuleInformation(moduleName = "Hud", moduleCategory = ModuleCategory.VISUALS)
public class Hud extends Module {

    public BooleanSetting watermark = new BooleanSetting("Watermark", this, true);
    public BooleanSetting coordinates = new BooleanSetting("Coordinates", this, true);
    public BooleanSetting potionStatus = new BooleanSetting("Potion Status", this, true);
    public BooleanSetting arrayList = new BooleanSetting("ArrayList", this, true);

    private WatermarkElement watermarkElement;
    private CoordinatesElement coordinatesElement;
    private PotionElement potionElement;
    private ArrayListElement arrayListElement;

    private HudElement draggingElement = null;
    private boolean positionsInitialized = false;

    public Hud() {
        addSetting(watermark);
        addSetting(coordinates);
        addSetting(potionStatus);
        addSetting(arrayList);

        watermarkElement = new WatermarkElement();
        coordinatesElement = new CoordinatesElement();
        potionElement = new PotionElement();
        arrayListElement = new ArrayListElement();
    }

    private void initPositions() {
        if (positionsInitialized) return;
        if (mc.getWindow() == null) return;

        int screenHeight = mc.getWindow().getScaledHeight();
        coordinatesElement.y = screenHeight - 30;
        positionsInitialized = true;
    }

    @Subscribe
    public void onEventHUD(EventHUD event) {
        initPositions();

        DrawContext context = event.getDrawContext();

        watermarkElement.enabled = watermark.getValue();
        coordinatesElement.enabled = coordinates.getValue();
        potionElement.enabled = potionStatus.getValue();
        arrayListElement.enabled = arrayList.getValue();

        watermarkElement.render(context);
        coordinatesElement.render(context);
        potionElement.render(context);
        arrayListElement.render(context);
    }

    public void onMouseClick(double mouseX, double mouseY, int button, int action) {
        if (!(mc.currentScreen instanceof ChatScreen)) return;

        if (button == 0 && action == 1) {
            if (watermarkElement.enabled && watermarkElement.isHoveringHeader(mouseX, mouseY)) {
                draggingElement = watermarkElement;
                draggingElement.startDragging(mouseX, mouseY);
            } else if (coordinatesElement.enabled && coordinatesElement.isHoveringHeader(mouseX, mouseY)) {
                draggingElement = coordinatesElement;
                draggingElement.startDragging(mouseX, mouseY);
            } else if (potionElement.enabled && potionElement.isHoveringHeader(mouseX, mouseY)) {
                draggingElement = potionElement;
                draggingElement.startDragging(mouseX, mouseY);
            } else if (arrayListElement.enabled && arrayListElement.isHoveringHeader(mouseX, mouseY)) {
                draggingElement = arrayListElement;
                draggingElement.startDragging(mouseX, mouseY);
            }
        }

        if (button == 0 && action == 0) {
            if (draggingElement != null) {
                draggingElement.stopDragging();
                draggingElement = null;
            }
        }
    }

    public void onMouseDrag(double mouseX, double mouseY) {
        if (draggingElement != null && mc.currentScreen instanceof ChatScreen) {
            draggingElement.drag(mouseX, mouseY);
        }
    }
}