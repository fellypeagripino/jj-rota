package com.jjpublicidade.jjrota.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.jjpublicidade.jjrota.model.Fechamento;
import com.jjpublicidade.jjrota.model.FormaPagamento;
import com.jjpublicidade.jjrota.model.Servico;
import com.jjpublicidade.jjrota.model.StatusPagamento;
import com.jjpublicidade.jjrota.model.StatusServico;
import com.jjpublicidade.jjrota.repository.ClienteRepository;
import com.jjpublicidade.jjrota.repository.FechamentoRepository;
import com.jjpublicidade.jjrota.repository.ServicoRepository;

@Service
public class FechamentoService {

    private final FechamentoRepository repository;
    private final ServicoRepository servicoRepository;
    private final ClienteRepository clienteRepository;

    public FechamentoService(FechamentoRepository repository, ServicoRepository servicoRepository,
            ClienteRepository clienteRepository) {
        this.repository = repository;
        this.servicoRepository = servicoRepository;
        this.clienteRepository = clienteRepository;
    }
    // Todos os fechamentos, do mais novo pro mais antigo
    public List<Fechamento> listarTodos() {
        return repository.findAllByOrderByIdDesc();
    }

    // Junta vários serviços num fechamento só (como na planilha)
    public Fechamento gerar(String clienteId, List<String> servicoIds, String periodo, BigDecimal desconto) {
        clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado"));

        if (servicoIds == null || servicoIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escolha pelo menos um serviço");
        }

        List<Servico> servicos = servicoRepository.findAllById(servicoIds);
        if (servicos.size() != servicoIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Algum serviço não foi encontrado");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        double totalHoras = 0;
        StringBuilder itens = new StringBuilder();

        for (Servico s : servicos) {
            if (!s.getClienteId().equals(clienteId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Todos os serviços precisam ser do mesmo cliente");
            }
            if (s.getStatus() == StatusServico.CANCELADO) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Serviço cancelado não entra no fechamento");
            }
            if (repository.existsByServicoIdsContaining(s.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Um dos serviços já está em outro fechamento");
            }
            subtotal = subtotal.add(s.getValor()).add(s.getValorDeslocamento());
            totalHoras += s.getHorasContratadas();
            if (itens.length() > 0) {
                itens.append("; ");
            }
            itens.append(s.getDescricao()).append(" (").append(s.getHorasContratadas()).append("h)");
        }

        BigDecimal descontoFinal = desconto != null ? desconto : BigDecimal.ZERO;
        if (descontoFinal.compareTo(subtotal) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O desconto não pode ser maior que o subtotal");
        }

        Fechamento f = new Fechamento();
        f.setClienteId(clienteId);
        f.setServicoIds(servicoIds);
        f.setPeriodo(periodo);
        f.setTotalHoras(totalHoras);
        f.setSubtotal(subtotal);
        f.setDesconto(descontoFinal);
        f.setTotal(subtotal.subtract(descontoFinal));
        // RN14: a descrição da NFS-e começa com "Prestação de serviço:"
        String horasTexto = totalHoras % 1 == 0
                ? String.valueOf((int) totalHoras)
                : String.valueOf(totalHoras);
        // Descrição da nota: as datas e horas de cada serviço
        DateTimeFormatter dia = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        List<Servico> ordenados = servicos.stream()
                .sorted(Comparator.comparing(Servico::getDataHora))
                .toList();

        String datas;
        if (ordenados.size() == 1) {
            datas = "no dia " + ordenados.get(0).getDataHora().format(dia);
        } else {
            List<String> partes = ordenados.stream().map(s -> {
                String p = s.getDataHora().format(dia) + " (" + s.getHorasContratadas() + "h";
                if (s.getDescricao() != null && !s.getDescricao().isBlank()) {
                    p += " – " + s.getDescricao();
                }
                return p + ")";
            }).toList();
            datas = "nos dias " + String.join(", ", partes.subList(0, partes.size() - 1))
                    + " e " + partes.get(partes.size() - 1);
        }

        f.setNfseDescricao("Prestação de serviço: divulgação em carro de som, "
                + horasTexto + " horas, " + datas + ", referente a " + periodo + ".");
        f.setStatus(StatusPagamento.PENDENTE);
        return repository.save(f);
    }

    public Fechamento buscarPorId(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fechamento não encontrado"));
    }
    // Só exclui fechamento PENDENTE. O pago é histórico do dinheiro que entrou.
    public void excluir(String id) {
        Fechamento f = buscarPorId(id);
        if (f.getStatus() == StatusPagamento.PAGO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Fechamento pago não pode ser excluído");
        }
        repository.delete(f);
    }

    public List<Fechamento> pendentes() {
        return repository.findByStatus(StatusPagamento.PENDENTE);
    }

    public Fechamento registrarNota(String id, String numero) {
        Fechamento f = buscarPorId(id);
        f.setNfseNumero(numero);
        return repository.save(f);
    }

    public Fechamento registrarPagamento(String id, FormaPagamento forma, LocalDate data) {
        Fechamento f = buscarPorId(id);
        if (f.getStatus() == StatusPagamento.PAGO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse fechamento já está pago");
        }
        f.setStatus(StatusPagamento.PAGO);
        f.setFormaPagamento(forma);
        f.setDataPagamento(data != null ? data : LocalDate.now());
        return repository.save(f);
    }
}