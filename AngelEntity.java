package dev.angelguardian.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Ангел наследуется от Entity, а не от Mob: мобы его не атакуют, он не получает урон,
 * не толкается и не требует расчёта пути.
 */
public class AngelEntity extends Entity {
    private static final EntityDataAccessor<Integer> OWNER_ID =
            SynchedEntityData.defineId(AngelEntity.class, EntityDataSerializers.INT);

    public AngelEntity(EntityType<? extends AngelEntity> type, Level level) {
        super(type, level);
    }

    public void setOwner(Player owner) {
        if (getEntityData().get(OWNER_ID) != owner.getId()) {
            getEntityData().set(OWNER_ID, owner.getId());
        }
    }

    /** Точка за правым плечом владельца, вне поля зрения от первого лица. */
    public static Vec3 restingSpot(Player owner) {
        float yaw = owner.getYRot() * Mth.DEG_TO_RAD;
        double sin = Mth.sin(yaw);
        double cos = Mth.cos(yaw);
        double side = 0.9;
        double back = 0.6;
        return new Vec3(
                owner.getX() - cos * side + sin * back,
                owner.getY() + 1.5,
                owner.getZ() - sin * side - cos * back);
    }

    @Override
    public void tick() {
        super.tick();
        // Движение считается одинаково на сервере и клиенте, поэтому оно плавное без лишних пакетов.
        if (!(level().getEntity(getEntityData().get(OWNER_ID)) instanceof Player owner)) {
            return;
        }
        Vec3 target = restingSpot(owner);
        BlockPos pos = BlockPos.containing(target);
        if (!level().getBlockState(pos).getCollisionShape(level(), pos).isEmpty()) {
            target = new Vec3(owner.getX(), owner.getY() + 2.0, owner.getZ());
        }
        double dx = target.x - getX();
        double dy = target.y - getY();
        double dz = target.z - getZ();
        if (dx * dx + dy * dy + dz * dz > 144.0) {
            setPos(target.x, target.y, target.z);
        } else {
            setPos(getX() + dx * 0.25, getY() + dy * 0.25, getZ() + dz * 0.25);
        }
        setYRot(owner.getYRot());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_ID, -1);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
}
