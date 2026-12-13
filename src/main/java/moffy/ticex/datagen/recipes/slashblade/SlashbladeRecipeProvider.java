package moffy.ticex.datagen.recipes.slashblade;

import mods.flammpfeil.slashblade.data.tag.SlashBladeItemTags;
import mods.flammpfeil.slashblade.init.SBItems;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import moffy.ticex.TicEX;
import moffy.ticex.datagen.recipes.ITicEXRecipeHelper;
import moffy.ticex.datagen.recipes.TicEXRecipeProvider;
import moffy.ticex.datagen.recipes.slashblade.builder.ProudSoulAdditionRecipeBuilder;
import moffy.ticex.datagen.recipes.ticex.IEmbossmentToolRecipeHelper;
import moffy.ticex.datagen.recipes.ticex.builder.EmbossmentBuildingRecipeBuilder;
import moffy.ticex.datagen.recipes.ticex.builder.EmbossmentModifierRecipeBuilder;
import moffy.ticex.datagen.recipes.ticex.builder.SingleEmbossmentModifierRecipeBuilder;
import moffy.ticex.lib.TicEXTags;
import moffy.ticex.lib.recipe.ProudSoulAdditionRecipe;
import moffy.ticex.registry.TicEXItems;
import moffy.ticex.registry.TicEXModifiers;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.recipe.ingredient.SizedIngredient;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.registration.CastItemObject;
import slimeknights.tconstruct.library.data.recipe.ICastCreationHelper;
import slimeknights.tconstruct.library.data.recipe.IToolRecipeHelper;
import slimeknights.tconstruct.library.recipe.casting.material.CompositeCastingRecipeBuilder;
import slimeknights.tconstruct.library.recipe.casting.material.MaterialCastingRecipeBuilder;
import slimeknights.tconstruct.library.recipe.partbuilder.PartRecipeBuilder;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;

import java.util.function.Consumer;
import java.util.stream.Stream;

@SuppressWarnings("unused")
public class SlashbladeRecipeProvider implements ITicEXRecipeHelper, ICastCreationHelper, IToolRecipeHelper, IEmbossmentToolRecipeHelper {
    public void buildRecipes(Consumer<FinishedRecipe> pWriter) {
        Consumer<FinishedRecipe> topConsumer = withCondition(
                pWriter,
                modsAvailable(TicEX.getResource("slashblade_compat"))
        );

        // slotless

        if(TicEXModifiers.PROUD_MODIFIER != null) {
            ProudSoulAdditionRecipeBuilder.modifier(TicEXModifiers.PROUD_MODIFIER.getId(), Ingredient.of(SlashBladeItems.PROUDSOUL_TINY.get()))
                    .setAmount(100)
                    .setEnchantmentProbability(0.25f)
                    .setTools(TicEXTags.Items.REFORGED_SLASHBLADE_TOOL)
                    .save(topConsumer, prefix(TicEXModifiers.PROUD_MODIFIER.getId().withSuffix("_tiny"), slotlessFolder));

            ProudSoulAdditionRecipeBuilder.modifier(TicEXModifiers.PROUD_MODIFIER.getId(), Ingredient.of(SlashBladeItems.PROUDSOUL.get()))
                    .setAmount(500)
                    .setEnchantmentProbability(0.5f)
                    .setTools(TicEXTags.Items.REFORGED_SLASHBLADE_TOOL)
                    .save(topConsumer, prefix(TicEXModifiers.PROUD_MODIFIER, slotlessFolder));

            ProudSoulAdditionRecipeBuilder.modifier(TicEXModifiers.PROUD_MODIFIER.getId(), Ingredient.of(SlashBladeItems.PROUDSOUL_INGOT.get()))
                    .setAmount(1000)
                    .setEnchantmentProbability(0.75f)
                    .setTools(TicEXTags.Items.REFORGED_SLASHBLADE_TOOL)
                    .save(topConsumer, prefix(TicEXModifiers.PROUD_MODIFIER.getId().withSuffix("_ingot"), slotlessFolder));
            ProudSoulAdditionRecipeBuilder.modifier(TicEXModifiers.PROUD_MODIFIER.getId(), Ingredient.of(SlashBladeItems.PROUDSOUL_SPHERE.get()))
                    .setAmount(1500)
                    .setTools(TicEXTags.Items.REFORGED_SLASHBLADE_TOOL)
                    .save(topConsumer, prefix(TicEXModifiers.PROUD_MODIFIER.getId().withSuffix("_sphere"), slotlessFolder));
            ProudSoulAdditionRecipeBuilder.modifier(TicEXModifiers.PROUD_MODIFIER.getId(), Ingredient.of(SlashBladeItems.PROUDSOUL_CRYSTAL.get()))
                    .setAmount(2000)
                    .setTools(TicEXTags.Items.REFORGED_SLASHBLADE_TOOL)
                    .save(topConsumer, prefix(TicEXModifiers.PROUD_MODIFIER.getId().withSuffix("_crystal"), slotlessFolder));
            ProudSoulAdditionRecipeBuilder.modifier(TicEXModifiers.PROUD_MODIFIER.getId(), Ingredient.of(SlashBladeItems.PROUDSOUL_TRAPEZOHEDRON.get()))
                    .setTools(TicEXTags.Items.REFORGED_SLASHBLADE_TOOL)
                    .save(topConsumer, prefix(TicEXModifiers.PROUD_MODIFIER.getId().withSuffix("_trapezohedron"), slotlessFolder));
        }

        if(TicEXModifiers.KOSHIRAE_MODIFIER != null) {
            SingleEmbossmentModifierRecipeBuilder.modifier(TicEXModifiers.KOSHIRAE_MODIFIER.getId(), Ingredient.of(TicEXItems.CATALYST_SLASHBLADE))
                    .setTools(TicEXTags.Items.REFORGED_SLASHBLADE_TOOL)
                    .save(topConsumer, prefix(TicEXModifiers.KOSHIRAE_MODIFIER, slotlessFolder));
        }

        // upgrades

        if(TicEXModifiers.KONPAKU_MODIFIER != null) {
            EmbossmentModifierRecipeBuilder.modifier(TicEXModifiers.KONPAKU_MODIFIER.getId())
                    .addInput(SizedIngredient.fromItems(TicEXItems.KONPAKU_CORE.get()))
                    .addEmbossItem(SizedIngredient.fromItems(Items.ENCHANTED_BOOK))
                    .setTools(TicEXTags.Items.REFORGED_SLASHBLADE_TOOL)
                    .setSlots(SlotType.UPGRADE, 1)
                    .save(topConsumer, prefix(TicEXModifiers.KONPAKU_MODIFIER, upgradeFolder));
        }

        // shaped

       if(TicEXItems.KONPAKU_CORE != null) {
           ShapedRecipeBuilder.shaped(RecipeCategory.MISC, TicEXItems.KONPAKU_CORE.get())
                   .define('A', SBItems.proudsoul_tiny)
                   .define('C', TicEXItems.RECONSTRUCTION_CORE.get())
                   .pattern(" A ")
                   .pattern("ACA")
                   .pattern(" A ")
                   .unlockedBy("has_item", TicEXRecipeProvider.has(TicEXItems.RECONSTRUCTION_CORE.get()))
                   .save(topConsumer, prefix(TicEXItems.KONPAKU_CORE, coresFolder));
       }

       // other

        if(TicEXItems.REFORGED_SLASHBLADE != null) {
            EmbossmentBuildingRecipeBuilder.buildingRecipe((IModifiable) TicEXItems.REFORGED_SLASHBLADE.asItem())
                    .outputSize(1)
                    .save(topConsumer, prefix(TicEXItems.REFORGED_SLASHBLADE, buildingFolder));
        }

        if(TicEXItems.SLASHBLADE_BLADE != null) {
            sbCasting(topConsumer, TicEXItems.SLASHBLADE_BLADE, TicEXItems.SLASHBLADE_BLADE_CAST, "slashblade_blade", 4, 4, 4);
        }

        if(TicEXItems.SLASHBLADE_SAYA != null) {
            sbCasting(topConsumer, TicEXItems.SLASHBLADE_SAYA, TicEXItems.SLASHBLADE_SAYA_CAST, "slashblade_saya", 6, 6, 6);
        }

        if(TicEXItems.CATALYST_SLASHBLADE != null) {
            embossmentCasting(topConsumer, TicEXItems.CATALYST_SLASHBLADE.get(), 1, TicEXTags.Items.SLASHBLADE, true,
                    prefix(TicEXItems.CATALYST_SLASHBLADE, partsCastingFolder));
        }
    }

    public void sbCasting(Consumer<FinishedRecipe> topConsumer, ItemObject<ToolPartItem> itemObj, CastItemObject castItem, String pattern, int cost, int partCost, int compositeCost) {
        PartRecipeBuilder.partRecipe(itemObj.get())
                .setCost(cost)
                .setPattern(TicEX.getResource(pattern))
                .setPatternItem(Ingredient.fromValues(Stream.of(
                        new Ingredient.TagValue(TinkerTags.Items.DEFAULT_PATTERNS)
                )))
                .save(topConsumer, prefix(itemObj, partsBuilderFolder));

        partCasting(topConsumer, itemObj.get(), castItem, partCost, compositeCost, partsFolder);
        castCreation(topConsumer, Ingredient.of(itemObj.asItem()), castItem, smelteryCastsFolder, itemObj.getId().getPath());
    }

    public void partCasting(@NotNull Consumer<FinishedRecipe> consumer, @NotNull IMaterialItem part, CastItemObject cast, int cost, int compositeCost, @NotNull String partFolder) {
        String name = this.id(part).getPath();
        String partCasting = partFolder + "casting/";
        MaterialCastingRecipeBuilder.tableRecipe(part)
                .setItemCost(cost)
                .setCast(cast.getMultiUseTag(), false)
                .save(consumer, this.location(partCasting + name + "_gold_cast"));
        MaterialCastingRecipeBuilder.tableRecipe(part)
                .setItemCost(cost)
                .setCast(cast.getSingleUseTag(), true)
                .save(consumer, this.location(partCasting + name + "_sand_cast"));
        CompositeCastingRecipeBuilder.table(part, compositeCost).save(consumer, this.location(partCasting + name + "_composite"));
    }
}
