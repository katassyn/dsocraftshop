/*
 * Decompiled with CFR 0.152.
 */
package pl.dsocraft.shop.libs.gson;

import java.lang.reflect.Type;
import pl.dsocraft.shop.libs.gson.JsonElement;
import pl.dsocraft.shop.libs.gson.JsonSerializationContext;

public interface JsonSerializer<T> {
    public JsonElement serialize(T var1, Type var2, JsonSerializationContext var3);
}

