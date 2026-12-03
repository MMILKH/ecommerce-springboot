package com.ecommerce.ecommerce.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class JwtResponse {
    private String token;
    private UtenteDto utente;

    public JwtResponse() {}

    public JwtResponse(String token, UtenteDto utente) {
        this.token = token;
        this.utente = utente;
    }

}
