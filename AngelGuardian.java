package dev.angelguardian;

import com.mojang.serialization.Codec;
import dev.angelguardian.entity.AngelEntity;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(AngelGuardian.MODID)
public class AngelGuardian {
    public static final String MODID = "angelguardian";

    private static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    // noSave: сущность не пишется в чанк, поэтому дубликаты после перезахода невозможны.
    // Постоянные данные ангела хранятся у игрока.
    public static final Supplier<EntityType<AngelEntity>> ANGEL = ENTITY_TYPES.registerEntityType(
            "angel", AngelEntity::new, MobCategory.MISC,
            builder -> builder.sized(0.4F, 0.4F).noSave().noSummon().fireImmune()
                    .clientTrackingRange(8).updateInterval(20));

    /** Имя личного ангела. Пустая строка означает, что ангел ещё не привязан. */
    public static final Supplier<AttachmentType<String>> ANGEL_NAME = ATTACHMENTS.register("angel_name",
            () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("name"))
                    .copyOnDeath()
                    .build());

    public AngelGuardian(IEventBus modBus) {
        ENTITY_TYPES.register(modBus);
        ATTACHMENTS.register(modBus);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
