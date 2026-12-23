package library;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import model.Visitor;

public final class LibraryLoader {

    private static final Type VISITORS = new TypeToken<List<Visitor>>() { }.getType();

    private LibraryLoader() {
    }

    public static List<Visitor> parse(Reader reader) {
        List<Visitor> visitors = new Gson().fromJson(reader, VISITORS);
        return visitors == null ? List.of() : visitors;
    }

    public static List<Visitor> fromResource(String name) {
        InputStream in = LibraryLoader.class.getClassLoader().getResourceAsStream(name);
        if (in == null) {
            throw new IllegalArgumentException("Ресурс не найден: " + name);
        }
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return parse(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
