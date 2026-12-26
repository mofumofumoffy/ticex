package moffy.ticex.modifier.propeties;

import dan200.computercraft.api.lua.ILuaFunction;
import dan200.computercraft.api.lua.MethodResult;
import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.gear.ModuleData;
import mekanism.api.gear.config.*;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.content.gear.Module;
import mekanism.common.content.gear.ModuleConfigItem;
import moffy.ticex.TicEX;
import moffy.ticex.network.mekanism.ConfigSyncToClientPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LogicalSidedProvider;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

public class MekanicProperty {

    public static BiFunction<Player, ItemStack, Map<String, Object>> getProperties() {
        return (user, stack) -> {
            Map<String, Object> result = new HashMap<>();

            result.put("getMekanismEnergy", getMekanismEnergy(user, stack));
            result.put("getModuleProps", getModuleData(user, stack));
            result.put("setConfigValue", setModuleData(user, stack));
            result.put("getMekanicModuleData", getModuleData(user, stack));
            result.put("setMekanicModuleData", setModuleData(user, stack));

            return result;
        };
    }

    public static ILuaFunction getMekanismEnergy(Player user, ItemStack stack){
        return args -> {
            var strictEnergyHandlerLazyOptional = stack.getCapability(Capabilities.STRICT_ENERGY);
            if(strictEnergyHandlerLazyOptional.isPresent()){
                IStrictEnergyHandler strictEnergyHandler = strictEnergyHandlerLazyOptional.orElseThrow(IllegalStateException::new);
                return MethodResult.of(strictEnergyHandler.getEnergy(0), strictEnergyHandler.getMaxEnergy(0));
            }
            return MethodResult.of();
        };
    }

    @Nullable
    private static Object fromLua(Object newValue, ModuleConfigItem<?> configItem) {
        ModuleConfigData<?> data = configItem.getData();

        if (newValue instanceof Boolean booleanValue && data instanceof ModuleBooleanData) {
            return booleanValue;
        } else if (newValue instanceof Number colorValue && data instanceof ModuleColorData) {
            return (int) colorValue.longValue();
        } else if (newValue instanceof Number numberValue && data instanceof ModuleIntegerData) {
            return numberValue.intValue();
        } else if (data instanceof ModuleEnumData<?> enumData) {
            Enum<?> enumValue = null;
            @SuppressWarnings("unchecked")
            List<Enum<?>> enums = (List<Enum<?>>) enumData.getEnums();

            if(newValue instanceof String enumName) {
                enumValue = enums.stream().filter(e -> e.name().equals(enumName)).findFirst().orElse(null);
            } else if(newValue instanceof Number numberValue) {
                int ordinal = numberValue.intValue();
                if(ordinal < 0 || ordinal >= enums.size()) return null;

                enumValue = enums.get(ordinal);
            }

            return enumValue;

        }

        return null;
    }

    private static Object toLua(Object value) {
        return value instanceof Enum<?> e ? e.name() : value;
    }

    public static ILuaFunction getModuleData(Player user, ItemStack stack) {
        return args -> {
            Map<String, Object> result = new HashMap<>();
            for (IModule<?> moduleInterface : IModuleHelper.INSTANCE.loadAll(stack)) {
                if (moduleInterface instanceof mekanism.common.content.gear.Module<?> module) {
                    Map<String, Object> dataMap = new HashMap<>();
                    List<ModuleConfigItem<?>> configItems = module.getConfigItems();
                    configItems
                            .forEach(configItem -> {
                                dataMap.put(configItem.getName(), toLua(configItem.get()));
                            });
                    result.put(module.getData().getName(), new HashMap<>(dataMap));
                }
            }
            return MethodResult.of(result);
        };
    }

    @SuppressWarnings("unchecked")
    private static <T> void applyConfigValue(Module<?> module, ModuleConfigData<T> configData, int idx, Object value, Player player, ItemStack stack) {
        LogicalSidedProvider.WORKQUEUE.get(LogicalSide.SERVER).execute(() -> {
            configData.set((T) value);
            module.save(null);
            sendUpdatePacket(player, stack, module.getData(), idx, configData, value);
        });
    }

    public static ILuaFunction setModuleData(Player user, ItemStack stack) {
        return args -> {
            String moduleName = args.getString(0);
            String configName = args.getString(1);
            Object newValue = args.get(2);

            if(newValue == null) {
                return MethodResult.of(false);
            }

            for (IModule<?> moduleInterface : IModuleHelper.INSTANCE.loadAll(stack)) {
                if (
                        moduleInterface instanceof Module<?> module &&
                                module.getData().getName().equals(moduleName)
                ) {
                    List<ModuleConfigItem<?>> configItems = module.getConfigItems();
                    for (int i = 0; i < configItems.size(); i++) {
                        ModuleConfigItem<?> configItem = configItems.get(i);
                        if (configItem.getName().equals(configName)) {
                            Object value = fromLua(newValue, configItem);
                            if(value == null) return MethodResult.of(false);

                            applyConfigValue(module, configItem.getData(), i, value, user, stack);
                            return MethodResult.of(true);
                        }
                    }
                    return MethodResult.of(false);
                }
            }
            return MethodResult.of(false);
        };
    }

    public static void sendUpdatePacket(
            Player player,
            ItemStack stack,
            ModuleData<?> moduleData,
            int configDataIndex,
            ModuleConfigData<?> configData,
            Object newValue
    ) {
        if (player instanceof ServerPlayer serverPlayer) {
            TicEX.CHANNEL.send(
                    PacketDistributor.PLAYER.with(() -> serverPlayer),
                    ConfigSyncToClientPacket.create(
                            moduleData,
                            Player.getEquipmentSlotForItem(stack),
                            configDataIndex,
                            configData,
                            newValue
                    )
            );
        }
    }
}
