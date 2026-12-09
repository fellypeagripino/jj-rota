package com.jjpublicidade.jjrota.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.jjpublicidade.jjrota.model.Servico;
import com.jjpublicidade.jjrota.model.StatusServico;
import com.jjpublicidade.jjrota.repository.ClienteRepository;
import com.jjpublicidade.jjrota.repository.ServicoRepository;

@Service
public class ServicoService {

    // RN05: tabela de preços da JJ
    private static final BigDecimal VALOR_HORA_PADRAO = new BigDecimal("60");
    private static final BigDecimal VALOR_HORA_PACOTE = new BigDecimal("50");
    private static final BigDecimal VALOR_HORA_MINIMO = new BigDecimal("45");
    private static final int LIMITE_HORAS_PADRAO = 5;

    // Só esses status "ocupam" o carro na agenda
    private static final List<StatusServico> OCUPAM_AGENDA =
            List.of(StatusServico.AGENDADO, StatusServico.EM_ANDAMENTO);

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM 'às' HH:mm");

    private final ServicoRepository repository;
    private final ClienteRepository clienteRepository;

    public ServicoService(ServicoRepository repository, ClienteRepository clienteRepository) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
    }

    public Servico registrar(Servico servico) {
        clienteRepository.findById(servico.getClienteId())
                .filter(cliente -> cliente.isAtivo())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cliente não encontrado"));

        verificarConflito(servico, null);

        servico.setId(null);
        servico.setStatus(StatusServico.AGENDADO);
        if (servico.getValorDeslocamento() == null) {
            servico.setValorDeslocamento(BigDecimal.ZERO);
        }
        servico.setValor(calcularValor(servico.getHorasContratadas(), servico.getValor()));
        return repository.save(servico);
    }

    // RN05: sugere o valor pela tabela ou confere o valor negociado
    public BigDecimal calcularValor(int horas, BigDecimal valorNegociado) {
        BigDecimal qtdHoras = BigDecimal.valueOf(horas);

        if (valorNegociado == null) {
            BigDecimal valorHora = horas <= LIMITE_HORAS_PADRAO ? VALOR_HORA_PADRAO : VALOR_HORA_PACOTE;
            return valorHora.multiply(qtdHoras);
        }

        BigDecimal minimo = VALOR_HORA_MINIMO.multiply(qtdHoras);
        if (valorNegociado.compareTo(minimo) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O valor negociado não pode ser menor que R$ 45,00 por hora");
        }
        return valorNegociado;
    }

    // RN01: um carro só, então não pode haver dois serviços no mesmo horário
    private void verificarConflito(Servico novo, String idIgnorado) {
        LocalDateTime inicio = novo.getDataHora();
        LocalDateTime fim = novo.fimPrevisto();

        List<Servico> proximos = repository.findByStatusInAndDataHoraBetween(
                OCUPAM_AGENDA, inicio.minusHours(24), fim);

        for (Servico existente : proximos) {
            if (existente.getId().equals(idIgnorado)) {
                continue;
            }
            boolean sobrepoe = inicio.isBefore(existente.fimPrevisto())
                    && existente.getDataHora().isBefore(fim);
            if (sobrepoe) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Horário ocupado: o carro já tem um serviço de "
                        + existente.getDataHora().format(FORMATO) + " até "
                        + existente.fimPrevisto().format(FORMATO));
            }
        }
    }

    public List<Servico> agenda(LocalDate inicio, LocalDate fim) {
        return repository.findByDataHoraBetweenOrderByDataHoraAsc(
                inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
    }

    public Servico buscarPorId(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Serviço não encontrado"));
    }

    // RN10: remarcar não muda o valor
    public Servico remarcar(String id, LocalDateTime novaDataHora) {
        Servico servico = buscarPorId(id);
        if (servico.getStatus() == StatusServico.CANCELADO || servico.getStatus() == StatusServico.CONCLUIDO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Não é possível remarcar um serviço cancelado ou concluído");
        }
        servico.setDataHora(novaDataHora);
        verificarConflito(servico, id);
        return repository.save(servico);
    }

    // RN11: cancelar não gera cobrança
    public Servico cancelar(String id, String motivo) {
        Servico servico = buscarPorId(id);
        servico.setStatus(StatusServico.CANCELADO);
        servico.setMotivoCancelamento(motivo);
        return repository.save(servico);
    }
}