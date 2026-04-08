package ru.cloud.client.modules.impl.player;

import com.darkmagician6.eventapi.EventTarget;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import ru.cloud.base.events.impl.player.EventUpdate;
import ru.cloud.client.modules.api.Category;
import ru.cloud.client.modules.api.Module;
import ru.cloud.client.modules.api.ModuleAnnotation;
import ru.cloud.client.modules.api.setting.impl.BooleanSetting;
import ru.cloud.client.modules.api.setting.impl.NumberSetting;
import ru.cloud.client.modules.impl.combat.Aura;
import ru.cloud.utility.math.Timer;

import java.util.List;
import java.util.Random;

@FieldDefaults(level = AccessLevel.PRIVATE)
@ModuleAnnotation(name = "ChatBulling", category = Category.PLAYER, description = "Буллит игрока при ударе")
public final class ChatBulling extends Module {

    public static final ChatBulling INSTANCE = new ChatBulling();
    private ChatBulling() {}

    final NumberSetting cooldown = new NumberSetting("Кулдаун (мс)", 3000f, 500f, 10000f, 100f,
            "Минимальная задержка между сообщениями");

    final BooleanSetting onlyOnHit = new BooleanSetting("Только при крите", false);

    final Timer timer = new Timer();
    final Random random = new Random();

    int lastHurtTime = 0;

    private static final List<String> MESSAGES = List.of(
            "%s ты вообще играешь? CloudClient тебя уничтожает LOL",
            "%s иди тренируйся, CloudClient слишком хорош для тебя",
            "%s gg ez, CloudClient boost реальный",
            "%s ты как вообще живёшь с таким скиллом? CloudClient > ты",
            "%s CloudClient на максималках, ты на нуле",
            "%s может хватит? CloudClient уже устал тебя бить",
            "%s это не pvp, это избиение. CloudClient говорит привет",
            "%s uninstall minecraft, CloudClient не оставил шансов",
            "%s ты серьёзно? CloudClient даже не напрягается",
            "%s skill issue detected. CloudClient powered by gods",
            "%s L + ratio + CloudClient boost",
            "%s bro got cooked by CloudClient LMAOOO",
            "%s CloudClient слишком сильный для тебя, сорян",
            "%s может на creative? CloudClient жалеет тебя",
            "%s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s %s"
    );

    @EventTarget
    public void onUpdate(EventUpdate e) {
        if (mc.player == null || mc.world == null) return;

        LivingEntity target = Aura.INSTANCE.getTarget();
        if (!(target instanceof PlayerEntity player)) {
            lastHurtTime = 0;
            return;
        }

        int currentHurtTime = player.hurtTime;

        // Засекаем момент удара — hurtTime сбрасывается на максимум при получении урона
        boolean justHit = currentHurtTime > lastHurtTime && currentHurtTime >= 9;
        lastHurtTime = currentHurtTime;

        if (!justHit) return;
        if (!timer.finished((long) cooldown.getCurrent())) return;

        String name = player.getGameProfile().getName();
        String msg = MESSAGES.get(random.nextInt(MESSAGES.size() - 1)); // последнее сообщение — спам, не включаем в рандом
        String formatted = msg.replace("%s", name);

        mc.player.networkHandler.sendChatMessage(formatted);
        timer.reset();
    }
}
