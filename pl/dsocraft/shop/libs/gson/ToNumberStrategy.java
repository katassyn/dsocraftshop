/*
 * Decompiled with CFR 0.152.
 */
package pl.dsocraft.shop.libs.gson;

import java.io.IOException;
import pl.dsocraft.shop.libs.gson.stream.JsonReader;

public interface ToNumberStrategy {
    public Number readNumber(JsonReader var1) throws IOException;
}

