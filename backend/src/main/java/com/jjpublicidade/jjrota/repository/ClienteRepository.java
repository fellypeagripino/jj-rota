package com.jjpublicidade.jjrota.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.jjpublicidade.jjrota.model.Cliente;

public interface ClienteRepository extends MongoRepository<Cliente, String> {

    List<Cliente> findByAtivoTrue();

    Optional<Cliente> findByTokenAcesso(String tokenAcesso);
    boolean existsByCpfCnpj(String cpfCnpj);
}