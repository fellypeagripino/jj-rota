package com.jjpublicidade.jjrota.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.jjpublicidade.jjrota.model.Cliente;
import com.jjpublicidade.jjrota.repository.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public Cliente cadastrar(Cliente cliente) {
        if (cliente.getCpfCnpj() != null && !cliente.getCpfCnpj().isBlank()
                && repository.existsByCpfCnpj(cliente.getCpfCnpj())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe um cliente cadastrado com esse CPF/CNPJ");
        }
    	
    	
        cliente.setId(null);          // o Mongo cria o id
        cliente.setAtivo(true);       // todo cliente novo começa ativo
        cliente.gerarTokenAcesso();   // cria o código do link
        return repository.save(cliente);
    }

    public List<Cliente> listarAtivos() {
        return repository.findByAtivoTrue();
    }

    public Cliente buscarPorId(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cliente não encontrado"));
    }

    public Cliente atualizar(String id, Cliente dados) {
        Cliente cliente = buscarPorId(id);
        cliente.setNome(dados.getNome());
        cliente.setTipo(dados.getTipo());
        cliente.setCpfCnpj(dados.getCpfCnpj());
        cliente.setTelefone(dados.getTelefone());
        cliente.setCidade(dados.getCidade());
        return repository.save(cliente);
    }

    public void inativar(String id) {
        Cliente cliente = buscarPorId(id);
        cliente.inativar();
        repository.save(cliente);
    }
}