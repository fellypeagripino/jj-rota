package com.jjpublicidade.jjrota.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.jjpublicidade.jjrota.model.Localizacao;
import com.jjpublicidade.jjrota.model.Servico;
import com.jjpublicidade.jjrota.model.Turno;
import com.jjpublicidade.jjrota.service.ServicoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/servicos")
public class ServicoController {

    // Formatos simples do que chega no corpo do pedido
    public record RemarcarRequest(LocalDateTime dataHora) {}
    public record CancelarRequest(String motivo) {}
    public record IniciarSaidaRequest(Turno turno, Double latitude, Double longitude, String rua) {}
    public record FinalizarSaidaRequest(Double latitude, Double longitude) {}
    public record SaidaManualRequest(Turno turno, LocalDateTime inicio, LocalDateTime fim,
            String rua, String justificativa) {}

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
    @PostMapping("/{id}/saidas")
    public Servico iniciarSaida(@PathVariable String id, @RequestBody IniciarSaidaRequest pedido) {
        return service.iniciarSaida(id, pedido.turno(),
                local(pedido.latitude(), pedido.longitude()), pedido.rua());
    }

    @PatchMapping("/{id}/saidas/finalizar")
    public Servico finalizarSaida(@PathVariable String id, @RequestBody FinalizarSaidaRequest pedido) {
        return service.finalizarSaida(id, local(pedido.latitude(), pedido.longitude()));
    }

    @PostMapping("/{id}/saidas/manual")
    public Servico saidaManual(@PathVariable String id, @RequestBody SaidaManualRequest pedido) {
        return service.registrarSaidaManual(id, pedido.turno(), pedido.inicio(),
                pedido.fim(), pedido.rua(), pedido.justificativa());
    }

    @PostMapping(value = "/{id}/saidas/{numero}/video", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Servico enviarVideo(@PathVariable String id, @PathVariable int numero,
            @RequestParam("video") MultipartFile video) {
        return service.anexarVideo(id, numero, video);
    }
    
    @GetMapping("/cliente/{clienteId}")
    public List<Servico> doCliente(@PathVariable String clienteId) {
        return service.doCliente(clienteId);
    }
    // Se o celular não mandou a localização, guarda vazio
    private Localizacao local(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }
        return new Localizacao(latitude, longitude);
    }
}