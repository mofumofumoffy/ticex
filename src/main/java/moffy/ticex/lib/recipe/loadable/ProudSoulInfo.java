package moffy.ticex.lib.recipe.loadable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.util.typed.TypedMap;
import slimeknights.tconstruct.library.json.IntRange;

import java.util.function.BiFunction;
import java.util.function.Function;

public record ProudSoulInfo(
        int amount,
        int refineBonus,
        int killCountBonus,
        float enchantmentProbability
){
    public ProudSoulInfo(){
        this(0, 0, 0, 0f);
    }

    public static final class Loader implements Loadable<ProudSoulInfo>{
        public static Loader INSTANCE = new Loader();

        @Override
        public @NotNull ProudSoulInfo convert(JsonElement jsonElement, String key, TypedMap typedMap) {
            if(jsonElement.isJsonObject()){
                JsonObject jsonObject = jsonElement.getAsJsonObject();

                int amount = getOrElse(jsonObject, "amount", GsonHelper::getAsInt, 0);
                int refineBonus = getOrElse(jsonObject, "refine_bonus", GsonHelper::getAsInt, 0);
                int killCountBonus = getOrElse(jsonObject, "killcount_bonus", GsonHelper::getAsInt, 0);
                float enchantmentProbability = getOrElse(jsonObject, "enchantment_probability", GsonHelper::getAsFloat, 0f);

                return new ProudSoulInfo(amount, refineBonus, killCountBonus, enchantmentProbability);
            }
            throw new JsonSyntaxException("result must be an object{amount?:int, refine_bonus?:int, killcount_bonus?:int, enchantment_probability?:float}");
        }

        @Override
        public @NotNull JsonElement serialize(ProudSoulInfo proudSoulInfo) {
            JsonObject object = new JsonObject();
            if(proudSoulInfo.amount > 0){
                object.addProperty("amount", proudSoulInfo.amount);
            }
            if(proudSoulInfo.refineBonus > 0){
                object.addProperty("refine_bonus", proudSoulInfo.refineBonus);
            }
            if(proudSoulInfo.killCountBonus > 0){
                object.addProperty("killcount_bonus", proudSoulInfo.killCountBonus);
            }
            if(proudSoulInfo.enchantmentProbability > 0f){
                object.addProperty("enchantment_probability", proudSoulInfo.enchantmentProbability);
            }
            return object;
        }

        @Override
        public @NotNull ProudSoulInfo decode(@NotNull FriendlyByteBuf friendlyByteBuf, @NotNull TypedMap typedMap) {
            return fromNetwork(friendlyByteBuf);
        }

        @Override
        public void encode(@NotNull FriendlyByteBuf friendlyByteBuf, @NotNull ProudSoulInfo proudSoulInfo) {
            toNetwork(friendlyByteBuf, proudSoulInfo);
        }

        public ProudSoulInfo fromNetwork(FriendlyByteBuf buf){
            int amount = buf.readVarInt();
            int refineBonus = buf.readVarInt();
            int killCountBonus = buf.readVarInt();
            float enchantmentProbability = buf.readFloat();
            return new ProudSoulInfo(amount, refineBonus, killCountBonus, enchantmentProbability);
        }

        public void toNetwork(FriendlyByteBuf friendlyByteBuf, ProudSoulInfo proudSoulInfo){
            friendlyByteBuf.writeInt(proudSoulInfo.amount);
            friendlyByteBuf.writeInt(proudSoulInfo.refineBonus);
            friendlyByteBuf.writeInt(proudSoulInfo.killCountBonus);
            friendlyByteBuf.writeFloat(proudSoulInfo.enchantmentProbability);
        }

        private <T> T getOrElse(JsonObject jsonObject, String key, BiFunction<JsonObject, String, T> getter, T other){
            return jsonObject.has(key) ? getter.apply(jsonObject, key) : other;
        }

        public <P> LoadableField<ProudSoulInfo, P> defaultField(String key, boolean serializeDefault, Function<P, ProudSoulInfo> getter) {
            return this.defaultField(key, new ProudSoulInfo(), serializeDefault, getter);
        }

        public <P> LoadableField<ProudSoulInfo, P> defaultField(String key, Function<P, ProudSoulInfo> getter) {
            return this.defaultField(key, false, getter);
        }
    }
}
