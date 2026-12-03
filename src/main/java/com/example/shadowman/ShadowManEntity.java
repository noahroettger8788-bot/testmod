package com.example.shadowman;

import java.util.EnumSet;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ShadowManEntity extends Monster {

    public ShadowManEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FreezeWhenWatchedGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** True, wenn der Spieler den Schattenmann gerade ansieht. */
    public boolean isLookedAtBy(Player player) {
        Vec3 view = player.getViewVector(1.0F).normalize();
        Vec3 diff = new Vec3(
                this.getX() - player.getX(),
                this.getEyeY() - player.getEyeY(),
                this.getZ() - player.getZ());
        double dist = diff.length();
        if (dist < 0.001D) {
            return true;
        }
        diff = diff.normalize();
        double dot = view.dot(diff);
        return dot > 1.0D - 0.12D / dist && player.hasLineOfSight(this);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level().isClientSide) {
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.LARGE_SMOKE,
                        this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D),
                        0.0D, 0.02D, 0.0D);
            }
            return;
        }

        // Herzschlag, wenn ein Spieler in der Nähe ist
        if (this.tickCount % 30 == 0 && this.level().getNearestPlayer(this, 24.0D) != null) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.5F, 1.0F);
        }

        // Dunkelheit, wenn man ihn aus der Nähe ansieht
        if (this.tickCount % 20 == 0) {
            for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(10.0D))) {
                if (!player.isCreative() && !player.isSpectator() && this.isLookedAtBy(player)) {
                    player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
                }
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    /** Bleibt stehen, solange das Ziel ihn anschaut. */
    static class FreezeWhenWatchedGoal extends Goal {
        private final ShadowManEntity mob;
        private Player watcher;

        FreezeWhenWatchedGoal(ShadowManEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.mob.getTarget();
            if (!(target instanceof Player player)) {
                return false;
            }
            if (this.mob.distanceToSqr(player) > 48.0D * 48.0D) {
                return false;
            }
            if (!this.mob.isLookedAtBy(player)) {
                return false;
            }
            this.watcher = player;
            return true;
        }

        @Override
        public void start() {
            this.mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.mob.getNavigation().stop();
            Vec3 motion = this.mob.getDeltaMovement();
            this.mob.setDeltaMovement(0.0D, motion.y, 0.0D);
            if (this.watcher != null) {
                this.mob.getLookControl().setLookAt(this.watcher, 30.0F, 30.0F);
            }
        }
    }
}
