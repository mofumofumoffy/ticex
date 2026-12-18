package moffy.ticex.mixin.mekanism;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import meranha.mekaweapons.MekaWeaponsUtils;
import moffy.ticex.lib.utils.TiCEXMekanismUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

@Pseudo
@Mixin(value = MekaWeaponsUtils.class, remap = false)
public class MekaWeaponsUtilsMixin {
    @Inject(
            method = "getBaseDamage",
            at = @At("RETURN"),
            cancellable = true)
    private static void modifyToolItemDamage(ItemStack stack, CallbackInfoReturnable<Integer> cir){
        if(stack.getItem() instanceof IModifiable){
            cir.setReturnValue(Math.round(ToolStack.from(stack).getStats().get(ToolStats.ATTACK_DAMAGE)));
        }
    }

    @WrapOperation(
            method = "getBaseEnergyUsage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;", remap = true)
    )
    private static Item modifyToolItemEnergy(ItemStack instance, Operation<Item> original){
        if(instance.getItem() instanceof IModifiable){
            return TiCEXMekanismUtils.getAlternativeItem(instance);
        }
        return original.call(instance);
    }
}
