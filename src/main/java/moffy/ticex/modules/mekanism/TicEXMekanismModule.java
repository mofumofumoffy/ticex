package moffy.ticex.modules.mekanism;

import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registries.MekanismItems;
import mekanism.common.registries.MekanismModules;
import mekanism.generators.common.registries.GeneratorsModules;
import moffy.addonapi.AddonModule;
import moffy.ticex.TicEX;
import moffy.ticex.caps.mekanism.MekToolCapabilityProvider;
import moffy.ticex.caps.mekanism.RadiationShieldingCapabilityProvider;
import moffy.ticex.client.CustomTinkerRenders;
import moffy.ticex.client.modules.mekanism.MekaPlateModelCache;
import moffy.ticex.client.modules.mekanism.MekanicArmorModelProvider;
import moffy.ticex.client.modules.mekanism.MekanicArmorQuadCache;
import moffy.ticex.event.TicEXMekanismEvent;
import moffy.ticex.item.CatalystItem;
import moffy.ticex.item.cores.ItemReconstCore;
import moffy.ticex.item.modifiable.ModifiableMekaSuitArmor;
import moffy.ticex.item.modifiable.ModifiableMekaTool;
import moffy.ticex.lib.CatalystMaterialStatsType;
import moffy.ticex.lib.utils.TicEXMekanismWeaponsUtils;
import moffy.ticex.modifier.ModifierMekanic;
import moffy.ticex.registry.TicEXRegistry;
import moffy.ticex.network.TicEXPacketID;
import moffy.ticex.network.mekanism.ConfigSyncToClientPacket;
import moffy.ticex.registry.TicEXItems;
import moffy.ticex.registry.TicEXModifiers;
import moffy.ticex.registry.TicEXToolDefinitions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import slimeknights.tconstruct.library.tools.capability.ToolCapabilityProvider;
import slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;

public class TicEXMekanismModule implements AddonModule {

    public static BlockDeferredRegister BLOCKS;
    public static TileEntityTypeDeferredRegister TILE_ENTITY_TYPES;

    @Override
    public void init(FMLJavaModLoadingContext context) {

        IEventBus bus = context.getModEventBus();
        Item.Properties PROPS = new Item.Properties();

        ToolCapabilityProvider.register(MekToolCapabilityProvider::new);
        ToolCapabilityProvider.register(RadiationShieldingCapabilityProvider::new);

        TicEXToolDefinitions.MEKAPLATE_DEFINITION = ModifiableArmorMaterial.create(
                TicEX.getResource("mekaplate"),
                SoundEvents.ARMOR_EQUIP_NETHERITE
        );

        TicEXToolDefinitions.MEKA_TOOL_DEFINITION = ToolDefinition.create(
                TicEX.getResource("meka_edge")
        );

        TicEXItems.RADIATION_SHELDING_CORE = TicEXRegistry.ITEMS.register("radiation_shielding_core", () ->
                new ItemReconstCore(PROPS, "radiation_shielding")
        );

        TicEXItems.MEKAPLATE_ARMOR = TicEXRegistry.ITEMS_EXTENDED.registerEnum(
                "mekaplate",
                ArmorItem.Type.values(),
                type ->
                        new ModifiableMekaSuitArmor(type, new Item.Properties().stacksTo(1))
        );

        TicEXItems.CATALYST_MEKASUIT = TicEXRegistry.ITEMS_EXTENDED.registerEnum(
                "catalyst_mekasuit",
                ArmorItem.Type.values(),
                type -> new CatalystItem("mekasuit", type, switch (type){
                    case HELMET -> MekanismItems.MEKASUIT_HELMET.get();
                    case CHESTPLATE -> MekanismItems.MEKASUIT_BODYARMOR.get();
                    case LEGGINGS -> MekanismItems.MEKASUIT_PANTS.get();
                    case BOOTS -> MekanismItems.MEKASUIT_BOOTS.get();
                })
        );

        TicEXItems.MEKA_EDGE = TicEXRegistry.ITEMS_EXTENDED.register("meka_tool",
                () -> new ModifiableMekaTool(new Item.Properties().stacksTo(1))
        );

        TicEXItems.CATALYST_MEKA_TOOL = TicEXRegistry.ITEMS_EXTENDED.register("catalyst_meka_tool",
                () -> new CatalystItem(MekanismItems.MEKA_TOOL.get())
        );

        TicEXModifiers.MEKANIC_MODIFIER = TicEXRegistry.MODIFIERS.register("mekanic", ModifierMekanic::new);
        TicEXModifiers.RADIATION_SHIELDING_MODIFIER = TicEXRegistry.MODIFIERS.registerDynamic("radiation_shielding");

        BLOCKS = new BlockDeferredRegister(TicEX.MODID);
        TILE_ENTITY_TYPES = new TileEntityTypeDeferredRegister(TicEX.MODID);

        MinecraftForge.EVENT_BUS.register(new TicEXMekanismEvent());
        bus.addListener(TicEXMekanismEvent::onRegisterCaps);
        MinecraftForge.EVENT_BUS.addListener(TicEXMekanismEvent::getBreakSpeed);
        MinecraftForge.EVENT_BUS.addListener(TicEXMekanismEvent::onEntityAttack);
        MinecraftForge.EVENT_BUS.addListener(TicEXMekanismEvent::onLivingHurt);
        MinecraftForge.EVENT_BUS.addListener(TicEXMekanismEvent::onTick);
        MinecraftForge.EVENT_BUS.addListener(TicEXMekanismEvent::onModifyAttribute);
        MinecraftForge.EVENT_BUS.addListener(TicEXMekanismEvent::onLivingJump);

        TicEX.CHANNEL.messageBuilder(ConfigSyncToClientPacket.class, TicEXPacketID.MEK_CONFIG_SYNC)
                .encoder(ConfigSyncToClientPacket::encode)
                .decoder(ConfigSyncToClientPacket::new)
                .consumerMainThread(ConfigSyncToClientPacket::handle)
                .add();

        TicEXMekanismModule.BLOCKS.register(bus);
        TicEXMekanismModule.TILE_ENTITY_TYPES.register(bus);

        if(ModList.get().isLoaded("mekaweapons")){
            TicEXMekanismWeaponsUtils.register();
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void initClient(FMLJavaModLoadingContext context) {
        CustomTinkerRenders.EXTRA_ARMOR_MODELS.addModel(TicEXModifiers.MEKANIC_MODIFIER.getId(), MekanicArmorModelProvider::new);

        IEventBus bus = context.getModEventBus();
        MinecraftForge.EVENT_BUS.addListener(TicEXMekanismEvent::handleItemToolTip);
        MinecraftForge.EVENT_BUS.addListener(TicEXMekanismEvent::onClientTick);
        bus.addListener(TicEXMekanismEvent::onLoadAdditionalModel);
        bus.addListener(TicEXMekanismEvent::onModelBake);
        bus.addListener(TicEXMekanismEvent::registerRenderers);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void clientSetup(FMLClientSetupEvent event) {
        MekaPlateModelCache.INSTANCE.registerMekaSuitModuleModel(
            TicEX.getResource("models/entity/modifiable_mekasuit_modules.obj")
        );

        MekanicArmorQuadCache.registerModule(
            "jetpack",
            MekanismModules.JETPACK_UNIT,
            EquipmentSlot.CHEST,
            entity -> true
        );
        MekanicArmorQuadCache.registerModule(
            "modulator",
            MekanismModules.GRAVITATIONAL_MODULATING_UNIT,
            EquipmentSlot.CHEST,
            entity -> true
        );
        MekanicArmorQuadCache.registerModule(
            "elytra",
            MekanismModules.ELYTRA_UNIT,
            EquipmentSlot.CHEST,
            LivingEntity::isFallFlying
        );
        if(ModList.get().isLoaded("mekanismgenerators")){
            MekanicArmorQuadCache.registerModule(
                    "solar_helmet",
                    GeneratorsModules.SOLAR_RECHARGING_UNIT,
                    EquipmentSlot.HEAD,
                    entity -> true
            );
        }
    }
}
