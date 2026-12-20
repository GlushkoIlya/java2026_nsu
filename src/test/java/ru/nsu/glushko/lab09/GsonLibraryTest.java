package ru.nsu.glushko.lab09;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Type;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GsonLibraryTest {
    private final Gson gson = new GsonBuilder().serializeNulls().create();
    static final class Person {
        String name;
        int age;
        Person() {}
        Person(String name, int age) { this.name = name; this.age = age; }
    }

    @Test void serializesAndDeserializesObjects() {
        String json = gson.toJson(new Person("Ada", 36));
        Person restored = gson.fromJson(json, Person.class);
        assertEquals("Ada", restored.name);
        assertEquals(36, restored.age);
    }

    @Test void preservesNullFieldsWhenConfigured() {
        JsonObject json = JsonParser.parseString(gson.toJson(new Person(null, 1))).getAsJsonObject();
        assertTrue(json.has("name"));
        assertTrue(json.get("name").isJsonNull());
    }

    @Test void parsesJsonTreeAndCopiesItDeeply() {
        JsonObject source = JsonParser.parseString("{\"items\":[1,2]}").getAsJsonObject();
        JsonObject copy = source.deepCopy();
        copy.getAsJsonArray("items").add(3);
        assertEquals(2, source.getAsJsonArray("items").size());
        assertEquals(3, copy.getAsJsonArray("items").size());
    }

    @Test void handlesParameterizedCollections() {
        Type type = new TypeToken<List<Person>>() {}.getType();
        List<Person> people = gson.fromJson("[{\"name\":\"Grace\",\"age\":37}]", type);
        assertEquals(1, people.size());
        assertEquals("Grace", people.get(0).name);
    }

    @Test void roundTripsPrimitiveArrays() {
        int[] values = {1, 3, 5, 8};
        assertArrayEquals(values, gson.fromJson(gson.toJson(values), int[].class));
    }

    @Test void rejectsMalformedJson() {
        assertThrows(RuntimeException.class, () -> JsonParser.parseString("{broken"));
    }

    @Test void supportsJsonArrayMutation() {
        JsonArray array = new JsonArray();
        array.add(4);
        array.add("five");
        assertEquals(4, array.get(0).getAsInt());
        assertEquals("five", array.get(1).getAsString());
    }
}
