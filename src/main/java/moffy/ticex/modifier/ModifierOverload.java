package moffy.ticex.modifier;

import dev.shadowsoffire.apotheosis.ench.EnchModule;
import java.util.Map;
import java.util.Map.Entry;
import moffy.ticex.lib.hook.EmbossmentModifierHook;
import moffy.ticex.registry.TicEXModifierHooks;
import moffy.ticex.registry.TicEXModifiers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class ModifierOverload extends NoLevelsModifier implements EmbossmentModifierHook {

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, TicEXModifierHooks.EMBOSSMENT);
    }

    @Override
    public boolean applyItem(EmbossmentContext context, int inputIndex, boolean secondary) {
        boolean result = false;

        ItemStack toolStack = context.getToolStack();
        ItemStack stack = context.getInputStack(inputIndex);

        if (stack.getItem().equals(Items.ENCHANTED_BOOK)) {
            ToolStack tool = ToolStack.from(toolStack);
            Map<Enchantment, Integer> bookEnchantments = EnchantmentHelper.getEnchantments(stack);

            for (Entry<Enchantment, Integer> entry : bookEnchantments.entrySet()) {
                if (toolStack.getEnchantmentLevel(entry.getKey()) > 0) {
                    CompoundTag nbt = toolStack.getOrCreateTag();
                    if (!nbt.contains("Enchantments", Tag.TAG_LIST)) {
                        nbt.put("Enchantments", new ListTag());
                    }

                    ListTag listTag = nbt.getList("Enchantments", Tag.TAG_COMPOUND);
                    ListTag newListTag = new ListTag();
                    for (int i = 0; i < listTag.size(); i++) {
                        CompoundTag enchantmentTag = listTag.getCompound(i);
                        if (
                            enchantmentTag
                                .getString("id")
                                .equals(ForgeRegistries.ENCHANTMENTS.getKey(entry.getKey()).toString())
                        ) {
                            newListTag.add(
                                EnchantmentHelper.storeEnchantment(
                                    ResourceLocation.tryParse(enchantmentTag.getString("id")),
                                    calcEnchLevel(toolStack, entry.getKey(), entry.getValue())
                                )
                            );
                        } else {
                            newListTag.add(enchantmentTag);
                        }
                    }
                    nbt.put("Enchantments", newListTag);
                } else {
                    toolStack.enchant(entry.getKey(), entry.getValue());
                }
                result = true;
                if(tool.getModifierLevel(TicEXModifiers.ENCHANTMENT_SUPPLIER_MODIFIER.get()) < 1){
                    tool.addModifier(TicEXModifiers.ENCHANTMENT_SUPPLIER_MODIFIER.getId(), 1);
                }
            }
        }
        return result;
    }

    protected int calcEnchLevel(ItemStack stack, Enchantment key, int value) {
        int currentLv = EnchantmentHelper.getTagEnchantmentLevel(key, stack);
        int levelCap = EnchModule.getDefaultMax(key);
        if (value == currentLv) {
            return Math.min(value + 1, levelCap);
        }
        return Math.min(Math.max(value, currentLv), levelCap);
    }
}
