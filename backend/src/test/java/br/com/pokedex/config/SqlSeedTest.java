package br.com.pokedex.config;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import static org.junit.jupiter.api.Assertions.*;

class SqlSeedTest {
    @Test void importsOriginalSql() throws Exception {
        var data = SqlSeed.parse(new ClassPathResource("Script_Pokedex.sql").getContentAsString(StandardCharsets.UTF_8));
        assertEquals(151, data.pokemons().size());
        assertEquals(18, data.types().size());
        assertEquals(12, data.trainers().size());
        var pikachu = data.pokemons().stream().filter(p -> p.id() == 25).findFirst().orElseThrow();
        assertEquals(30, pikachu.defense());
        assertEquals(List.of("Electric"), pikachu.types());
        assertEquals("Farfetch'd", data.pokemons().get(82).name());
        assertEquals(List.of("Typeless"), data.pokemons().get(150).types());
        assertEquals(List.of(25, 3, 6, 9, 131, 143), data.trainers().getFirst().pokemonIds());
    }
}
