package com.isoft.rickmorty.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.isoft.rickmorty.model.RickMortyResponse;
import com.isoft.rickmorty.model.VeteranosModel;
import com.isoft.rickmorty.service.ApiService;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/rickmorty`")
public class APIController {
    private final ApiService service;

    public APIController(ApiService service) {
        this.service = service;
    }

    @GetMapping("{id}")
    public ResponseEntity<RickMortyResponse> getMethodName(@PathVariable String id) {
        RickMortyResponse response = service.solicitudApi("rickmorty/"+id, RickMortyResponse.class);
        if (response == null) { return new ResponseEntity<>(HttpStatus.BAD_REQUEST); }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/veteranos")
    public ResponseEntity <List<VeteranosModel.VeteranoDTO>> obtenerVeteranos() {
        List<VeteranosModel.VeteranoDTO> response = service.obtenerVeteranos();
        if (response == null || response.isEmpty() ) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response);
    }   
}
