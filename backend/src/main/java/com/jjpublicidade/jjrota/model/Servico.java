package com.jjpublicidade.jjrota.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.ArrayList;
import java.util.List;


@Document(collection = "servicos")
public class Servico {

    @Id
    private String id;

    @NotBlank(message = "O cliente é obrigatório")
    private String clienteId;

    // Quem pediu (ex.: Maria, da Secretaria de Saúde)
    private String solicitanteNome;
    private String solicitanteSetor;

    @NotNull(message = "O tipo de serviço é obrigatório")
    private TipoServico tipo;

    private String descricao;

    @NotBlank(message = "A cidade é obrigatória")
    private String cidade;

    @NotNull(message = "A data e o horário são obrigatórios")
    private LocalDateTime dataHora;

    @NotNull(message = "A quantidade de horas é obrigatória")
    @Positive(message = "A quantidade de horas deve ser maior que zero")
    private Integer horasContratadas;

    private BigDecimal valor;
    private BigDecimal valorDeslocamento = BigDecimal.ZERO;

    private boolean planoDigna;

    private StatusServico status;

    private String motivoCancelamento;
    
    // Composição: as saídas vivem dentro do serviço
    private List<Saida> saidas = new ArrayList<>();

    // Horário em que o serviço termina (início + horas contratadas)
    public LocalDateTime fimPrevisto() {
        return dataHora.plusHours(horasContratadas);
    }

    // Soma o tempo de todas as saídas finalizadas
    public double horasCumpridas() {
        long minutos = saidas.stream().mapToLong(Saida::minutos).sum();
        return Math.round(minutos / 60.0 * 100) / 100.0;
    }
    
	public List<Saida> getSaidas() {
		return saidas;
	}

	public void setSaidas(List<Saida> saidas) {
		this.saidas = saidas;
	}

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

	public String getSolicitanteNome() {
		return solicitanteNome;
	}

	public void setSolicitanteNome(String solicitanteNome) {
		this.solicitanteNome = solicitanteNome;
	}

	public String getSolicitanteSetor() {
		return solicitanteSetor;
	}

	public void setSolicitanteSetor(String solicitanteSetor) {
		this.solicitanteSetor = solicitanteSetor;
	}

	public TipoServico getTipo() {
		return tipo;
	}

	public void setTipo(TipoServico tipo) {
		this.tipo = tipo;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getCidade() {
		return cidade;
	}

	public void setCidade(String cidade) {
		this.cidade = cidade;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}

	public void setDataHora(LocalDateTime dataHora) {
		this.dataHora = dataHora;
	}

	public Integer getHorasContratadas() {
		return horasContratadas;
	}

	public void setHorasContratadas(Integer horasContratadas) {
		this.horasContratadas = horasContratadas;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public void setValor(BigDecimal valor) {
		this.valor = valor;
	}

	public BigDecimal getValorDeslocamento() {
		return valorDeslocamento;
	}

	public void setValorDeslocamento(BigDecimal valorDeslocamento) {
		this.valorDeslocamento = valorDeslocamento;
	}

	public boolean isPlanoDigna() {
		return planoDigna;
	}

	public void setPlanoDigna(boolean planoDigna) {
		this.planoDigna = planoDigna;
	}

	public StatusServico getStatus() {
		return status;
	}

	public void setStatus(StatusServico status) {
		this.status = status;
	}

	public String getMotivoCancelamento() {
		return motivoCancelamento;
	}

	public void setMotivoCancelamento(String motivoCancelamento) {
		this.motivoCancelamento = motivoCancelamento;
	}
}