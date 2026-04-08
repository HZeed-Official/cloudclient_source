package ru.cloud.client.modules.impl.combat;

import com.darkmagician6.eventapi.EventTarget;
import net.minecraft.item.Item;
import net.minecraft.item.Items;


import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Hand;
import ru.cloud.base.events.impl.player.EventUpdate;
import ru.cloud.client.modules.api.Category;
import ru.cloud.client.modules.api.Module;
import ru.cloud.client.modules.api.ModuleAnnotation;
import ru.cloud.client.modules.api.setting.impl.BooleanSetting;
import ru.cloud.client.modules.api.setting.impl.ModeSetting;
import ru.cloud.client.modules.api.setting.impl.NumberSetting;
import ru.cloud.utility.game.player.PlayerInventoryComponent;
import ru.cloud.utility.game.player.PlayerInventoryUtil;

import static net.minecraft.item.Items.TOTEM_OF_UNDYING;

@ModuleAnnotation(
        name = "AutoTotem",
        category = Category.COMBAT, description = "При условиях берет тотем в руку"
)
public final class AutoTotem extends Module {
    public static final AutoTotem INSTANCE = new AutoTotem();

    private AutoTotem() {
    }

    private final ModeSetting mode = new ModeSetting("Режим", "Обычный", "КПВП");

    // Обычный режим
    private final NumberSetting health = new NumberSetting("Здоровье", 5f, 0, 36, 0.1f, () -> mode.is("Обычный"));

    private final BooleanSetting elytra = new BooleanSetting("Элитры", true, () -> mode.is("Обычный"));
    private final NumberSetting elytraHealth = new NumberSetting("На элитрах", 10f, 0, 36, 0.1f, () -> mode.is("Обычный") && elytra.isEnabled());

    private final BooleanSetting fall = new BooleanSetting("Падение", true, () -> mode.is("Обычный"));
    private final NumberSetting fallDistance = new NumberSetting("При падении", 20f, 10, 50, 0.1f, () -> mode.is("Обычный") && fall.isEnabled());

    private int cooldownTicks = 0;
    private Item previousItem = null;

    @EventTarget
    public void onPlayerTick(EventUpdate event) {
        if (mc.player == null || mc.world == null) return;
        if (mc.currentScreen != null) return;

        if (cooldownTicks > 0) {
            cooldownTicks--;
            return;
        }

        final Item current = mc.player.getOffHandStack().isEmpty()
                ? null : mc.player.getOffHandStack().getItem();

        if (mode.is("КПВП")) {
            // КПВП: тотем всегда в оффхенде, не возвращаем предыдущий предмет
            if (current != TOTEM_OF_UNDYING) {
                Slot slot = PlayerInventoryUtil.getSlot(TOTEM_OF_UNDYING);
                if (slot != null) {
                    swapToOffhand(slot);
                }
            }
        } else {
            // Обычный режим
            if (shouldUseTotem()) {
                if (current != TOTEM_OF_UNDYING) {
                    Slot slot = PlayerInventoryUtil.getSlot(TOTEM_OF_UNDYING);
                    if (slot != null) {
                        swapToOffhand(slot);
                        previousItem = current;
                    }
                }
            } else if (current == TOTEM_OF_UNDYING && previousItem != null) {
                Slot slot = PlayerInventoryUtil.getSlot(previousItem);
                if (slot != null) {
                    swapToOffhand(slot);
                }
                previousItem = null;
            }
        }
    }

    private void swapToOffhand(Slot slot) {
        PlayerInventoryComponent.addTask( ()-> {
            PlayerInventoryUtil.swapHand(slot, Hand.OFF_HAND,false);
            PlayerInventoryUtil.closeScreen(true);
        });
        cooldownTicks = 0;

    }

    private boolean shouldUseTotem() {
        float healthValue = mc.player.getHealth() + mc.player.getAbsorptionAmount();

        if (healthValue <= health.getCurrent()) return true;

        if (fall.isEnabled() && mc.player.fallDistance >= fallDistance.getCurrent()) return true;

        return elytra.isEnabled()
                && mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA
                && healthValue <= elytraHealth.getCurrent();
    }
}
