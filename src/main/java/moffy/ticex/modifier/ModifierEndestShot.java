package moffy.ticex.modifier;

import committee.nova.mods.avaritia.common.entity.GapingVoidEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

public class ModifierEndestShot extends NoLevelsModifier implements ProjectileHitModifierHook {

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT);
    }

    @Override
    public int getPriority() {
        return 65;
    }

    private static void spawnGapingVoidEntity(@NotNull Projectile projectile, LivingEntity owner, Level level, Direction dir, Vec3 pos) {
        GapingVoidEntity ent = new GapingVoidEntity(level, owner);
        Vec3 offset = new Vec3(dir.getStepX(), dir.getStepY(), dir.getStepZ());

        ent.moveTo(
                pos.x + offset.x * 0.25,
                pos.y + offset.y * 0.25,
                pos.z + offset.z * 0.25,
                projectile.getYRot(),
                0.0F
        );
        level.addFreshEntity(ent);
    }

    @Override
    public boolean onProjectileHitEntity(
            @NotNull ModifierNBT modifiers,
            @NotNull ModDataNBT persistentData,
            @NotNull ModifierEntry modifier,
            @NotNull Projectile projectile,
            @NotNull EntityHitResult hit,
            @Nullable LivingEntity attacker,
            @Nullable LivingEntity target,
            boolean notBlocked
    ) {
        if(!notBlocked) return false;

        if (!projectile.level().isClientSide) {
            if (attacker != null && target != null) {
                Direction dir = target.getDirection();
                Level level = attacker.level();
                Vec3 pos = target.position();

                spawnGapingVoidEntity(projectile, target, level, dir, pos);
            }

            projectile.remove(Entity.RemovalReason.KILLED);
        }

        return false;
    }

    @Override
    public boolean onProjectileHitsBlock(
            @NotNull ModifierNBT modifiers,
            @NotNull ModDataNBT persistentData,
            @NotNull ModifierEntry modifier,
            @NotNull Projectile projectile,
            @NotNull BlockHitResult hit,
            LivingEntity owner
    ) {
        if (!projectile.level().isClientSide) {
            if (owner != null) {
                Direction dir = hit.getDirection();
                Level level = projectile.level();
                Vec3 pos = hit.getLocation();

                spawnGapingVoidEntity(projectile, owner, level, dir, pos);
            }

            projectile.remove(Entity.RemovalReason.KILLED);

        }

        return false;
    }
}
