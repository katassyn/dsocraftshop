/*
 * Decompiled with CFR 0.152.
 */
package pl.dsocraft.shop.libs.gson;

import java.lang.reflect.Type;
import pl.dsocraft.shop.libs.gson.JsonDeserializationContext;
import pl.dsocraft.shop.libs.gson.JsonElement;
import pl.dsocraft.shop.libs.gson.JsonParseException;

public interface JsonDeserializer<T> {
    public T deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException;
}

