package moffy.ticex.lib.recipe;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import mods.flammpfeil.slashblade.SlashBladeConfig;
import mods.flammpfeil.slashblade.init.SBItems;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import moffy.ticex.lib.recipe.loadable.ProudSoulInfo;
import moffy.ticex.lib.utils.TicEXSBUtils;
import moffy.ticex.lib.utils.TicEXUtils;
import moffy.ticex.registry.TicEXModifiers;
import moffy.ticex.registry.TicEXRecipeSerializers;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.recipe.ingredient.SizedIngredient;
import slimeknights.tconstruct.library.json.IntRange;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.modifiers.adding.AbstractModifierRecipe;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IncrementalModifierRecipe;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.*;

public class ProudSoulAdditionRecipe  extends AbstractModifierRecipe {
    private final Ingredient proudsoulType;
    private final ProudSoulInfo result;

    private List<List<ItemStack>> slotCache;

    private static final Random RANDOM = new Random();

    public static final LoadableField<ProudSoulInfo, ProudSoulAdditionRecipe> PROUDSOUL_RESULT_FIELD = ProudSoulInfo.Loader.INSTANCE.defaultField("result", r -> r.result);

    public static final RecordLoadable<ProudSoulAdditionRecipe> LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(),
            IngredientLoadable.DISALLOW_EMPTY.requiredField("proudsoul", r -> r.proudsoulType),
            TOOLS_FIELD,
            MAX_TOOL_SIZE_FIELD,
            PROUDSOUL_RESULT_FIELD,
            ProudSoulAdditionRecipe::new
    );

    public ProudSoulAdditionRecipe(ResourceLocation id,
                                   Ingredient proudsoulType,
                                   Ingredient toolRequirement,
                                   int maxToolSize,
                                   ProudSoulInfo result) {
        super(id, toolRequirement, maxToolSize, TicEXModifiers.PROUD_MODIFIER.getId(), new IntRange(1,1), null, false, false);
        this.proudsoulType = proudsoulType;
        this.result = result;
    }

    @Override
    public boolean matches(@NotNull ITinkerStationContainer container, @NotNull Level level) {
        if (!this.toolRequirement.test(container.getTinkerableStack())) {
            return false;
        }
        return IncrementalModifierRecipe.containsOnlyIngredient(container, proudsoulType);
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return TicEXRecipeSerializers.PROUDSOUL_ADDITION_RECIPE_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inv, @NotNull RegistryAccess registryAccess) {
        ToolStack tool = inv.getTinkerable();
        ModifierId modifier = TicEXModifiers.PROUD_MODIFIER.getId();

        var commonError = this.validatePrerequisites(tool);
        if (commonError != null) {
            return RecipeResult.failure(commonError);
        } else {

            tool = tool.copy();

            if (tool.getModifierLevel(modifier) > 0) {
                tool.removeModifier(TicEXModifiers.PROUD_MODIFIER.getId(), tool.getModifierLevel(modifier));
            }

            Component error = tool.tryValidate();
            if (error != null) {
                return RecipeResult.failure(error);
            }

            tool.getModifierLevel(modifier);

            ItemStack resultStack = tool.createStack();


            for (int i = 0; i < inv.getInputCount(); i++) {
                ItemStack input = inv.getInput(i);

                int enchantmentLevel = input.getEnchantmentValue();
                int refineLimit = Math.max(10, enchantmentLevel);

                if (input.isEnchanted()) {
                    for (Map.Entry<Enchantment, Integer> enchantmentEntry : input.getAllEnchantments().entrySet()) {
                        if (TicEXSBUtils.disallowedEnchantments.contains(enchantmentEntry.getKey())) {
                            return RecipeResult.failure(Component.translatable("recipe.ticex.not_allowed_enchantment_slashblade"));
                        }
                        for(int j = 0; j < input.getCount(); j++){
                            var probability = this.result.enchantmentProbability();
                            if (RANDOM.nextFloat() <= probability) {
                                TicEXSBUtils.applyEnchantment(resultStack, enchantmentEntry.getKey(), enchantmentEntry.getValue());
                            }
                        }
                    }
                }

                TicEXUtils.capabilityIfPresent(resultStack, ItemSlashBlade.BLADESTATE, s -> {
                    s.deserializeNBT(resultStack.getOrCreateTag().getCompound("bladeState"));
                    int proudSoulAmount = result.amount();
                    if(proudSoulAmount < 1 && SlashBladeConfig.TRAPEZOHEDRON_MAX_REFINE != null){
                        proudSoulAmount = SlashBladeConfig.TRAPEZOHEDRON_MAX_REFINE.get();
                    }
                    s.setProudSoulCount(s.getProudSoulCount() + input.getCount() * Math.min(5000, proudSoulAmount));

                    if (input.hasTag()) {
                        CompoundTag nbt = input.getTag();
                        if (Objects.requireNonNull(nbt).contains("SpecialAttackType")) {
                            s.setSlashArtsKey(ResourceLocation.tryParse(nbt.getString("SpecialAttackType")));
                        } else if (nbt.contains("SpecialEffectType")) {
                            s.addSpecialEffect(ResourceLocation.tryParse(nbt.getString("SpecialEffectType")));
                        }
                    }

                    if (s.getRefine() < refineLimit) {
                        s.setRefine(Math.min(refineLimit, s.getRefine() + input.getCount()) + result.refineBonus());
                        s.setKillCount(s.getKillCount() + result.killCountBonus());

                        if (s.getRefine() < 200) s.setMaxDamage(s.getMaxDamage() + 1);
                    }

                    resultStack.getOrCreateTag().put("bladeState", s.serializeNBT());
                });
            }


            return LazyToolStack.success(resultStack);
        }

    }

    @Override
    public int getInputCount() {
        return getInputs().size();
    }

    private List<List<ItemStack>> getInputs() {
        if (slotCache == null) {
            ImmutableList.Builder<List<ItemStack>> builder = ImmutableList.builder();

            // fill extra item slots
            List<ItemStack> items = Arrays.asList(proudsoulType.getItems());

            builder.add(items);
            slotCache = builder.build();
        }
        return slotCache;
    }

    @Override
    public @NotNull List<ItemStack> getDisplayItems(int slot) {
        List<List<ItemStack>> inputs = getInputs();
        if (slot >= 0 && slot < inputs.size()) {
            return inputs.get(slot);
        }
        return Collections.emptyList();
    }
}
