package br.com.pokedex.config;

import br.com.pokedex.model.*;
import java.util.*;
import java.util.regex.*;

public final class SqlSeed {
    private SqlSeed() {}
    public record Data(List<Pokemon> pokemons, List<PokemonType> types, List<Trainer> trainers) {}

    static List<List<String>> rows(String sql, String table) {
        Matcher insert = Pattern.compile("INSERT\\s+INTO\\s+" + Pattern.quote(table) + "\\s*\\([^;]*?\\)\\s*VALUES\\s*(.*?);", Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(sql);
        if (!insert.find()) throw new IllegalArgumentException("Tabela ausente: " + table);
        Matcher tuples = Pattern.compile("\\(([^()]*)\\)").matcher(insert.group(1));
        List<List<String>> result = new ArrayList<>();
        while (tuples.find()) {
            Matcher fields = Pattern.compile("'((?:''|[^'])*)'|(-?\\d+)").matcher(tuples.group(1));
            List<String> row = new ArrayList<>();
            while (fields.find()) row.add(fields.group(1) == null ? fields.group(2) : fields.group(1).replace("''", "'"));
            result.add(row);
        }
        return result;
    }

    static int number(List<String> row, int index) { return Integer.parseInt(row.get(index)); }

    public static Data parse(String sql) {
        Map<Integer, String> typeNames = new LinkedHashMap<>();
        for (var row : rows(sql, "Types")) typeNames.put(number(row, 0), row.get(1));
        Map<Integer, List<String>> pokemonTypes = new HashMap<>();
        for (var row : rows(sql, "Rel_Pokemon_Type"))
            pokemonTypes.computeIfAbsent(number(row, 0), k -> new ArrayList<>()).add(Objects.requireNonNull(typeNames.get(number(row, 1))));
        Map<Integer, List<Integer>> teams = new HashMap<>();
        for (var row : rows(sql, "Rel_Trainer_Pokemon"))
            teams.computeIfAbsent(number(row, 0), k -> new ArrayList<>()).add(number(row, 1));
        List<Pokemon> pokemons = new ArrayList<>();
        for (var row : rows(sql, "Pokemon")) {
            int id = number(row, 0);
            pokemons.add(new Pokemon(id, row.get(1), number(row, 2), number(row, 3), number(row, 4),
                number(row, 5), number(row, 6), number(row, 7), pokemonTypes.getOrDefault(id, List.of("Typeless"))));
        }
        List<Trainer> trainers = new ArrayList<>();
        for (var row : rows(sql, "Trainers")) {
            int id = number(row, 0);
            trainers.add(new Trainer(id, row.get(1), number(row, 2), teams.getOrDefault(id, List.of())));
        }
        List<PokemonType> types = typeNames.entrySet().stream().map(e -> new PokemonType(e.getKey(), e.getValue())).toList();
        return new Data(pokemons, types, trainers);
    }
}
