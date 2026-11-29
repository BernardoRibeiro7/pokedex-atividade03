package br.com.pokedex.model;

import java.util.List;
import jakarta.validation.constraints.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("pokemons")
public record Pokemon(
    @Id @NotNull @Positive Integer id,
    @NotBlank @Size(max = 80) String name,
    @NotNull @Min(1) @Max(255) Integer hp,
    @NotNull @Min(1) @Max(255) Integer attack,
    @NotNull @Min(1) @Max(255) Integer defense,
    @NotNull @Min(1) @Max(255) Integer specialAttack,
    @NotNull @Min(1) @Max(255) Integer specialDefense,
    @NotNull @Min(1) @Max(255) Integer speed,
    @NotEmpty @Size(max = 2) List<@NotBlank String> types
) {}
