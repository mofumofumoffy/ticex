package moffy.ticex.lib.utils;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.ILuaFunction;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import moffy.ticex.registry.TicEXModifierHooks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TicEXCCUtils {

    public static Map<String, Object> createEntityMapWithProps(Player player) {
        Map<String, Object> entityMap = createEntityMap(player);

        entityMap.put(
            "getProperties",
            (ILuaFunction) args -> MethodResult.of(gatherProperties(player))
        );
        entityMap.put(
                "getProps",
                (ILuaFunction) args -> MethodResult.of(gatherProperties(player))
        );
        return entityMap;
    }

    public static Map<String, Object> createEntityMap(Entity entity) {
        Map<String, Object> entityMap = new HashMap<>();

        if (entity != null) {
            entityMap.put("name", entity.getDisplayName().getString());
            entityMap.put("uuid", entity.getUUID().toString());
            entityMap.put("pos", new Object[] { entity.position().x, entity.position().y, entity.position().z });
            if(entity instanceof LivingEntity living){
                entityMap.put("health", living.getHealth());
                entityMap.put("maxHealth", living.getMaxHealth());
                entityMap.put("isFallFlying", living.isFallFlying());
                if(living instanceof Player player){
                    entityMap.put("isFlying", player.getAbilities().flying);
                }
            }

            entityMap.put("persistentData", entity.getPersistentData().hashCode());
            entityMap.put("getPersistentData", (ILuaFunction) iArguments -> MethodResult.of(entity.getPersistentData().toString()));
        }

        return entityMap;
    }

    public static Map<String, Object> gatherProperties(Player player) {
        Map<String, Object> result = new HashMap<>();

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            Map<String, Object> properties = new HashMap<>();
            ItemStack stack = player.getItemBySlot(slot);

            if (stack.getItem() instanceof IModifiable) {
                for (ModifierEntry entry : ToolStack.from(stack).getModifierList()) {
                    Map<String, Object> gatheredProps = entry.getHook(TicEXModifierHooks.PROPERTY_PROVIDER).getPropertyProvider().apply(player, stack);
                    gatheredProps.forEach((name, function) -> {
                        if(function instanceof ILuaFunction luaFunction){
                            properties.put(name, new ILuaFunction() {
                                @Override
                                public @NotNull MethodResult call(@NotNull IArguments iArguments) throws LuaException {
                                    if(ItemStack.isSameItem(player.getItemBySlot(slot), stack)){
                                        return luaFunction.call(iArguments);
                                    }
                                    throw new LuaException("Equipment is not available");
                                }
                            });
                        }
                    });
                }
            }

            result.put(slot.getName(), properties);
        }

        if (ModList.get().isLoaded("curios")) {
            List<ItemStack> curioStacks = TicEXCuriosUtils.getAllToolStackInCurios(player, curioStack ->
                curioStack.getItem() instanceof IModifiable
            );
            curioStacks
                .forEach(curioStack -> {
                    Map<String, Object> properties = new HashMap<>();
                    for (ModifierEntry entry : ToolStack.from(curioStack).getModifierList()) {
                        Map<String, Object> gatheredProps = entry.getHook(TicEXModifierHooks.PROPERTY_PROVIDER).getPropertyProvider().apply(player, curioStack);
                        gatheredProps.forEach((name, function) -> {
                            if(function instanceof ILuaFunction luaFunction){
                                properties.put(name, new ILuaFunction() {
                                    @Override
                                    public @NotNull MethodResult call(@NotNull IArguments iArguments) throws LuaException {
                                        if(TicEXCuriosUtils.getEquipmentSlotNameInCurios(player, curioStack) != null){
                                            return luaFunction.call(iArguments);
                                        }
                                        throw new LuaException("Equipment is not available");
                                    }
                                });
                            }
                        });
                    }
                    result.put(TicEXCuriosUtils.getEquipmentSlotNameInCurios(player, curioStack), properties);
                });
        }

        return result;
    }
}
