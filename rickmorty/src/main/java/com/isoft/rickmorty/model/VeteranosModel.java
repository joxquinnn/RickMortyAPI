package com.isoft.rickmorty.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

public class VeteranosModel {
    
    // molde entrada
    public record CharacterResponse (
        int id,
        String name,
        String species,
        Location Location,
        List<String> episode
    ) {
        public record Location (
            String name
        ) {}
    }

    //molde salida
    @JsonPropertyOrder({"id", "name", "species", "cantidad_episodios", "ubicacion_actual"})
    public record VeteranoDTO(
            int id,
            String name,
            String species,
            @JsonProperty("cantidad_episodios") int cantidadEpisodios,
            @JsonProperty("ubicacion_actual") String ubicacionActual
    ) {}
}
