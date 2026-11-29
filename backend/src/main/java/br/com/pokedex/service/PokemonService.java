package br.com.pokedex.service;

import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.PokemonType;
import br.com.pokedex.model.Trainer;
import br.com.pokedex.repository.PokemonRepository;
import br.com.pokedex.repository.TypeRepository;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PokemonService {
    private final PokemonRepository repository;
    private final TypeRepository types;
    private final MongoTemplate mongo;

    public PokemonService(PokemonRepository repository, TypeRepository types, MongoTemplate mongo) {
        this.repository = repository;
        this.types = types;
        this.mongo = mongo;
    }

    public List<Pokemon> list(String name, String type) {
        Query query = new Query().with(Sort.by("id"));
        if (name != null && !name.isBlank())
            query.addCriteria(Criteria.where("name").regex(java.util.regex.Pattern.quote(name.trim()), "i"));
        if (type != null && !type.isBlank())
            query.addCriteria(Criteria.where("types").regex("^" + java.util.regex.Pattern.quote(type.trim()) + "$", "i"));
        return mongo.find(query, Pokemon.class);
    }

    public Pokemon find(int id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pokémon não encontrado"));
    }

    private Pokemon normalize(Pokemon p) {
        List<String> names = p.types().stream().map(String::trim).map(t ->
            types.findAll().stream().map(PokemonType::name).filter(n -> n.equalsIgnoreCase(t)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo inválido: " + t))
        ).distinct().toList();
        return new Pokemon(p.id(), p.name().trim(), p.hp(), p.attack(), p.defense(), p.specialAttack(), p.specialDefense(), p.speed(), names);
    }

    public Pokemon create(Pokemon p) {
        try {
            return repository.insert(normalize(p));
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um Pokémon com esse ID");
        }
    }

    public Pokemon update(int id, Pokemon p) {
        if (id != p.id())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O ID do corpo deve ser igual ao da URL");
        find(id);
        return repository.save(normalize(p));
    }

    public void delete(int id) {
        find(id);
        repository.deleteById(id);
        mongo.updateMulti(Query.query(Criteria.where("pokemonIds").is(id)), new Update().pull("pokemonIds", id), Trainer.class);
    }
}
