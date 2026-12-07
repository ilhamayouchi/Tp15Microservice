package com.example.banque_service.dtos;



import com.example.banque_service.entities.TypeTransaction;
import lombok.Data;


@Data
public class TransactionRequest {
    private Long compteId;
    private double montant;
    private String date;
    private TypeTransaction type;
}