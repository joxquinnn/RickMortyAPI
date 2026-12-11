package com.isoft.rickmorty.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.isoft.rickmorty.model.VeteranosModel;

@Service
public class ApiService {
        private final RestTemplate restTemplate;

        public ApiService(RestTemplate restTemplate){
        this.restTemplate = restTemplate;
    }

    public <T> T solicitudApi(String request, Class<T> responseType){
        String url = "https://rickandmortyapi.com/api/" + request;
        try {
            return restTemplate.getForEntity(url, responseType).getBody();
        } catch (RestClientException e) {
            return null; 
        }
    }

    public List<VeteranosModel.VeteranoDTO> obtenerVeteranos() {
        List<VeteranosModel.VeteranoDTO> resultado = new ArrayList<>();

    return resultado;
    }
}
