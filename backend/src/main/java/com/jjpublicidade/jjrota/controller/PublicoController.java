package com.jjpublicidade.jjrota.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.jjpublicidade.jjrota.model.Cliente;
import com.jjpublicidade.jjrota.model.Saida;
import com.jjpublicidade.jjrota.model.StatusServico;
import com.jjpublicidade.jjrota.repository.ClienteRepository;
import com.jjpublicidade.jjrota.repository.ServicoRepository;

// Página do cliente: aberta pelo link, sem senha
@RestController
@RequestMapping("/api/publico")
public class PublicoController {

    // RN13 + LGPD: o cliente vê só o necessário, sem valores nem dados internos
    public record ServicoPublico(String descricao, String cidade, LocalDateTime dataHora,
            Integer horasContratadas, double horasCumpridas, StatusServico status,
            List<Saida> saidas) {}

    public record ComprovantePublico(String cliente, List<ServicoPublico> servicos) {}

    private final ClienteRepository clienteRepository;
    private final ServicoRepository servicoRepository;

    public PublicoController(ClienteRepository clienteRepository, ServicoRepository servicoRepository) {
        this.clienteRepository = clienteRepository;
        this.servicoRepository = servicoRepository;
    }

    // Usado pelo cron-job.org a cada 10 min para o servidor do Render não dormir
    @GetMapping("/ping")
    public String ping() {
        return "ok";
    }
    
    @GetMapping("/{tokenAcesso}")
    public ComprovantePublico comprovantes(@PathVariable String tokenAcesso) {
        Cliente cliente = clienteRepository.findByTokenAcesso(tokenAcesso)
                .filter(c -> c.isAtivo())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Comprovante não encontrado"));

        List<ServicoPublico> servicos = servicoRepository
                .findByClienteIdOrderByDataHoraDesc(cliente.getId()).stream()
                .filter(s -> s.getStatus() != StatusServico.CANCELADO)
                .map(s -> new ServicoPublico(s.getDescricao(), s.getCidade(), s.getDataHora(),
                        s.getHorasContratadas(), s.horasCumpridas(), s.getStatus(), s.getSaidas()))
                .toList();

        return new ComprovantePublico(cliente.getNome(), servicos);
    }
}