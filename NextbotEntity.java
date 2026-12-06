package com.ultimateescape.entity;

import com.ultimateescape.profile.NextbotProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/** A pathfinding pursuer rendered as a camera-facing image. */
public class NextbotEntity extends PathfinderMob {
    private static final EntityDataAccessor<String> PROFILE_ID = SynchedEntityData.defineId(NextbotEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> IMAGE_WIDTH = SynchedEntityData.defineId(NextbotEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> IMAGE_HEIGHT = SynchedEntityData.defineId(NextbotEntity.class, EntityDataSerializers.FLOAT);
    private double chaseSpeed = 1.0D;
    private float contactDamage = 1000.0F;

    public NextbotEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        getNavigation().setCanOpenDoors(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.FOLLOW_RANGE, 128.0D)
                .add(Attributes.ATTACK_DAMAGE, 1000.0D);
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PROFILE_ID, "default");
        entityData.define(IMAGE_WIDTH, 1.0F);
        entityData.define(IMAGE_HEIGHT, 2.0F);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new OpenDoorGoal(this, true));
        goalSelector.addGoal(1, new ChaseGoal());
        goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 128.0F));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    private final class ChaseGoal extends Goal {
        private int repathDelay;
        private ChaseGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return getTarget() != null && getTarget().isAlive(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void start() { repathDelay = 0; }
        @Override public void tick() {
            LivingEntity target = getTarget();
            if (target == null) return;
            getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (--repathDelay <= 0) {
                repathDelay = 4 + getRandom().nextInt(4);
                getNavigation().moveTo(target, chaseSpeed);
            }
        }
        @Override public void stop() { getNavigation().stop(); }
    }

    @Override public boolean doHurtTarget(Entity target) {
        if (target instanceof LivingEntity living && !level().isClientSide) {
            living.hurt(damageSources().mobAttack(this), contactDamage);
            return true;
        }
        return false;
    }

    public void applyProfile(NextbotProfile profile) {
        entityData.set(PROFILE_ID, profile.id());
        entityData.set(IMAGE_WIDTH, profile.width());
        entityData.set(IMAGE_HEIGHT, profile.height());
        chaseSpeed = profile.speed();
        contactDamage = profile.damage();
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.34D * chaseSpeed);
        setCustomName(net.minecraft.network.chat.Component.literal(profile.name()));
        setCustomNameVisible(true);
    }

    public String getProfileId() { return entityData.get(PROFILE_ID); }
    public float getImageWidth() { return entityData.get(IMAGE_WIDTH); }
    public float getImageHeight() { return entityData.get(IMAGE_HEIGHT); }
    public double getChaseSpeed() { return chaseSpeed; }
    public void setChaseSpeed(double speed) {
        chaseSpeed = Math.max(0.1D, Math.min(4.0D, speed));
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.34D * chaseSpeed);
    }
    public void setContactDamage(float damage) { contactDamage = Math.max(0.0F, Math.min(1000.0F, damage)); }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("ProfileId", getProfileId());
        tag.putDouble("ChaseSpeed", chaseSpeed);
        tag.putFloat("ContactDamage", contactDamage);
        tag.putFloat("ImageWidth", getImageWidth());
        tag.putFloat("ImageHeight", getImageHeight());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PROFILE_ID, tag.getString("ProfileId").isBlank() ? "default" : tag.getString("ProfileId"));
        entityData.set(IMAGE_WIDTH, tag.contains("ImageWidth") ? tag.getFloat("ImageWidth") : 1.0F);
        entityData.set(IMAGE_HEIGHT, tag.contains("ImageHeight") ? tag.getFloat("ImageHeight") : 2.0F);
        setChaseSpeed(tag.contains("ChaseSpeed") ? tag.getDouble("ChaseSpeed") : 1.0D);
        setContactDamage(tag.contains("ContactDamage") ? tag.getFloat("ContactDamage") : 1000.0F);
    }

    @Override public boolean removeWhenFarAway(double distanceToClosestPlayer) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean canBeLeashed(Player player) { return false; }
}
