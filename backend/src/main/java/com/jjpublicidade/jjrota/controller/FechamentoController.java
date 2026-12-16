package com.jjpublicidade.jjrota.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.jjpublicidade.jjrota.model.Fechamento;
import com.jjpublicidade.jjrota.model.FormaPagamento;
import com.jjpublicidade.jjrota.service.FechamentoService;

@RestController
@RequestMapping("/api/fechamentos")
public class FechamentoController {

    public record GerarRequest(String clienteId, List<String> servicoIds, String periodo, BigDecimal desconto) {}
    public record NotaRequest(String numero) {}
    public record PagamentoRequest(FormaPagamento forma, LocalDate data) {}

    private final FechamentoService service;

    public FechamentoController(FechamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Fechamento gerar(@RequestBody GerarRequest pedido) {
        return service.gerar(pedido.clienteId(), pedido.servicoIds(), pedido.periodo(), pedido.desconto());
    }

    // Quem está devendo
    @GetMapping("/pendentes")
    public List<Fechamento> pendentes() {
        return service.pendentes();
    }

    @GetMapping("/{id}")
    public Fechamento buscar(@PathVariable String id) {
        return service.buscarPorId(id);
    }

    @PatchMapping("/{id}/nota")
    public Fechamento registrarNota(@PathVariable String id, @RequestBody NotaRequest pedido) {
        return service.registrarNota(id, pedido.numero());
    }

    @PatchMapping("/{id}/pagamento")
    public Fechamento registrarPagamento(@PathVariable String id, @RequestBody PagamentoRequest pedido) {
        return service.registrarPagamento(id, pedido.forma(), pedido.data());
    }
    
    @GetMapping
    public List<Fechamento> listar() {
        return service.listarTodos();
    }
    // DELETE /api/fechamentos/{id} → só exclui se estiver pendente
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        service.excluir(id);
    }
}