package com.jjpublicidade.jjrota.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.jjpublicidade.jjrota.model.Servico;
import com.jjpublicidade.jjrota.model.StatusServico;

public interface ServicoRepository extends MongoRepository<Servico, String> {

    // Agenda: serviços de um período, em ordem de horário
    List<Servico> findByDataHoraBetweenOrderByDataHoraAsc(LocalDateTime inicio, LocalDateTime fim);

    // Usado pra checar conflito: serviços que ocupam a agenda perto do horário
    List<Servico> findByStatusInAndDataHoraBetween(List<StatusServico> status,
            LocalDateTime inicio, LocalDateTime fim);
    List<Servico> findByClienteIdOrderByDataHoraDesc(String clienteId);
}