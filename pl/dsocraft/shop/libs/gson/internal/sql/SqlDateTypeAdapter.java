/*
 * Decompiled with CFR 0.152.
 */
package pl.dsocraft.shop.libs.gson.internal.sql;

import java.io.IOException;
import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import pl.dsocraft.shop.libs.gson.Gson;
import pl.dsocraft.shop.libs.gson.JsonSyntaxException;
import pl.dsocraft.shop.libs.gson.TypeAdapter;
import pl.dsocraft.shop.libs.gson.TypeAdapterFactory;
import pl.dsocraft.shop.libs.gson.reflect.TypeToken;
import pl.dsocraft.shop.libs.gson.stream.JsonReader;
import pl.dsocraft.shop.libs.gson.stream.JsonToken;
import pl.dsocraft.shop.libs.gson.stream.JsonWriter;

final class SqlDateTypeAdapter
extends TypeAdapter<Date> {
    static final TypeAdapterFactory FACTORY = new TypeAdapterFactory(){

        @Override
        public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> typeToken) {
            return typeToken.getRawType() == Date.class ? new SqlDateTypeAdapter() : null;
        }
    };
    private final DateFormat format = new SimpleDateFormat("MMM d, yyyy");

    private SqlDateTypeAdapter() {
    }

    @Override
    public synchronized Date read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        try {
            long utilDate = this.format.parse(in.nextString()).getTime();
            return new Date(utilDate);
        }
        catch (ParseException e) {
            throw new JsonSyntaxException(e);
        }
    }

    @Override
    public synchronized void write(JsonWriter out, Date value) throws IOException {
        out.value(value == null ? null : this.format.format(value));
    }
}

