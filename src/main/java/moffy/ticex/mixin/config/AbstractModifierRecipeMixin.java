package moffy.ticex.mixin.config;

import moffy.ticex.TicEXConfig;
import moffy.ticex.lib.config.ConfigListUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.json.IntRange;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.modifiers.adding.AbstractModifierRecipe;
import slimeknights.tconstruct.library.tools.SlotType;

@Mixin(value = AbstractModifierRecipe.class, remap = false)
public class AbstractModifierRecipeMixin {
    @Unique
    private final String ticex_1_20_1$UPGRADE = "tools/modifiers/upgrade/";

    @Unique
    private final String ticex_1_20_1$ABILITY = "tools/modifiers/ability/";

    @Unique
    private final String ticex_1_20_1$SLOTLESS = "tools/modifiers/slotless/";

    @Unique
    private final String ticex_1_20_1$DEFENSE = "tools/modifiers/defense/";

    @Unique
    private final String ticex_1_20_1$COMPAT = "tools/modifiers/compat/";

    @Inject(method = "<init>", at = @At("RETURN"))
    private void modifyLevel(ResourceLocation id, Ingredient toolRequirement, int maxToolSize, ModifierId result, IntRange level, SlotType.SlotCount slots, boolean allowCrystal, boolean checkTraitLevel, CallbackInfo ci) {
        try {
            if(TicEXConfig.USE_MORE_CONFIG != null && TicEXConfig.USE_MORE_CONFIG.get()){
                ConfigListUtil.getConfiguredValue(
                        TicEXConfig.MODIFIER_CONFIG.get(),
                        (listItem, key) -> {
                            String[] loc = key.split(":");

                            if(loc.length > 1){
                                String nameSpace = loc[0];
                                String path = loc[1];

                                return listItem.equals(nameSpace + ":" + ticex_1_20_1$UPGRADE + path)
                                        || listItem.equals(nameSpace + ":" + ticex_1_20_1$DEFENSE + path)
                                        || listItem.equals(nameSpace + ":" + ticex_1_20_1$ABILITY + path)
                                        || listItem.equals(nameSpace + ":" + ticex_1_20_1$SLOTLESS + path)
                                        || listItem.equals(nameSpace + ":" + ticex_1_20_1$COMPAT + path);
                            }

                            return listItem.equals(key);
                        },
                        id
                ).ifPresent(value -> ((AbstractModifierRecipeAccessor) this).setLevel(new IntRange(1, value)));
            }
        } catch (IllegalStateException ignored){}
    }
}
