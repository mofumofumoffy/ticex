package moffy.ticex.mixin.slashblade;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import mods.flammpfeil.slashblade.util.AttackHelper;
import moffy.ticex.lib.AttackContextHolder;
import moffy.ticex.lib.hook.CriticalModifierHook;
import moffy.ticex.lib.hook.DamageSourceModifierHook;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

// @TODO イベント化？

@Mixin(value = AttackHelper.class, remap = false)
public abstract class AttackHelperMixin {

    @Inject(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;calculateTotalDamage(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FZ)D"), require = 0)
    private static void registerContext(LivingEntity attacker, Entity target, float comboRatio, DamageSource customDamageSource, CallbackInfo ci, @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef) {
        ticex_1_20_1$setToolContext(attacker, target, contextHolderRef);
    }

    @Inject(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;F)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;calculateTotalDamage(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FZ)D"), require = 0)
    private static void registerContext$Older(LivingEntity attacker, Entity target, float comboRatio, CallbackInfo ci, @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef) {
        ticex_1_20_1$setToolContext(attacker, target, contextHolderRef);
    }

    @ModifyExpressionValue(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;calculateTotalDamage(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FZ)D"), require = 0)
    private static double invokeCalculateTotalDamage(double damageAmount,
                                            @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef) {
        return ticex_1_20_1$applyAttackDamage(damageAmount, contextHolderRef);
    }

    @ModifyExpressionValue(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;F)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;calculateTotalDamage(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FZ)D"), require = 0)
    private static double invokeCalculateTotalDamage$Older(double damageAmount,
                                                     @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef) {
        return ticex_1_20_1$applyAttackDamage(damageAmount, contextHolderRef);
    }

    @ModifyExpressionValue(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;calculateKnockback(Lnet/minecraft/world/entity/LivingEntity;)F"), require = 0)
    private static float invokeCalculateKnockback(float knockback,
                                        @Local(name = "baseDamage") double baseDamage,
                                        @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef) {
        return ticex_1_20_1$applyKnockback(knockback, baseDamage, contextHolderRef);
    }

    @ModifyExpressionValue(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;F)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;calculateKnockback(Lnet/minecraft/world/entity/LivingEntity;)F"), require = 0)
    private static float invokeCalculateKnockback$Older(float knockback,
                                                  @Local(name = "baseDamage") double baseDamage,
                                                  @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef) {
        return ticex_1_20_1$applyKnockback(knockback, baseDamage, contextHolderRef);
    }


    @WrapOperation(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z", remap = true), require = 0)
    private static boolean invokeHurt(Entity instance,
                                                        DamageSource pSource,
                                                        float pAmount,
                                                        Operation<Boolean> original,
                                                        @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef){
        return ticex_1_20_1$hurtWithModifiedDamageSource(instance, pSource, pAmount, original, contextHolderRef);
    }

    @WrapOperation(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z", remap = true), require = 0)
    private static boolean invokeHurt$Older(Entity instance,
                                      DamageSource pSource,
                                      float pAmount,
                                      Operation<Boolean> original,
                                      @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef){
        return ticex_1_20_1$hurtWithModifiedDamageSource(instance, pSource, pAmount, original, contextHolderRef);
    }

    @Inject(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;handlePostAttackEffects(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;Lmods/flammpfeil/slashblade/util/AttackHelper$FireAspectResult;)V", shift = At.Shift.AFTER), require = 0)
    private static void invokeHandlePostAttackEffects(
            LivingEntity attacker,
            Entity target,
            float comboRatio,
            DamageSource customDamageSource,
            CallbackInfo ci,
            @Local(name = "baseDamage") double baseDamage,
            @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef
                                          ) {
            ticex_1_20_1$applyAttackSuccess(attacker, target, comboRatio, baseDamage, contextHolderRef);
    }

    @Inject(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;F)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;handlePostAttackEffects(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;Lmods/flammpfeil/slashblade/util/AttackHelper$FireAspectResult;)V", shift = At.Shift.AFTER), require = 0)
    private static void invokeHandlePostAttackEffects$Older(
            LivingEntity attacker,
            Entity target,
            float comboRatio,
            CallbackInfo ci,
            @Local(name = "baseDamage") double baseDamage,
            @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef
    ) {
        ticex_1_20_1$applyAttackSuccess(attacker, target, comboRatio, baseDamage, contextHolderRef);
    }

    @Inject(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;handleFailedAttack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;Lmods/flammpfeil/slashblade/util/AttackHelper$FireAspectResult;)V", shift = At.Shift.AFTER), require = 0)
    private static void invokeHandleFailedAttack(
            LivingEntity attacker,
            Entity target,
            float comboRatio,
            DamageSource customDamageSource,
            CallbackInfo ci,
            @Local(name = "baseDamage") double baseDamage,
            @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef) {
        ticex_1_20_1$applyAttackFailed(attacker, target, comboRatio, baseDamage, contextHolderRef);
    }

    @Inject(method = "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;F)V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/util/AttackHelper;handleFailedAttack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;Lmods/flammpfeil/slashblade/util/AttackHelper$FireAspectResult;)V", shift = At.Shift.AFTER), require = 0)
    private static void invokeHandleFailedAttack$Older(
            LivingEntity attacker,
            Entity target,
            float comboRatio,
            CallbackInfo ci,
            @Local(name = "baseDamage") double baseDamage,
            @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef) {
        ticex_1_20_1$applyAttackFailed(attacker, target, comboRatio, baseDamage, contextHolderRef);
    }

    @ModifyExpressionValue(
            method = "calculateTotalDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/entity/player/CriticalHitEvent;getDamageModifier()F")
    )
    private static float modifyToolCritModifier(
            float original,
            @Local(name = "isCritical") boolean isCritical,
            @Local(argsOnly = true) LivingEntity attacker,
            @Local(argsOnly = true) Entity target
    ){
        if(attacker instanceof Player playerAttacker) {
            CriticalModifierHook.CriticalContext criticalContext = CriticalModifierHook.modifyCritical(playerAttacker, target, isCritical, original);
            return criticalContext.criticalModifier();
        }
        return original;
    }

    //This roundabout method is provided because some dual wielding mods apply a mixin to LivingEntity.getMainHandItem().
    @Unique
    private static ItemStack ticex_1_20_1$resolveItemInHand(LivingEntity attacker, InteractionHand hand){
        return hand == InteractionHand.MAIN_HAND ? attacker.getMainHandItem() : attacker.getOffhandItem();
    }

    @Unique
    private static void ticex_1_20_1$setToolContext(LivingEntity attacker, Entity target, LocalRef<AttackContextHolder> contextHolderRef){
        ToolAttackContext context = ToolAttackContext.attacker(attacker)
                .hand(InteractionHand.MAIN_HAND)
                .target(target)
                .cooldown(1)
                .build();
        ItemStack blade = ticex_1_20_1$resolveItemInHand(attacker, context.getHand());
        contextHolderRef.set(new AttackContextHolder(blade, context));
    }

    @Unique
    private static double ticex_1_20_1$applyAttackDamage(double damageAmount, LocalRef<AttackContextHolder> contextHolderRef){
        AttackContextHolder contextHolder = contextHolderRef.get();
        ToolAttackContext context = contextHolder.context();
        ToolStack tool = contextHolder.getTool();
        if(tool != null) {
            double originalDamage = damageAmount;

            for(ModifierEntry entry : tool.getModifiers()){
                damageAmount = entry.getHook(ModifierHooks.MELEE_DAMAGE).getMeleeDamage(tool, entry, context, (float) originalDamage, (float) damageAmount);
            }
        }

        return damageAmount;
    }

    @Unique
    private static float ticex_1_20_1$applyKnockback(float knockback, double baseDamage, LocalRef<AttackContextHolder> contextHolderRef){
        AttackContextHolder contextHolder = contextHolderRef.get();
        ToolAttackContext context = contextHolder.context();
        ToolStack tool = contextHolder.getTool();
        if(tool != null) {
            float originalKnockback = knockback;
            for(ModifierEntry entry : tool.getModifiers()){
                knockback = entry.getHook(ModifierHooks.MELEE_HIT).beforeMeleeHit(tool, entry, context, (float) baseDamage, originalKnockback, knockback);
            }
        }

        return knockback;
    }

    @Unique
    private static boolean ticex_1_20_1$hurtWithModifiedDamageSource(Entity instance,
                                                                     DamageSource pSource,
                                                                     float pAmount,
                                                                     Operation<Boolean> original,
                                                                     LocalRef<AttackContextHolder> contextHolderRef){
        AttackContextHolder contextHolder = contextHolderRef.get();
        ToolAttackContext context = contextHolder.context();
        ToolStack tool = contextHolder.getTool();
        if(tool != null) {
            return original.call(instance, DamageSourceModifierHook.modifyDamageSource(context.getAttacker(), context, pSource), pAmount);
        }
        return original.call(instance, pSource, pAmount);
    }

    @Unique
    private static void ticex_1_20_1$applyAttackSuccess(
            LivingEntity attacker,
            Entity target,
            float comboRatio,
            double baseDamage,
            LocalRef<AttackContextHolder> contextHolderRef
    ) {
        AttackContextHolder contextHolder = contextHolderRef.get();
        ToolAttackContext context = contextHolder.context();
        ToolStack tool = contextHolder.getTool();
        if(tool != null){
            for(ModifierEntry entry : tool.getModifiers()){
                entry.getHook(ModifierHooks.MELEE_HIT).afterMeleeHit(tool, entry, context, (float) baseDamage);
            }
        }
    }

    @Unique
    private static void ticex_1_20_1$applyAttackFailed(
            LivingEntity attacker,
            Entity target,
            float comboRatio,
            @Local(name = "baseDamage") double baseDamage,
            @Share(value = "contextHolder") LocalRef<AttackContextHolder> contextHolderRef) {
        AttackContextHolder contextHolder = contextHolderRef.get();
        ToolAttackContext context = contextHolder.context();
        ToolStack tool = contextHolder.getTool();

        if(tool != null){
            for(ModifierEntry entry : tool.getModifiers()){
                entry.getHook(ModifierHooks.MELEE_HIT).failedMeleeHit(tool, entry, context, (float) baseDamage);
            }
        }
    }
}
