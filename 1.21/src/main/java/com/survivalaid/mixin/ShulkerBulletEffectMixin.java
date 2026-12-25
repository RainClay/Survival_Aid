package com.survivalaid.mixin;

import com.survivalaid.features.NoShulkerBulletEffectRule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ShulkerEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stops shulker bullets from shoving their target around and from applying
 * levitation. The bullet's damage is left alone -- only the knockback and the
 * levitation effect are dropped.
 *
 * Both hooks sit on LivingEntity rather than on ShulkerBulletEntity so they do
 * not depend on how the bullet happens to route the hit internally, and so the
 * levitation hook still catches effects applied through a redirected hit.
 */
@Mixin(LivingEntity.class)
public abstract class ShulkerBulletEffectMixin {

    @Inject(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void survivalAid$skipShulkerBulletLevitation(StatusEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        if (!NoShulkerBulletEffectRule.survivalAidNoShulkerBulletEffect) {
            return;
        }
        if (effect.getEffectType() != StatusEffects.LEVITATION) {
            return;
        }
        if (source instanceof ShulkerEntity || source instanceof ShulkerBulletEntity
                || ((LivingEntity) (Object) this).getRecentDamageSource() != null
                && ((LivingEntity) (Object) this).getRecentDamageSource().getSource() instanceof ShulkerBulletEntity) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "takeKnockback(DDD)V", at = @At("HEAD"), cancellable = true)
    private void survivalAid$skipShulkerBulletKnockback(double strength, double x, double z, CallbackInfo ci) {
        if (!NoShulkerBulletEffectRule.survivalAidNoShulkerBulletEffect) {
            return;
        }
        DamageSource recent = ((LivingEntity) (Object) this).getRecentDamageSource();
        if (recent != null && recent.getSource() instanceof ShulkerBulletEntity) {
            ci.cancel();
        }
    }
}
