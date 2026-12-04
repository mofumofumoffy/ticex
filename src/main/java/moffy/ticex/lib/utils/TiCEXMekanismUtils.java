package moffy.ticex.lib.utils;

import mekanism.common.registries.MekanismItems;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import slimeknights.tconstruct.common.TinkerTags;

public class TiCEXMekanismUtils {
    public static Item getAlternativeItem(ItemStack toolStack){
        if(toolStack.getItem() instanceof ArmorItem armorItem){
            return switch (armorItem.getType()){
                case HELMET -> MekanismItems.MEKASUIT_HELMET.get();
                case CHESTPLATE -> MekanismItems.MEKASUIT_BODYARMOR.get();
                case LEGGINGS -> MekanismItems.MEKASUIT_PANTS.get();
                case BOOTS -> MekanismItems.MEKASUIT_BOOTS.get();
            };
        } else if(!toolStack.is(TinkerTags.Items.HARVEST_PRIMARY) && ModList.get().isLoaded("mekaweapons")){
            return TicEXMekanismWeaponsUtils.getAlternativeWeapon(toolStack);
        }
        return MekanismItems.MEKA_TOOL.get();
    }
}
