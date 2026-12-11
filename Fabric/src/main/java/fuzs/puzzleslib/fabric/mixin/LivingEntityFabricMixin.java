package fuzs.puzzleslib.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Unit;
import fuzs.puzzleslib.common.api.event.v1.core.EventResult;
import fuzs.puzzleslib.common.api.event.v1.data.MutableDouble;
import fuzs.puzzleslib.common.api.event.v1.data.MutableFloat;
import fuzs.puzzleslib.common.api.event.v1.data.MutableInt;
import fuzs.puzzleslib.common.api.event.v1.data.MutableValue;
import fuzs.puzzleslib.common.impl.PuzzlesLib;
import fuzs.puzzleslib.common.impl.event.EventImplHelper;
import fuzs.puzzleslib.fabric.api.event.v1.FabricLivingEvents;
import fuzs.puzzleslib.fabric.impl.event.CapturedDropsEntity;
import fuzs.puzzleslib.fabric.impl.event.FabricEventImplHelper;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;

@Mixin(LivingEntity.class)
abstract class LivingEntityFabricMixin extends Entity implements CapturedDropsEntity {
    @Shadow
    protected ItemStack useItem;
    @Shadow
    protected int useItemRemaining;
    @Shadow
    protected int lastHurtByPlayerMemoryTime;
    @Shadow
    @Final
    private Map<Holder<MobEffect>, MobEffectInstance> activeEffects;

    public LivingEntityFabricMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    public void die(DamageSource source, CallbackInfo callback) {
        EventResult result = FabricLivingEvents.LIVING_DEATH.invoker()
                .onLivingDeath((LivingEntity) (Object) this, source);
        if (result.isInterrupt()) {
            callback.cancel();
        }
    }

    @Inject(method = "startUsingItem",
            at = @At(value = "FIELD",
                     target = "Lnet/minecraft/world/entity/LivingEntity;useItemRemaining:I",
                     shift = At.Shift.AFTER,
                     opcode = Opcodes.PUTFIELD),
            cancellable = true)
    public void startUsingItem(InteractionHand hand, CallbackInfo callback) {
        // this injects after the field is already updated, so it is fine to use instead of ItemStack::getUseDuration
        MutableInt useItemRemainingValue = MutableInt.fromValue(this.useItemRemaining);
        EventResult result = FabricLivingEvents.USE_ITEM_START.invoker()
                .onUseItemStart((LivingEntity) (Object) this, this.useItem, hand, useItemRemainingValue);
        if (result.isInterrupt()) {
            this.useItem = ItemStack.EMPTY;
            this.useItemRemaining = 0;
            callback.cancel();
        } else {
            this.useItemRemaining = useItemRemainingValue.getAsInt();
        }
    }

    @Inject(method = "updateUsingItem", at = @At("HEAD"), cancellable = true)
    protected void updateUsingItem(ItemStack useItem, CallbackInfo callback) {
        if (!useItem.isEmpty()) {
            int originalRemainingUseDuration = this.getUseItemRemainingTicks();
            MutableInt remainingUseDuration = MutableInt.fromValue(originalRemainingUseDuration);
            EventResult result = FabricLivingEvents.USE_ITEM_TICK.invoker()
                    .onUseItemTick((LivingEntity) (Object) this, useItem, this.getUsedItemHand(), remainingUseDuration);
            // --this.useItemRemaining == 0 runs at the end of this method, when 0 is set increase by one again,
            // so that LivingEntity::completeUsingItem does run
            int updatedUseItemRemaining = remainingUseDuration.getAsInt();
            if (updatedUseItemRemaining != originalRemainingUseDuration) {
                this.useItemRemaining = updatedUseItemRemaining == 0 ? 1 : updatedUseItemRemaining;
            }

            if (result.isInterrupt()) {
                // this copies LivingEntity::updateUsingItem without calling ItemStack::onUseTick
                if (--this.useItemRemaining == 0 && !this.level().isClientSide() && !useItem.useOnRelease()) {
                    this.completeUsingItem();
                }

                callback.cancel();
            }
        }
    }

    @Shadow
    public abstract int getUseItemRemainingTicks();

    @Shadow
    protected abstract void completeUsingItem();

    @Shadow
    private void updatingUsingItem() {
        throw new RuntimeException();
    }

    @Inject(method = "completeUsingItem",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    protected void completeUsingItem(CallbackInfo callback, @Share("originalUseItem") LocalRef<ItemStack> originalUseItem) {
        originalUseItem.set(this.useItem.copy());
    }

    @ModifyVariable(method = "completeUsingItem", at = @At("STORE"), ordinal = 0)
    protected ItemStack completeUsingItem(ItemStack result, @Share("originalUseItem") LocalRef<ItemStack> originalUseItem) {
        Objects.requireNonNull(originalUseItem.get(), "original use item is null");
        MutableValue<ItemStack> resultValue = MutableValue.fromValue(result);
        FabricLivingEvents.USE_ITEM_FINISH.invoker()
                .onUseItemFinish((LivingEntity) (Object) this,
                        resultValue,
                        originalUseItem.get(),
                        this.getUsedItemHand());
        return Objects.requireNonNull(resultValue.get(), "result is null");
    }

    @Shadow
    public abstract void stopUsingItem();

    @Inject(method = "releaseUsingItem", at = @At("HEAD"), cancellable = true)
    public void releaseUsingItem(CallbackInfo callback) {
        if (!this.useItem.isEmpty()) {
            if (FabricLivingEvents.USE_ITEM_STOP.invoker()
                    .onUseItemStop((LivingEntity) (Object) this,
                            this.useItem,
                            this.getUsedItemHand(),
                            this.useItemRemaining)
                    .isPass()) {
                return;
            }
            if (this.useItem.useOnRelease()) {
                this.updatingUsingItem();
            }

            this.stopUsingItem();
            callback.cancel();
        }
    }

    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    protected void dropAllDeathLoot$1(ServerLevel level, DamageSource source, CallbackInfo callback) {
        this.puzzleslib$acceptCapturedDrops(new ArrayList<>());
    }

    @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
    protected void dropAllDeathLoot$2(ServerLevel level, DamageSource source, CallbackInfo callback) {
        if (!FabricEventImplHelper.tryOnLivingDrops((LivingEntity) (Object) this,
                source,
                this.lastHurtByPlayerMemoryTime)) {
            PuzzlesLib.LOGGER.warn("Unable to invoke LivingDropsCallback for entity {}: Drops is null",
                    this.getName().getString());
        }
    }

    @Inject(method = "die", at = @At("TAIL"))
    public void die$1(DamageSource source, CallbackInfo callback) {
        // this is a safety precaution, in case LivingEntity::dropAllDeathLoot does not reach TAIL and therefore doesn't spawn the captured drops (another mixin might cancel the method mid-way)
        // this should work rather fine, as LivingEntity::dropAllDeathLoot is basically exclusively called from LivingEntity::die,
        // and spawning captured drops in LivingEntity::dropAllDeathLoot only rarely has a conflict if any at all
        FabricEventImplHelper.tryOnLivingDrops((LivingEntity) (Object) this, source, this.lastHurtByPlayerMemoryTime);
    }

    @Inject(method = "drop",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"),
            cancellable = true)
    public void drop(CallbackInfoReturnable<ItemEntity> callback, @Local ItemEntity entity) {
        Collection<ItemEntity> capturedDrops = this.puzzleslib$getCapturedDrops();
        if (capturedDrops != null) {
            capturedDrops.add(entity);
            callback.setReturnValue(entity);
        }
    }

    @ModifyArg(method = "dropExperience",
               at = @At(value = "INVOKE",
                        target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"))
    protected int dropExperience(int experienceReward, @Cancellable CallbackInfo callback) {
        MutableInt experienceRewardValue = MutableInt.fromValue(experienceReward);
        EventResult result = FabricLivingEvents.EXPERIENCE_DROP.invoker()
                .onLivingExperienceDrop((LivingEntity) (Object) this,
                        this.getLastHurtByPlayer(),
                        experienceRewardValue);
        if (result.isInterrupt()) {
            callback.cancel();
        }

        return experienceRewardValue.getAsInt();
    }

    @Shadow
    public abstract @Nullable Player getLastHurtByPlayer();

    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    protected float actuallyHurt(float dmg, ServerLevel level, DamageSource source, @Cancellable CallbackInfo callback) {
        if (!this.isInvulnerableTo(level, source)) {
            Either<Unit, Float> result = FabricEventImplHelper.onLivingHurt((LivingEntity) (Object) this,
                    level,
                    source,
                    dmg);
            result.ifLeft((Unit _) -> {
                callback.cancel();
            });
            return result.right().orElse(dmg);
        } else {
            return dmg;
        }
    }

    @Shadow
    public abstract boolean isInvulnerableTo(ServerLevel level, DamageSource source);

    @ModifyExpressionValue(method = "applyItemBlocking",
                           at = @At(value = "INVOKE",
                                    target = "Lnet/minecraft/world/item/component/BlocksAttacks;resolveBlockedDamage(Lnet/minecraft/world/damagesource/DamageSource;FD)Ljava/util/Optional;"))
    public Optional<Float> applyItemBlocking(Optional<Float> blockedDamage, ServerLevel level, DamageSource source, float damage, @Cancellable CallbackInfoReturnable<Optional<Float>> callback) {
        MutableFloat blockedDamageValue = MutableFloat.fromValue(blockedDamage.orElse(0.0F));
        EventResult result = FabricLivingEvents.SHIELD_BLOCK.invoker()
                .onShieldBlock((LivingEntity) (Object) this, source, blockedDamageValue);
        if (result.isInterrupt()) {
            callback.setReturnValue(Optional.empty());
            return Optional.empty();
        } else {
            return Optional.of(blockedDamageValue.getAsFloat());
        }
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    public void causeFallDamage(CallbackInfoReturnable<Boolean> callback, @Local(ordinal = 0,
                                                                                 argsOnly = true) LocalDoubleRef fallDistanceRef, @Local(
            ordinal = 0,
            argsOnly = true) LocalFloatRef damageMultiplierRef) {
        MutableDouble fallDistance = MutableDouble.fromEvent(fallDistanceRef::set, fallDistanceRef::get);
        MutableFloat damageMultiplier = MutableFloat.fromEvent(damageMultiplierRef::set, damageMultiplierRef::get);
        EventResult result = FabricLivingEvents.LIVING_FALL.invoker()
                .onLivingFall((LivingEntity) (Object) this, fallDistance, damageMultiplier);
        if (result.isInterrupt()) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V",
            at = @At("HEAD"),
            cancellable = true)
    public void knockback(CallbackInfo callback, @Local(ordinal = 0,
                                                        argsOnly = true) LocalDoubleRef strengthRef, @Local(ordinal = 1,
                                                                                                            argsOnly = true) LocalDoubleRef ratioXRef, @Local(
            ordinal = 2,
            argsOnly = true) LocalDoubleRef ratioZRef) {
        MutableDouble knockbackStrength = MutableDouble.fromEvent(strengthRef::set, strengthRef::get);
        MutableDouble ratioX = MutableDouble.fromEvent(ratioXRef::set, ratioXRef::get);
        MutableDouble ratioZ = MutableDouble.fromEvent(ratioZRef::set, ratioZRef::get);
        EventResult result = FabricLivingEvents.LIVING_KNOCK_BACK.invoker()
                .onLivingKnockBack((LivingEntity) (Object) this, knockbackStrength, ratioX, ratioZ);
        if (result.isInterrupt()) {
            callback.cancel();
        }
    }

    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
                    at = @At("STORE"),
                    ordinal = 1)
    public MobEffectInstance addEffect(@Nullable MobEffectInstance effect, MobEffectInstance newEffect, @Nullable Entity source) {
        FabricLivingEvents.MOB_EFFECT_APPLY.invoker()
                .onMobEffectApply((LivingEntity) (Object) this, newEffect, effect, source);
        return effect;
    }

    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    public void canBeAffected(MobEffectInstance newEffect, CallbackInfoReturnable<Boolean> callback) {
        // Forge also adds this patch to spiders, but let's just say no one wants to remove poison immunity from them
        // Forge is incomplete anyway, with mobs are not affected by this event when checking for the wither effect
        EventResult result = FabricLivingEvents.MOB_EFFECT_AFFECTS.invoker()
                .onMobEffectAffects((LivingEntity) (Object) this, newEffect);
        if (result.isInterrupt()) {
            callback.setReturnValue(result.getAsBoolean());
        }
    }

    @Inject(method = "removeEffect", at = @At("HEAD"), cancellable = true)
    public void removeEffect(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> callback) {
        MobEffectInstance mobEffect = this.getEffect(effect);
        if (mobEffect != null) {
            EventResult result = FabricLivingEvents.MOB_EFFECT_REMOVE.invoker()
                    .onMobEffectRemove((LivingEntity) (Object) this, mobEffect);
            if (result.isInterrupt()) {
                callback.setReturnValue(false);
            }
        }
    }

    @Shadow
    public abstract @Nullable MobEffectInstance getEffect(Holder<MobEffect> effect);

    @Inject(method = "removeAllEffects", at = @At("HEAD"), cancellable = true)
    public void removeAllEffects(CallbackInfoReturnable<Boolean> callback) {
        if (this.level().isClientSide() || this.activeEffects.isEmpty()) {
            return;
        }

        Map<Holder<MobEffect>, MobEffectInstance> removedActiveEffects = new HashMap<>();
        for (Map.Entry<Holder<MobEffect>, MobEffectInstance> entry : this.activeEffects.entrySet()) {
            EventResult result = FabricLivingEvents.MOB_EFFECT_REMOVE.invoker()
                    .onMobEffectRemove((LivingEntity) (Object) this, entry.getValue());
            if (result.isPass()) {
                removedActiveEffects.put(entry.getKey(), entry.getValue());
            }
        }

        if (removedActiveEffects.size() != this.activeEffects.size()) {
            removedActiveEffects.keySet().forEach(this.activeEffects::remove);
            this.onEffectsRemoved(removedActiveEffects.values());
            callback.setReturnValue(true);
        }
    }

    @Shadow
    protected abstract void onEffectsRemoved(Collection<MobEffectInstance> effects);

    @Shadow
    public abstract InteractionHand getUsedItemHand();

    @ModifyExpressionValue(method = "tickEffects",
                           at = @At(value = "INVOKE",
                                    target = "Lnet/minecraft/world/effect/MobEffectInstance;tickServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Runnable;)Z"))
    protected boolean tickEffects(boolean tickServer, @Local MobEffectInstance effect, @Share("isExpired") LocalBooleanRef isExpired) {
        isExpired.set(false);
        if (tickServer) {
            return true;
        } else if (FabricLivingEvents.MOB_EFFECT_EXPIRE.invoker()
                .onMobEffectExpire((LivingEntity) (Object) this, effect)
                .isInterrupt()) {
            // There are multiple things that happen when an effect expires.
            // To bypass all of them, we prevent it from expiring and then cancel everything that would follow normally.
            isExpired.set(true);
            return true;
        } else {
            return false;
        }
    }

    @ModifyExpressionValue(method = "tickEffects",
                           at = @At(value = "INVOKE",
                                    target = "Lnet/minecraft/world/effect/MobEffectInstance;getDuration()I"))
    protected int tickEffects(int duration, @Share("isExpired") LocalBooleanRef isExpired) {
        return isExpired.get() ? -1 : duration;
    }

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    protected void jumpFromGround(CallbackInfo callback) {
        EventImplHelper.onLivingJump(FabricLivingEvents.LIVING_JUMP.invoker(), (LivingEntity) (Object) this);
    }

    @ModifyArg(method = "getVisibilityPercent",
               at = @At(value = "INVOKE", target = "Ljava/lang/Math;clamp(DDD)D"),
               index = 0)
    public double getVisibilityPercent(double visibilityPercent, @Local(argsOnly = true) @Nullable Entity targetingEntity) {
        MutableDouble visibilityPercentValue = MutableDouble.fromValue(visibilityPercent);
        FabricLivingEvents.CALCULATE_LIVING_VISIBILITY.invoker()
                .onCalculateLivingVisibility((LivingEntity) (Object) this, targetingEntity, visibilityPercentValue);
        return visibilityPercentValue.getAsDouble();
    }

    @ModifyReturnValue(method = "getProjectile", at = @At("RETURN"))
    public ItemStack getProjectile(ItemStack projectile, ItemStack heldWeapon) {
        if (heldWeapon.getItem() instanceof ProjectileWeaponItem) {
            MutableValue<ItemStack> projectileValue = MutableValue.fromValue(projectile);
            FabricLivingEvents.PICK_PROJECTILE.invoker()
                    .onPickProjectile((LivingEntity) (Object) this, heldWeapon, projectileValue);
            return Objects.requireNonNull(projectileValue.get(), "projectile is null");
        } else {
            return projectile;
        }
    }
}
