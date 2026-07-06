/*
 * Decompiled with CFR 0.152.
 */
package pl.dsocraft.shop.libs.gson;

import java.lang.reflect.Type;
import pl.dsocraft.shop.libs.gson.JsonElement;
import pl.dsocraft.shop.libs.gson.JsonParseException;

public interface JsonDeserializationContext {
    public <T> T deserialize(JsonElement var1, Type var2) throws JsonParseException;
}

