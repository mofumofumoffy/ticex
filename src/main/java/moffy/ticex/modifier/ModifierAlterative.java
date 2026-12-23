package moffy.ticex.modifier;

import com.hollingsworth.arsnouveau.api.perk.*;
import com.hollingsworth.arsnouveau.api.util.PerkUtil;
import com.hollingsworth.arsnouveau.common.perk.RepairingPerk;
import moffy.ticex.lib.ArmorAttributeUUID;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.UUID;
import java.util.function.BiConsumer;

public class ModifierAlterative extends Modifier implements InventoryTickModifierHook, AttributesModifierHook {
    public static final ArmorAttributeUUID MAX_MANA_UUID = new ArmorAttributeUUID(
            UUID.fromString("c6fd022c-8b76-449a-8fb5-a6431f6bb799"),
            UUID.fromString("aeaba0c3-731c-4f5d-8f48-333a3faf90f5"),
            UUID.fromString("9404a711-ec6f-4f45-b72c-abc7bf926f69"),
            UUID.fromString("cdc9ded1-1dbb-4283-bdfd-f03ea3f6c075")
    );
    public static final ArmorAttributeUUID MANA_REGEN_UUID = new ArmorAttributeUUID(
            UUID.fromString("d6ceeb73-f1c4-424a-a782-48732503e036"),
            UUID.fromString("7c1169bb-85d4-420f-aab6-9617f7613b92"),
            UUID.fromString("a9ed3a08-cf0d-4f19-b54d-f5cd4bb1ea06"),
            UUID.fromString("ce0d846b-6434-4571-a173-16c8ef95d2f3")
    );

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK, ModifierHooks.ATTRIBUTES);
    }

    @Override
    public void addAttributes(IToolStackView iToolStackView, ModifierEntry modifierEntry, EquipmentSlot equipmentSlot, BiConsumer<Attribute, AttributeModifier> biConsumer) {
        if(iToolStackView instanceof ToolStack toolStack){
            ItemStack stack = toolStack.createStack();
            IPerkHolder<ItemStack> perkHolder = PerkUtil.getPerkHolder(stack);
            if (perkHolder != null) {
                biConsumer.accept(PerkAttributes.MAX_MANA.get(), new AttributeModifier(MAX_MANA_UUID.getByItemStack(stack), "max_mana_armor", 30 * (perkHolder.getTier() + 1), AttributeModifier.Operation.ADDITION));
                biConsumer.accept(PerkAttributes.MANA_REGEN_BONUS.get(), new AttributeModifier(MANA_REGEN_UUID.getByItemStack(stack), "mana_regen_armor", perkHolder.getTier() + 1, AttributeModifier.Operation.ADDITION));
                for (PerkInstance perkInstance : perkHolder.getPerkInstances()) {
                    IPerk perk = perkInstance.getPerk();
                    perk.getModifiers(equipmentSlot, stack, perkInstance.getSlot().value).forEach(biConsumer);
                }
            }
        }
    }

    @Override
    public void onInventoryTick(IToolStackView iToolStackView, ModifierEntry modifierEntry, Level level, LivingEntity livingEntity, int i, boolean b, boolean b1, ItemStack stack) {
        if (level.isClientSide())
            return;
        if(livingEntity instanceof Player player){
            RepairingPerk.attemptRepair(stack, player);
            IPerkHolder<ItemStack> perkHolder = PerkUtil.getPerkHolder(stack);
            if (perkHolder == null)
                return;
            for (PerkInstance instance : perkHolder.getPerkInstances()) {
                if (instance.getPerk() instanceof ITickablePerk tickablePerk) {
                    tickablePerk.tick(stack, level, player, instance);
                }
            }
        }
    }
}
