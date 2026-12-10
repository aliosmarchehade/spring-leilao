// package com.github.aliosmarchehade.leilao.controller;
// import java.io.IOException;
// import java.nio.file.Files;
// import java.nio.file.Path;
// import java.nio.file.Paths;
// import java.nio.file.StandardCopyOption;
// import java.util.UUID;

// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;
// import org.springframework.web.multipart.MultipartFile;

// @RestController
// @RequestMapping("/upload")
// public class UploadController {

//     private final String DIRETORIO = "uploads/leiloes/";

//     @PostMapping("/imagem")
//     public ResponseEntity<String> uploadImagem(
//             @RequestParam("file") MultipartFile file) {

//         try {

//             Path diretorio = Paths.get(DIRETORIO);

//             if (!Files.exists(diretorio)) {
//                 Files.createDirectories(diretorio);
//             }

//             String nomeArquivo =
//                     UUID.randomUUID() + "_" + file.getOriginalFilename();

//             Path caminho = diretorio.resolve(nomeArquivo);

//             Files.copy(
//                     file.getInputStream(),
//                     caminho,
//                     StandardCopyOption.REPLACE_EXISTING
//             );

//             String url = "/uploads/leiloes/" + nomeArquivo;

//             return ResponseEntity.ok(url);

//         } catch (IOException e) {

//             return ResponseEntity
//                     .internalServerError()
//                     .body("Erro ao salvar imagem");
//         }
//     }
// }