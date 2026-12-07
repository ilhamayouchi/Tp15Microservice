package com.example.banque_service.dtos;

import com.example.banque_service.entities.TypeCompte;
import lombok.Data;


@Data
public class CompteRequest {
    private double solde;
    private String dateCreation;
    private TypeCompte type;
}