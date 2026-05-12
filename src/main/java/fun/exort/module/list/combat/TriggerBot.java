package fun.exort.module.list.combat;

import com.google.common.eventbus.Subscribe;
import fun.exort.event.list.EventUpdate;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;
import fun.exort.module.settings.BooleanSetting;
import fun.exort.module.settings.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

@ModuleInformation(moduleName = "TriggerBot", moduleCategory = ModuleCategory.COMBAT)
public class TriggerBot extends Module {

    // Основные настройки
    public final NumberSetting attackRange = new NumberSetting("Attack Range", this, 4.0, 1.0, 6.0, 0.1);
    public final NumberSetting delayMs = new NumberSetting("Delay (ms)", this, 250, 0, 500, 10);

    // Фильтры целей
    public final BooleanSetting players = new BooleanSetting("Players", this, true);
    public final BooleanSetting animals = new BooleanSetting("Animals", this, false);
    public final BooleanSetting monsters = new BooleanSetting("Monsters", this, true);
    public final BooleanSetting invisibles = new BooleanSetting("Invisible Players", this, true);

    // Условия атаки
    public final BooleanSetting pauseEating = new BooleanSetting("Pause If Eating", this, true);
    public final BooleanSetting onlyCriticals = new BooleanSetting("Only Criticals", this, false);
    public final BooleanSetting spaceOnly = new BooleanSetting("Space Only", this, false);
    public final BooleanSetting throughWalls = new BooleanSetting("Through Walls", this, false);

    private long lastAttackTime = 0;

    public TriggerBot() {
        addSetting(attackRange);
        addSetting(delayMs);
        addSetting(players);
        addSetting(animals);
        addSetting(monsters);
        addSetting(invisibles);
        addSetting(pauseEating);
        addSetting(onlyCriticals);
        addSetting(spaceOnly);
        addSetting(throughWalls);
    }

    @Subscribe
    public void onUpdate(EventUpdate event) {
        if (mc.player == null || mc.world == null) return;

        // Проверка задержки
        if (System.currentTimeMillis() - lastAttackTime < delayMs.getValue()) return;

        // Проверка: едим ли мы
        if (mc.player.isUsingItem() && pauseEating.getValue()) return;

        // Получаем цель через crosshairTarget
        Entity target = getTargetFromCrosshair();
        if (target == null) return;

        // Проверка дистанции
        if (mc.player.squaredDistanceTo(target) > attackRange.getValue() * attackRange.getValue()) return;

        // Проверка: можно ли видеть цель
        if (!throughWalls.getValue() && !canSeeEntity(target)) return;

        // Проверка: валидная ли цель
        if (!isValidTarget(target)) return;

        // Проверка критических ударов
        if (!shouldCrit()) return;

        // Атака
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        lastAttackTime = System.currentTimeMillis();
    }

    private Entity getTargetFromCrosshair() {
        if (mc.crosshairTarget instanceof EntityHitResult) {
            return ((EntityHitResult) mc.crosshairTarget).getEntity();
        }
        return null;
    }

    private boolean isValidTarget(Entity entity) {
        if (entity == null || !entity.isAlive()) return false;

        // Игроки
        if (entity instanceof PlayerEntity) {
            if (!players.getValue()) return false;
            if (entity == mc.player) return false;
            if (entity.isInvisible() && !invisibles.getValue()) return false;
            return true;
        }

        // Животные
        if (entity instanceof AnimalEntity || entity instanceof PassiveEntity) {
            return animals.getValue();
        }

        // Монстры
        if (entity instanceof Monster) {
            return monsters.getValue();
        }

        return false;
    }

    private boolean canSeeEntity(Entity entity) {
        if (mc.crosshairTarget instanceof EntityHitResult) {
            EntityHitResult hitResult = (EntityHitResult) mc.crosshairTarget;
            return hitResult.getEntity() == entity;
        }
        return false;
    }

    private boolean shouldCrit() {
        if (!onlyCriticals.getValue()) return true;

        // Нельзя критовать если:
        if (mc.player.getAbilities().flying) return false;
        if (mc.player.isInLava()) return false;
        if (mc.player.isTouchingWater()) return false;
        if (mc.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.LEVITATION)) return false;
        if (mc.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.BLINDNESS)) return false;
        if (mc.world.getBlockState(mc.player.getBlockPos()).getBlock() == Blocks.LADDER) return false;

        // Крит только если не на земле
        return !mc.player.isOnGround();
    }

    @Override
    public void onDisable() {
        lastAttackTime = 0;
        super.onDisable();
    }
}