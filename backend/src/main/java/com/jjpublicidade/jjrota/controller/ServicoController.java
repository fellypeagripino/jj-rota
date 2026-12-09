package com.jjpublicidade.jjrota.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.jjpublicidade.jjrota.model.Servico;
import com.jjpublicidade.jjrota.service.ServicoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/servicos")
public class ServicoController {

    // Formatos simples do que chega no corpo do pedido
    public record RemarcarRequest(LocalDateTime dataHora) {}
    public record CancelarRequest(String motivo) {}

    private final ServicoService service;

    public ServicoController(ServicoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Servico registrar(@Valid @RequestBody Servico servico) {
        return service.registrar(servico);
    }

    // Ex.: /api/servicos?inicio=2026-12-10&fim=2026-12-16
    @GetMapping
    public List<Servico> agenda(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return service.agenda(inicio, fim != null ? fim : inicio);
    }

    @GetMapping("/{id}")
    public Servico buscar(@PathVariable String id) {
        return service.buscarPorId(id);
    }

    @PatchMapping("/{id}/remarcar")
    public Servico remarcar(@PathVariable String id, @RequestBody RemarcarRequest pedido) {
        return service.remarcar(id, pedido.dataHora());
    }

    @PatchMapping("/{id}/cancelar")
    public Servico cancelar(@PathVariable String id, @RequestBody CancelarRequest pedido) {
        return service.cancelar(id, pedido.motivo());
    }
}