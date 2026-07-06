/*
 * Decompiled with CFR 0.152.
 */
package pl.dsocraft.shop.libs.gson.internal.sql;

import java.io.IOException;
import java.sql.Time;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import pl.dsocraft.shop.libs.gson.Gson;
import pl.dsocraft.shop.libs.gson.JsonSyntaxException;
import pl.dsocraft.shop.libs.gson.TypeAdapter;
import pl.dsocraft.shop.libs.gson.TypeAdapterFactory;
import pl.dsocraft.shop.libs.gson.reflect.TypeToken;
import pl.dsocraft.shop.libs.gson.stream.JsonReader;
import pl.dsocraft.shop.libs.gson.stream.JsonToken;
import pl.dsocraft.shop.libs.gson.stream.JsonWriter;

final class SqlTimeTypeAdapter
extends TypeAdapter<Time> {
    static final TypeAdapterFactory FACTORY = new TypeAdapterFactory(){

        @Override
        public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> typeToken) {
            return typeToken.getRawType() == Time.class ? new SqlTimeTypeAdapter() : null;
        }
    };
    private final DateFormat format = new SimpleDateFormat("hh:mm:ss a");

    private SqlTimeTypeAdapter() {
    }

    @Override
    public synchronized Time read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        try {
            Date date = this.format.parse(in.nextString());
            return new Time(date.getTime());
        }
        catch (ParseException e) {
            throw new JsonSyntaxException(e);
        }
    }

    @Override
    public synchronized void write(JsonWriter out, Time value) throws IOException {
        out.value(value == null ? null : this.format.format(value));
    }
}

