package com.survivalaid.mixin;

import com.survivalaid.features.NoShulkerBulletEffectRule;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stops shulker bullets from shoving their target around and from applying
 * levitation. The bullet's damage is left alone -- only the knockback and the
 * levitation effect are dropped.
 */
@Mixin(LivingEntity.class)
public abstract class ShulkerBulletEffectMixin {

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void survivalAid$skipShulkerBulletLevitation(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        if (!NoShulkerBulletEffectRule.survivalAidNoShulkerBulletEffect) {
            return;
        }
        if (effect.getEffect() != MobEffects.LEVITATION) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        DamageSource recent = self.getLastDamageSource();
        boolean fromBullet = recent != null
                && (recent.getDirectEntity() instanceof ShulkerBullet || recent.getEntity() instanceof ShulkerBullet);
        if (source instanceof Shulker || source instanceof ShulkerBullet || fromBullet) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "knockback(DDD)V", at = @At("HEAD"), cancellable = true)
    private void survivalAid$skipShulkerBulletKnockback(double strength, double x, double z, CallbackInfo ci) {
        if (!NoShulkerBulletEffectRule.survivalAidNoShulkerBulletEffect) {
            return;
        }
        DamageSource recent = ((LivingEntity) (Object) this).getLastDamageSource();
        if (recent != null
                && (recent.getDirectEntity() instanceof ShulkerBullet || recent.getEntity() instanceof ShulkerBullet)) {
            ci.cancel();
        }
    }
}
