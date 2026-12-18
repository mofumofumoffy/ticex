package moffy.ticex.item;

import moffy.ticex.lib.CatalystMaterialStatsType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;

public class CatalystItem extends ToolPartItem {

    private final String originalItemDescriptionId;

    public CatalystItem(String specPath){
        super(new Item.Properties(), CatalystMaterialStatsType.getOrMakeType("catalyst_"+specPath).getId());
        this.originalItemDescriptionId = "itemtype.ticex."+specPath;
    }

    public CatalystItem(String specPath, ArmorItem.Type type, Item originalItem) {
        super(new Item.Properties(), CatalystMaterialStatsType.getOrMakeType("catalyst_"+specPath, type).getId());
        this.originalItemDescriptionId = originalItem.getDescriptionId();
    }

    public CatalystItem(Item originalItem) {
        super(new Item.Properties(), CatalystMaterialStatsType.getOrMakeType("catalyst_"+getItemNamePath(originalItem)).getId());
        this.originalItemDescriptionId = originalItem.getDescriptionId();
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return Component.translatable("itemtype.ticex.catalyst").append(" - ").append(Component.translatable(this.originalItemDescriptionId)).withStyle(ChatFormatting.AQUA);
    }

    protected static String getItemNamePath(Item item){
        return BuiltInRegistries.ITEM.getKey(item).getPath();
    }
}
