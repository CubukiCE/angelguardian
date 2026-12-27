package dev.angelguardian;

import dev.angelguardian.entity.AngelEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Следит, чтобы у каждого игрока на сервере был ровно один ангел. */
@EventBusSubscriber(modid = AngelGuardian.MODID)
public final class AngelManager {
    private static final List<String> NAMES = List.of("Люмиэль", "Габриэль", "Ауриэль", "Серафим", "Элион",
            "Рафаэль", "Зариэль", "Михаэль", "Астерион", "Элиэль");

    private static final Map<UUID, AngelEntity> ANGELS = new HashMap<>();

    private AngelManager() {
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        AngelEntity angel = ANGELS.get(player.getUUID());
        if (player.isSpectator()) {
            remove(player.getUUID());
            return;
        }
        if (player.isDeadOrDying()) {
            return;
        }
        // Другое измерение, далёкий телепорт или выгрузка: проще создать сущность заново рядом.
        if (angel != null && (angel.isRemoved() || angel.level() != level || angel.distanceToSqr(player) > 1024.0)) {
            remove(player.getUUID());
            angel = null;
        }
        if (angel != null) {
            angel.setOwner(player);
        } else if (player.tickCount % 20 == 0) {
            spawn(player, level);
        }
    }

    private static void spawn(ServerPlayer player, ServerLevel level) {
        String name = player.getData(AngelGuardian.ANGEL_NAME);
        if (name.isEmpty()) {
            name = NAMES.get(player.getRandom().nextInt(NAMES.size()));
            player.setData(AngelGuardian.ANGEL_NAME, name);
        }
        AngelEntity angel = new AngelEntity(AngelGuardian.ANGEL.get(), level);
        Vec3 spot = AngelEntity.restingSpot(player);
        angel.setPos(spot.x, spot.y, spot.z);
        angel.setOwner(player);
        angel.setCustomName(Component.literal(name));
        if (level.addFreshEntity(angel)) {
            ANGELS.put(player.getUUID(), angel);
        }
    }

    private static void remove(UUID owner) {
        AngelEntity angel = ANGELS.remove(owner);
        if (angel != null) {
            angel.discard();
        }
    }

    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    static void onServerStopped(ServerStoppedEvent event) {
        ANGELS.clear();
    }
}
