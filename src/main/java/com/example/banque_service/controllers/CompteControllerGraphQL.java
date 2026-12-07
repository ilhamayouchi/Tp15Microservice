package com.example.banque_service.controllers;

import com.example.banque_service.dtos.*;
import com.example.banque_service.entities.*;
import com.example.banque_service.repositories.*;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.text.SimpleDateFormat;
import java.util.*;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {

    private CompteRepository compteRepository;
    private TransactionRepository transactionRepository;

    private Date parseDate(String s) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(s.replace("/", "-"));
        } catch (Exception e) {
            throw new RuntimeException("Format de date invalide : " + s);
        }
    }

    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument Long id) {
        return compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(String.format("Compte %s not found", id)));
    }

    @MutationMapping
    public Compte saveCompte(@Argument CompteRequest compte) {
        Compte c = new Compte();
        c.setSolde(compte.getSolde());
        c.setDateCreation(parseDate(compte.getDateCreation()));
        c.setType(compte.getType());
        return compteRepository.save(c);
    }

    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count();
        double sum = compteRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0;
        return Map.of("count", count, "sum", sum, "average", average);
    }

    // ----- Étape 8 : transactions -----

    @MutationMapping
    public Transaction addTransaction(@Argument TransactionRequest transactionRequest) {
        Compte compte = compteRepository.findById(transactionRequest.getCompteId())
                .orElseThrow(() -> new RuntimeException("Compte not found"));
        Transaction t = new Transaction();
        t.setMontant(transactionRequest.getMontant());
        t.setDate(parseDate(transactionRequest.getDate()));
        t.setType(transactionRequest.getType());
        t.setCompte(compte);
        return transactionRepository.save(t);
    }

    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found"));
        return transactionRepository.findByCompte(compte);
    }

    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }

    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = transactionRepository.count();
        double sumDepots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        double sumRetraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        return Map.of("count", count, "sumDepots", sumDepots, "sumRetraits", sumRetraits);
    }
}