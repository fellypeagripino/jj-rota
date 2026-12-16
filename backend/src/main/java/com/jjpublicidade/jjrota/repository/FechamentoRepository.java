package com.jjpublicidade.jjrota.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.jjpublicidade.jjrota.model.Fechamento;
import com.jjpublicidade.jjrota.model.StatusPagamento;

public interface FechamentoRepository extends MongoRepository<Fechamento, String> {

    List<Fechamento> findByClienteId(String clienteId);

    // Lista quem está devendo
    List<Fechamento> findByStatus(StatusPagamento status);
    
    List<Fechamento> findAllByOrderByIdDesc();

    // Evita cobrar o mesmo serviço duas vezes
    boolean existsByServicoIdsContaining(String servicoId);
}