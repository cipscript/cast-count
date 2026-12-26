package com.castcount;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class SpellCatalog
{
    private static final Map<String, Map<String, Map<RuneType, Integer>>> SPELLS = load();

    private SpellCatalog()
    {
    }

    static Map<RuneType, Integer> cost(int spellbook, String name)
    {
        String book;
        switch (spellbook)
        {
            case 0: book = "St"; break;
            case 1: book = "An"; break;
            case 2: book = "Lu"; break;
            case 3: book = "Ar"; break;
            default: return null;
        }

        Map<String, Map<RuneType, Integer>> spells = SPELLS.get(book);
        if (spells == null || name == null)
        {
            return null;
        }
        String key = normalize(name);
        Map<RuneType, Integer> cost = spells.get(key);
        if (cost == null && key.startsWith("cast "))
        {
            cost = spells.get(key.substring(5));
        }
        return cost;
    }

    private static Map<String, Map<String, Map<RuneType, Integer>>> load()
    {
        Map<String, Map<String, Map<RuneType, Integer>>> books = new HashMap<>();
        InputStream stream = SpellCatalog.class.getResourceAsStream("/spells.csv");
        if (stream == null)
        {
            throw new IllegalStateException("Missing spells.csv");
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                if (line.isEmpty() || line.startsWith("#"))
                {
                    continue;
                }
                String[] fields = line.split("\\|", -1);
                if (fields.length != 3)
                {
                    throw new IllegalStateException("Invalid spell: " + line);
                }
                Map<RuneType, Integer> cost = new EnumMap<>(RuneType.class);
                for (String requirement : fields[2].split(","))
                {
                    if (requirement.length() < 3)
                    {
                        throw new IllegalStateException("Invalid cost: " + line);
                    }
                    RuneType rune = RuneType.fromCode(requirement.substring(0, 2));
                    int quantity = Integer.parseInt(requirement.substring(2));
                    if (rune == null || quantity <= 0)
                    {
                        throw new IllegalStateException("Invalid rune: " + line);
                    }
                    cost.put(rune, quantity);
                }
                books.computeIfAbsent(fields[0], ignored -> new HashMap<>())
                    .put(normalize(fields[1]), Collections.unmodifiableMap(cost));
            }
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Could not load spell costs", e);
        }

        alias(books, "St", "Low Alchemy", "Low Level Alchemy");
        alias(books, "St", "High Alchemy", "High Level Alchemy");
        alias(books, "St", "Telegrab", "Telekinetic Grab");
        alias(books, "St", "Teleport to Your House", "Teleport to House");
        alias(books, "St", "Kourend Teleport", "Kourend Castle Teleport");
        alias(books, "St", "Fortis Teleport", "Civitas illa Fortis Teleport");
        alias(books, "Lu", "NPC Contact", "Astral Contact");
        return books;
    }

    private static void alias(Map<String, Map<String, Map<RuneType, Integer>>> books,
        String book, String alias, String original)
    {
        books.get(book).put(normalize(alias), books.get(book).get(normalize(original)));
    }

    private static String normalize(String name)
    {
        return name.replaceAll("<[^>]*>", "")
            .replace('&', ' ')
            .replace('-', ' ')
            .replaceAll("\\s+", " ")
            .trim()
            .toLowerCase(Locale.ROOT);
    }
}
