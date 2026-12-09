package com.jjpublicidade.jjrota.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Saida {

    private int numero;
    private Turno turno;

    private LocalDateTime inicio;
    private LocalDateTime fim;

    private Localizacao localInicio;
    private Localizacao localFim;

    private String rua;

    // RN03: quando você esquece de apertar "Iniciar" na hora
    private boolean registroManual;
    private String justificativa;
    
    // Vídeo de comprovação (RNF06): nome do arquivo e quando expira (90 dias)
    private String videoArquivo;
    private LocalDate videoExpiraEm;
    

    public String getVideoArquivo() {
		return videoArquivo;
	}

	public void setVideoArquivo(String videoArquivo) {
		this.videoArquivo = videoArquivo;
	}

	public LocalDate getVideoExpiraEm() {
		return videoExpiraEm;
	}

	public void setVideoExpiraEm(LocalDate videoExpiraEm) {
		this.videoExpiraEm = videoExpiraEm;
	}

	public boolean emAndamento() {
        return inicio != null && fim == null;
    }

    public long minutos() {
        if (inicio == null || fim == null) {
            return 0;
        }
        return Duration.between(inicio, fim).toMinutes();
        
    }

	public int getNumero() {
		return numero;
	}

	public void setNumero(int numero) {
		this.numero = numero;
	}

	public Turno getTurno() {
		return turno;
	}

	public void setTurno(Turno turno) {
		this.turno = turno;
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public void setInicio(LocalDateTime inicio) {
		this.inicio = inicio;
	}

	public LocalDateTime getFim() {
		return fim;
	}

	public void setFim(LocalDateTime fim) {
		this.fim = fim;
	}

	public Localizacao getLocalInicio() {
		return localInicio;
	}

	public void setLocalInicio(Localizacao localInicio) {
		this.localInicio = localInicio;
	}

	public Localizacao getLocalFim() {
		return localFim;
	}

	public void setLocalFim(Localizacao localFim) {
		this.localFim = localFim;
	}

	public String getRua() {
		return rua;
	}

	public void setRua(String rua) {
		this.rua = rua;
	}

	public boolean isRegistroManual() {
		return registroManual;
	}

	public void setRegistroManual(boolean registroManual) {
		this.registroManual = registroManual;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}
}