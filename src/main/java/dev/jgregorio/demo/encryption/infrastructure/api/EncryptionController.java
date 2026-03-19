package dev.jgregorio.demo.encryption.infrastructure.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.jgregorio.demo.encryption.application.in.DecryptSignatureUseCase;
import dev.jgregorio.demo.encryption.application.in.EncryptSignatureUseCase;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/encryptions")
@RequiredArgsConstructor
public class EncryptionController {

    private final EncryptSignatureUseCase encryptSignatureUseCase;
    private final DecryptSignatureUseCase decryptSignatureUseCase;

    @PostMapping
    public ResponseEntity<String> encrypt(
            @RequestParam final String value) {
        String encrypted = encryptSignatureUseCase.encryptSignature(value);
        return ResponseEntity.ok(encrypted);
    }

    @GetMapping
    public ResponseEntity<String> decrypt(
            @RequestParam final String value) {
        String decrypted = decryptSignatureUseCase.decryptSignature(value);
        return ResponseEntity.ok(decrypted);
    }
}
