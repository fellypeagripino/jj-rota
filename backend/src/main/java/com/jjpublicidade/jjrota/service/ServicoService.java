package com.jjpublicidade.jjrota.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.jjpublicidade.jjrota.model.Localizacao;
import com.jjpublicidade.jjrota.model.Saida;
import com.jjpublicidade.jjrota.model.Servico;
import com.jjpublicidade.jjrota.model.StatusServico;
import com.jjpublicidade.jjrota.model.Turno;
import com.jjpublicidade.jjrota.repository.ClienteRepository;
import com.jjpublicidade.jjrota.repository.ServicoRepository;
import com.jjpublicidade.jjrota.storage.StorageService;

@Service
public class ServicoService {

    // Só esses status "ocupam" o carro na agenda
    private static final List<StatusServico> OCUPAM_AGENDA =
            List.of(StatusServico.AGENDADO, StatusServico.EM_ANDAMENTO);

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM 'às' HH:mm");

    private final ServicoRepository repository;
    private final ClienteRepository clienteRepository;
    private final StorageService storageService;

    public ServicoService(ServicoRepository repository, ClienteRepository clienteRepository,
            StorageService storageService) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
        this.storageService = storageService;
    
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

    // RN05: preço cheio da tabela (sempre R$ 60/h)
    private BigDecimal precoTabela(int horas) {
        return new BigDecimal("60");
    }

    // RN05: menor valor permitido = preço do pacote da faixa
    private BigDecimal precoMinimo(int horas) {
        if (horas <= 5) return new BigDecimal("60");
        if (horas <= 9) return new BigDecimal("50");
        if (horas <= 14) return new BigDecimal("45");
        return new BigDecimal("40");
    }
    
    // Sugere o valor pela tabela ou confere o valor negociado
    public BigDecimal calcularValor(int horas, BigDecimal valorNegociado) {
        BigDecimal qtdHoras = BigDecimal.valueOf(horas);

        if (valorNegociado == null) {
            return precoTabela(horas).multiply(qtdHoras);
        }

        BigDecimal minimo = precoMinimo(horas).multiply(qtdHoras);
        if (valorNegociado.compareTo(minimo) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Para " + horas + "h o valor mínimo é R$ "
                    + minimo.setScale(2).toString().replace('.', ',')
                    + " (R$ " + precoMinimo(horas) + "/h)");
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
    
    // Carro saiu: grava hora e local de início
    public Servico iniciarSaida(String id, Turno turno, Localizacao local, String rua) {
        Servico servico = buscarPorId(id);
        if (servico.getStatus() == StatusServico.CANCELADO || servico.getStatus() == StatusServico.CONCLUIDO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Serviço cancelado ou concluído não pode ter nova saída");
        }
        if (servico.getSaidas().stream().anyMatch(Saida::emAndamento)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe uma saída em andamento neste serviço");
        }
        Saida saida = new Saida();
        saida.setNumero(servico.getSaidas().size() + 1);
        saida.setTurno(turno);
        saida.setInicio(LocalDateTime.now());
        saida.setLocalInicio(local);
        saida.setRua(rua);
        servico.getSaidas().add(saida);
        servico.setStatus(StatusServico.EM_ANDAMENTO);
        return repository.save(servico);
    }

    // Carro voltou: grava hora e local de fim
    public Servico finalizarSaida(String id, Localizacao local) {
        Servico servico = buscarPorId(id);
        Saida saida = servico.getSaidas().stream()
                .filter(Saida::emAndamento)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Não há saída em andamento neste serviço"));
        saida.setFim(LocalDateTime.now());
        saida.setLocalFim(local);
        atualizarStatus(servico);
        return repository.save(servico);
    }

    // RN03: registro manual quando esqueceu de apertar na hora
    public Servico registrarSaidaManual(String id, Turno turno, LocalDateTime inicio,
            LocalDateTime fim, String rua, String justificativa) {
        Servico servico = buscarPorId(id);
        if (justificativa == null || justificativa.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O registro manual precisa de uma justificativa");
        }
        if (inicio == null || fim == null || !fim.isAfter(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O fim da saída deve ser depois do início");
        }
        Saida saida = new Saida();
        saida.setNumero(servico.getSaidas().size() + 1);
        saida.setTurno(turno);
        saida.setInicio(inicio);
        saida.setFim(fim);
        saida.setRua(rua);
        saida.setRegistroManual(true);
        saida.setJustificativa(justificativa);
        servico.getSaidas().add(saida);
        atualizarStatus(servico);
        return repository.save(servico);
    }

    // Se já cumpriu as horas contratadas, o serviço fica CONCLUIDO
    private void atualizarStatus(Servico servico) {
        if (servico.horasCumpridas() >= servico.getHorasContratadas()) {
            servico.setStatus(StatusServico.CONCLUIDO);
        } else {
            servico.setStatus(StatusServico.AGENDADO);
            
        }
    }
    // RNF06: anexa o vídeo de comprovação a uma saída (expira em 90 dias)
    public Servico anexarVideo(String id, int numeroSaida, MultipartFile arquivo) {
        Servico servico = buscarPorId(id);
        Saida saida = servico.getSaidas().stream()
                .filter(s -> s.getNumero() == numeroSaida)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saída não encontrada"));
        storageService.apagar(saida.getVideoArquivo()); // se já tinha vídeo, troca pelo novo
        saida.setVideoArquivo(storageService.salvarVideo(arquivo));
        saida.setVideoExpiraEm(LocalDate.now().plusDays(90));
        return repository.save(servico);
    }
    // Serviços de um cliente (pra montar o fechamento)
    public List<Servico> doCliente(String clienteId) {
        return repository.findByClienteIdOrderByDataHoraDesc(clienteId);
    }
}