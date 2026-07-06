/*
 * Decompiled with CFR 0.152.
 */
package pl.dsocraft.shop.libs.gson;

import pl.dsocraft.shop.libs.gson.Gson;
import pl.dsocraft.shop.libs.gson.TypeAdapter;
import pl.dsocraft.shop.libs.gson.reflect.TypeToken;

public interface TypeAdapterFactory {
    public <T> TypeAdapter<T> create(Gson var1, TypeToken<T> var2);
}

