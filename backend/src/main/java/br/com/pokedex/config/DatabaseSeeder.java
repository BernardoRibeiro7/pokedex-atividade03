package br.com.pokedex.config;

import br.com.pokedex.repository.*;
import java.nio.charset.StandardCharsets;
import org.bson.Document;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements ApplicationRunner {
    private final MongoTemplate mongo;
    private final PokemonRepository pokemons;
    private final TypeRepository types;
    private final TrainerRepository trainers;

    public DatabaseSeeder(MongoTemplate mongo, PokemonRepository pokemons, TypeRepository types, TrainerRepository trainers) {
        this.mongo = mongo;
        this.pokemons = pokemons;
        this.types = types;
        this.trainers = trainers;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        var metadata = mongo.getCollection("seed_metadata");
        if (metadata.find(new Document("_id", "pokedex-v1")).first() != null) return;
        String sql = new ClassPathResource("Script_Pokedex.sql").getContentAsString(StandardCharsets.UTF_8);
        var data = SqlSeed.parse(sql);
        if (data.pokemons().size() != 151 || data.types().size() != 18 || data.trainers().size() != 12)
            throw new IllegalStateException("Importação incompleta");
        for (var t : data.types()) if (!types.existsById(t.id())) types.save(t);
        for (var p : data.pokemons()) if (!pokemons.existsById(p.id())) pokemons.save(p);
        for (var t : data.trainers()) if (!trainers.existsById(t.id())) trainers.save(t);
        metadata.insertOne(new Document("_id", "pokedex-v1"));
    }
}
