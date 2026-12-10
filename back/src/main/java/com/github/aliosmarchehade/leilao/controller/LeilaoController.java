package com.github.aliosmarchehade.leilao.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.github.aliosmarchehade.leilao.model.Leilao;
import com.github.aliosmarchehade.leilao.service.LeilaoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/leilao")
@CrossOrigin(origins = "http://localhost:3000")
public class LeilaoController {

    @Autowired
    private LeilaoService leilaoService;

    private final String UPLOAD_DIR = "uploads/";

    @GetMapping
    public ResponseEntity<Page<Leilao>> buscarTodos(Pageable pageable) {
        return ResponseEntity.ok(leilaoService.buscarTodos(pageable));
    }

    @PostMapping(consumes = "multipart/form-data")
public ResponseEntity<Leilao> inserir(
        @RequestPart("leilao") @Valid Leilao leilao,
        @RequestPart(value = "imagem", required = false) MultipartFile imagem) throws IOException {

    System.out.println("=================================");
    System.out.println("IMAGEM RECEBIDA: " + (imagem != null));
    
    if (imagem != null) {
        System.out.println("NOME: " + imagem.getOriginalFilename());
        System.out.println("TAMANHO: " + imagem.getSize());
        System.out.println("VAZIA: " + imagem.isEmpty());
    }

    if (imagem != null && !imagem.isEmpty()) {
        String nomeArquivo = salvarImagem(imagem);

        System.out.println("IMAGEM SALVA: " + nomeArquivo);

        leilao.setImagemUrl("/uploads/" + nomeArquivo);
    }

    System.out.println("URL DA IMAGEM: " + leilao.getImagemUrl());
    System.out.println("=================================");

    return ResponseEntity.ok(leilaoService.inserir(leilao));
}
    @PutMapping(consumes = "multipart/form-data")
    public ResponseEntity<Leilao> alterar(
            @RequestPart("leilao") @Valid Leilao leilao,
            @RequestPart(value = "imagem", required = false) MultipartFile imagem) throws IOException {

        Leilao leilaoExistente = leilaoService.buscarPorId(leilao.getId());

        // Mantém a imagem antiga caso nenhuma nova seja enviada
        if (imagem != null && !imagem.isEmpty()) {
            String nomeArquivo = salvarImagem(imagem);
            leilao.setImagemUrl("/uploads/" + nomeArquivo);
        } else {
            leilao.setImagemUrl(leilaoExistente.getImagemUrl());
        }

        return ResponseEntity.ok(leilaoService.alterar(leilao));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Leilao> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(leilaoService.buscarPorId(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> excluir(@PathVariable("id") Long id) {
        leilaoService.deletar(id);
        return ResponseEntity.ok("Leilão excluído!");
    }

    private String salvarImagem(MultipartFile imagem) throws IOException {

        Path diretorio = Paths.get(UPLOAD_DIR);

        if (!Files.exists(diretorio)) {
            Files.createDirectories(diretorio);
        }

        String extensao = "";

        String nomeOriginal = imagem.getOriginalFilename();

        if (nomeOriginal != null && nomeOriginal.contains(".")) {
            extensao = nomeOriginal.substring(nomeOriginal.lastIndexOf("."));
        }

        String nomeArquivo = UUID.randomUUID() + extensao;

        Path caminho = diretorio.resolve(nomeArquivo);

        Files.copy(
            imagem.getInputStream(),
            caminho,
            StandardCopyOption.REPLACE_EXISTING
        );

        return nomeArquivo;
    }
}