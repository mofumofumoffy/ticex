package moffy.ticex.modifier;

import moffy.ticex.TicEX;
import moffy.ticex.lib.hook.CriticalModifierHook;
import moffy.ticex.lib.hook.ProvidePropertyModifierHook;
import moffy.ticex.registry.TicEXModifierHooks;
import moffy.ticex.modifier.propeties.DeflectionProperty;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiFunction;

public class ModifierDeflection extends NoLevelsModifier implements MeleeDamageModifierHook, ProjectileHitModifierHook, ProvidePropertyModifierHook {

    public static final ResourceLocation DEFLECTION_DISABLED = TicEX.getResource("deflection_disabled");

    public static AtomicBoolean firstHurt = new AtomicBoolean(false);

    @Override
    public int getPriority() {
        return 1000;
    }

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE, ModifierHooks.PROJECTILE_HIT, TicEXModifierHooks.PROPERTY_PROVIDER);
    }

    @Override
    public float getMeleeDamage(
        IToolStackView tool,
        ModifierEntry modifierEntry,
        ToolAttackContext context,
        float baseDamage,
        float damage
    ) {
        if (!context.isExtraAttack() && !tool.getPersistentData().getBoolean(DEFLECTION_DISABLED) && firstHurt.compareAndSet(false, true)) {
            LivingEntity target = context.getLivingTarget();
            Player attacker = context.getPlayerAttacker();

            if(target instanceof Player && target.getServer() != null && !target.getServer().isPvpAllowed()){
                firstHurt.set(false);
                return 0;
            }

            if (target != null && attacker != null) {
                for (ModifierEntry toolEntry : tool.getModifierList()) {
                    var hook = toolEntry.getHook(ModifierHooks.MELEE_HIT);
                    hook.beforeMeleeHit(tool, modifierEntry, context, damage, 0, 0);
                }

                for (ModifierEntry toolEntry : tool.getModifierList()) {
                    var hook = toolEntry.getHook(ModifierHooks.MELEE_HIT);
                    hook.afterMeleeHit(tool, modifierEntry, context, damage);
                }

                if(target.getHealth() <= 0){
                    firstHurt.set(false);
                    return 0;
                }

                float modifier = CriticalModifierHook.modifyCritical(attacker, target, false, 1.0f).criticalModifier();
                float absoluteHealth = target.getHealth() - damage * modifier;

                if (target.level() instanceof ServerLevel serverLevel) {
                    target.setHealth(absoluteHealth);
                    if(absoluteHealth <= 0f){
                        target.die(
                            new DamageSource(
                                    attacker.level()
                                    .registryAccess()
                                    .registryOrThrow(Registries.DAMAGE_TYPE)
                                    .getHolderOrThrow(DamageTypes.GENERIC)
                            )
                        );

                        int reward = target.getExperienceReward();
                        if (reward > 0) {
                            target
                                .level()
                                .addFreshEntity(
                                    new ExperienceOrb(target.level(), target.getX(), target.getY(), target.getZ(), reward)
                                );
                        }

                        serverLevel.broadcastEntityEvent(target, (byte) 3);
                    }
                }

            }
            firstHurt.set(false);
            return 0;
        }
        return damage;
    }

    @Override
    public boolean onProjectileHitEntity(
        ModifierNBT modifiers,
        ModDataNBT persistentData,
        ModifierEntry modifier,
        Projectile projectile,
        EntityHitResult hit,
        LivingEntity attacker,
        LivingEntity target,
        boolean notBlocked
    ) {
        for (ModifierEntry toolEntry : modifiers.getModifiers()) {
            if (!toolEntry.matches(this) && !persistentData.getBoolean(DEFLECTION_DISABLED)) {
                toolEntry
                    .getHook(ModifierHooks.PROJECTILE_HIT)
                    .onProjectileHitEntity(modifiers, persistentData, modifier, projectile, hit, attacker, target, notBlocked);
            }
        }
        return false;
    }

    @Override
    public BiFunction<Player, ItemStack, Map<String, Object>> getPropertyProvider() {
        return DeflectionProperty.getProperties();
    }
}
