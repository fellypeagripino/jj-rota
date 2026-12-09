package com.jjpublicidade.jjrota.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StorageService {

    // Segurança: só aceita nomes criados pelo próprio sistema (ex.: 3f2a...-....mp4)
    // Assim ninguém consegue pedir outros arquivos do servidor pelo endereço
    private static final Pattern NOME_VALIDO = Pattern.compile("^[a-f0-9\\-]{36}\\.mp4$");

    private final Path pasta;

    public StorageService(@Value("${jjrota.videos.pasta:videos}") String pasta) throws IOException {
        this.pasta = Paths.get(pasta).toAbsolutePath().normalize();
        Files.createDirectories(this.pasta);
    }

    public String salvarVideo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie um arquivo de vídeo");
        }
        if (!"video/mp4".equals(arquivo.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O vídeo precisa estar no formato MP4");
        }
        String nome = UUID.randomUUID() + ".mp4";
        try (InputStream entrada = arquivo.getInputStream()) {
            Files.copy(entrada, pasta.resolve(nome), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível salvar o vídeo");
        }
        return nome;
    }

    public Resource carregar(String nome) {
        if (nome == null || !NOME_VALIDO.matcher(nome).matches()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vídeo não encontrado");
        }
        Path caminho = pasta.resolve(nome);
        if (!Files.exists(caminho)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vídeo não encontrado (pode ter expirado)");
        }
        return new FileSystemResource(caminho);
    }

    public void apagar(String nome) {
        if (nome == null || !NOME_VALIDO.matcher(nome).matches()) {
            return;
        }
        try {
            Files.deleteIfExists(pasta.resolve(nome));
        } catch (IOException e) {
            // se não conseguir apagar agora, tenta de novo na próxima rodada
        }
    }
}