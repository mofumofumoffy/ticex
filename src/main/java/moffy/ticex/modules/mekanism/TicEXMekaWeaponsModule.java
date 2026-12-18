package moffy.ticex.modules.mekanism;

import meranha.mekaweapons.MekaWeapons;
import moffy.addonapi.AddonModule;
import moffy.ticex.TicEX;
import moffy.ticex.entity.mekanism.MekanicProjectile;
import moffy.ticex.item.CatalystItem;
import moffy.ticex.item.projectile.MekanicShotItem;
import moffy.ticex.registry.TicEXEntities;
import moffy.ticex.registry.TicEXItems;
import moffy.ticex.registry.TicEXRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;

public class TicEXMekaWeaponsModule implements AddonModule {
    @Override
    public void init(FMLJavaModLoadingContext context) {
        TicEXItems.CATALYST_MEKA_TANA = TicEXRegistry.ITEMS_EXTENDED.register("catalyst_mekatana",
                () -> new CatalystItem(MekaWeapons.MEKA_TANA.get())
        );
        TicEXItems.CATALYST_MEKA_BOW = TicEXRegistry.ITEMS_EXTENDED.register("catalyst_mekabow",
                () -> new CatalystItem(MekaWeapons.MEKA_BOW.get())
        );

        TicEXEntities.MEKANIC_PROJECTILE = TicEXRegistry.ENTITIES.register("mekanic", () ->
                EntityType.Builder.<MekanicProjectile>of(MekanicProjectile::new, MobCategory.MISC)
                        .sized(0.5f, 0.5f)
                        .setTrackingRange(10)
                        .setUpdateInterval(20)
                        .setShouldReceiveVelocityUpdates(false)
                        .build(TicEX.MODID + ":mekanic_arrow")
        );
        TicEXItems.MEKANIC_ARROW = TicEXRegistry.ITEMS.register("mekanic_arrow", ()->new MekanicShotItem(new Item.Properties()));

        if(ForgeRegistries.ITEMS instanceof ForgeRegistry<Item> itemForgeRegistry){
            itemForgeRegistry.addAlias(TicEX.getResource("catalyst_meka_tana"), TicEX.getResource("catalyst_mekatana"));
            itemForgeRegistry.addAlias(TicEX.getResource("catalyst_meka_bow"), TicEX.getResource("catalyst_mekabow"));
        }
    }
}
