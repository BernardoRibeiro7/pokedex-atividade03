package br.com.pokedex.controller;

import br.com.pokedex.model.Pokemon;
import br.com.pokedex.service.PokemonService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PokemonController.class)
class PokemonControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean PokemonService service;
    private final Pokemon p = new Pokemon(25,"Pikachu",35,55,30,50,40,90,List.of("Electric"));
    private final String json = """
        {"id":25,"name":"Pikachu","hp":35,"attack":55,"defense":30,"specialAttack":50,"specialDefense":40,"speed":90,"types":["Electric"]}
        """;

    @Test void listAndFind() throws Exception {
        when(service.list(null,null)).thenReturn(List.of(p));
        when(service.find(25)).thenReturn(p);
        mvc.perform(get("/api/pokemons")).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Pikachu"));
        mvc.perform(get("/api/pokemons/25")).andExpect(status().isOk()).andExpect(jsonPath("$.hp").value(35));
    }

    @Test void createUpdateDelete() throws Exception {
        when(service.create(any())).thenReturn(p);
        when(service.update(eq(25), any())).thenReturn(p);
        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isCreated()).andExpect(header().string("Location","/api/pokemons/25"));
        mvc.perform(put("/api/pokemons/25").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isOk());
        mvc.perform(delete("/api/pokemons/25")).andExpect(status().isNoContent());
        verify(service).delete(25);
    }

    @Test void invalidAndMissing() throws Exception {
        mvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
        when(service.find(999)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Pokémon não encontrado"));
        mvc.perform(get("/api/pokemons/999")).andExpect(status().isNotFound());
    }
}
