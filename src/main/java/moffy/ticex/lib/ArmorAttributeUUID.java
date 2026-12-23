package moffy.ticex.lib;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.UUID;

public class ArmorAttributeUUID extends EnumMap<EquipmentSlot, UUID> {

    public ArmorAttributeUUID(UUID helmet, UUID chestplate, UUID leggings, UUID boots) {
        super(EquipmentSlot.class);
        this.put(EquipmentSlot.HEAD, helmet);
        this.put(EquipmentSlot.CHEST, chestplate);
        this.put(EquipmentSlot.LEGS, leggings);
        this.put(EquipmentSlot.FEET, boots);
    }

    @Nullable
    public UUID getByItemStack(ItemStack stack){
        EquipmentSlot slot = stack.getItem().getEquipmentSlot(stack);
        return this.getOrDefault(slot, null);
    }

    @Nullable
    public UUID getByArmorType(ArmorItem.Type armorType){
        return this.getOrDefault(armorType.getSlot(), null);
    }
}
