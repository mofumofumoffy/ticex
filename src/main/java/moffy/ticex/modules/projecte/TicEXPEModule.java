package moffy.ticex.modules.projecte;

import moffy.addonapi.AddonModule;
import moffy.ticex.TicEX;
import moffy.ticex.event.TicEXPEEvent;
import moffy.ticex.item.CatalystItem;
import moffy.ticex.item.modifiable.ModifiableGemArmor;
import moffy.ticex.lib.CatalystMaterialStatsType;
import moffy.ticex.modifier.*;
import moffy.ticex.registry.TicEXRegistry;
import moffy.ticex.registry.TicEXItems;
import moffy.ticex.registry.TicEXModifiers;
import moffy.ticex.registry.TicEXToolDefinitions;
import moze_intel.projecte.gameObjs.registries.PEItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;

public class TicEXPEModule implements AddonModule {

    @Override
    public void init(FMLJavaModLoadingContext context) {
        TicEXToolDefinitions.SINGULAR_GEM_DEFINITION = ModifiableArmorMaterial.create(
                TicEX.getResource("singular_gem"),
                SoundEvents.ARMOR_EQUIP_NETHERITE
        );

        TicEXItems.SINGULAR_GEM_ARMOR = TicEXRegistry.ITEMS_EXTENDED.registerEnum(
                "singular_gem",
                ArmorItem.Type.values(),
                type ->
                        new ModifiableGemArmor(
                                type,
                                1,
                                new Item.Properties().fireResistant()
                        )
        );

        TicEXItems.CATALYST_GEM = TicEXRegistry.ITEMS_EXTENDED.registerEnum(
                "catalyst_gem",
                ArmorItem.Type.values(),
                type ->
                        new CatalystItem(switch (type){
                            case HELMET -> PEItems.GEM_HELMET.get();
                            case CHESTPLATE -> PEItems.GEM_CHESTPLATE.get();
                            case LEGGINGS -> PEItems.GEM_LEGGINGS.get();
                            case BOOTS -> PEItems.GEM_BOOTS.get();
                        })
        );

        TicEXModifiers.CLUSTER_MODIFIER = TicEXRegistry.MODIFIERS.register("cluster", ModifierCluster::new);
        TicEXModifiers.ABYSSAL_MODIFIER = TicEXRegistry.MODIFIERS.register("abyssal", ModifierAbyssal::new);
        TicEXModifiers.INFERNAL_MODIFIER = TicEXRegistry.MODIFIERS.register("infernal", ModifierInfernal::new);
        TicEXModifiers.GRAVITY_MODIFIER = TicEXRegistry.MODIFIERS.register("gravity", ModifierGravitiy::new);
        TicEXModifiers.HURRICANE_MODIFIER = TicEXRegistry.MODIFIERS.register("hurricane", ModifierHurricane::new);

        MinecraftForge.EVENT_BUS.addListener(TicEXPEEvent::onJump);
        MinecraftForge.EVENT_BUS.addListener(TicEXPEEvent::onPlayerTick);
    }
}
