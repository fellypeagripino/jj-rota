package com.jjpublicidade.jjrota.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "fechamentos")
public class Fechamento {

    @Id
    private String id;

    private String clienteId;

    // Associação: o fechamento só guarda os ids dos serviços
    private List<String> servicoIds = new ArrayList<>();

    private String periodo;            // ex.: "12/2026"
    private double totalHoras;
    private BigDecimal subtotal;
    private BigDecimal desconto = BigDecimal.ZERO;
    private BigDecimal total;

    private String nfseDescricao;      // texto pronto pra copiar
    private String nfseNumero;         // você preenche depois de emitir

    private StatusPagamento status = StatusPagamento.PENDENTE;
    private FormaPagamento formaPagamento;
    private LocalDate dataPagamento;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getClienteId() {
		return clienteId;
	}
	public void setClienteId(String clienteId) {
		this.clienteId = clienteId;
	}
	public List<String> getServicoIds() {
		return servicoIds;
	}
	public void setServicoIds(List<String> servicoIds) {
		this.servicoIds = servicoIds;
	}
	public String getPeriodo() {
		return periodo;
	}
	public void setPeriodo(String periodo) {
		this.periodo = periodo;
	}
	public double getTotalHoras() {
		return totalHoras;
	}
	public void setTotalHoras(double totalHoras) {
		this.totalHoras = totalHoras;
	}
	public BigDecimal getSubtotal() {
		return subtotal;
	}
	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}
	public BigDecimal getDesconto() {
		return desconto;
	}
	public void setDesconto(BigDecimal desconto) {
		this.desconto = desconto;
	}
	public BigDecimal getTotal() {
		return total;
	}
	public void setTotal(BigDecimal total) {
		this.total = total;
	}
	public String getNfseDescricao() {
		return nfseDescricao;
	}
	public void setNfseDescricao(String nfseDescricao) {
		this.nfseDescricao = nfseDescricao;
	}
	public String getNfseNumero() {
		return nfseNumero;
	}
	public void setNfseNumero(String nfseNumero) {
		this.nfseNumero = nfseNumero;
	}
	public StatusPagamento getStatus() {
		return status;
	}
	public void setStatus(StatusPagamento status) {
		this.status = status;
	}
	public FormaPagamento getFormaPagamento() {
		return formaPagamento;
	}
	public void setFormaPagamento(FormaPagamento formaPagamento) {
		this.formaPagamento = formaPagamento;
	}
	public LocalDate getDataPagamento() {
		return dataPagamento;
	}
	public void setDataPagamento(LocalDate dataPagamento) {
		this.dataPagamento = dataPagamento;
	}
    
}