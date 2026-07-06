/*
 * Decompiled with CFR 0.152.
 */
package pl.dsocraft.shop.libs.gson;

import java.lang.reflect.Type;
import pl.dsocraft.shop.libs.gson.JsonElement;

public interface JsonSerializationContext {
    public JsonElement serialize(Object var1);

    public JsonElement serialize(Object var1, Type var2);
}

