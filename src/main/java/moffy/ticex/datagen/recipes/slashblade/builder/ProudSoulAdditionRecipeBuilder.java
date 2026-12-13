package moffy.ticex.datagen.recipes.slashblade.builder;

import moffy.ticex.lib.recipe.ProudSoulAdditionRecipe;
import moffy.ticex.lib.recipe.loadable.ProudSoulInfo;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.modifiers.adding.AbstractModifierRecipeBuilder;

import java.util.function.Consumer;

public final class ProudSoulAdditionRecipeBuilder extends AbstractModifierRecipeBuilder<ProudSoulAdditionRecipeBuilder> {
    private final Ingredient proudSoulType;
    private int amount = 0;
    private int refineBonus = 0;
    private int killCountBonus = 0;
    private float enchantmentProbability = 0f;

    public static ProudSoulAdditionRecipeBuilder modifier(ModifierId result, Ingredient proudSoulType){
        return new ProudSoulAdditionRecipeBuilder(result, proudSoulType);
    }

    private ProudSoulAdditionRecipeBuilder(ModifierId result, Ingredient proudSoulType) {
        super(result);
        this.proudSoulType = proudSoulType;
    }

    public ProudSoulAdditionRecipeBuilder setAmount(int amount){
        this.amount = amount;
        return this;
    }

    public ProudSoulAdditionRecipeBuilder setRefineBonus(int refineBonus) {
        this.refineBonus = refineBonus;
        return this;
    }

    public ProudSoulAdditionRecipeBuilder setKillCountBonus(int killCountBonus) {
        this.killCountBonus = killCountBonus;
        return this;
    }

    public ProudSoulAdditionRecipeBuilder setEnchantmentProbability(float enchantmentProbability) {
        this.enchantmentProbability = enchantmentProbability;
        return this;
    }

    @Override
    public void save(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
        ResourceLocation advancementId = this.buildOptionalAdvancement(id, "modifiers");
        consumer.accept(new LoadableFinishedRecipe<>(
                new ProudSoulAdditionRecipe(id, proudSoulType, tools, maxToolSize, new ProudSoulInfo(amount, refineBonus, killCountBonus, enchantmentProbability)),
                ProudSoulAdditionRecipe.LOADER,
                advancementId));
    }
}
