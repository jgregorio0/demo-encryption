package dev.jgregorio.demo.encryption.domain;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.stereotype.Service;

import dev.jgregorio.demo.encryption.application.in.DecryptSignatureUseCase;
import dev.jgregorio.demo.encryption.application.in.EncryptSignatureUseCase;
import dev.jgregorio.demo.encryption.application.out.EncryptionPort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EncryptionService implements EncryptSignatureUseCase, DecryptSignatureUseCase {

    private final EncryptionPort encryptionPort;

    @Override
    public String encryptSignature(String value) {
        try (ByteArrayInputStream in = new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            encryptionPort.encrypt(in, out, EncryptionType.SIGNATURE);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            throw new EncryptionException("Could not encrypt data", e);
        }
    }

    @Override
    public String decryptSignature(String value) {
        try (ByteArrayInputStream in = new ByteArrayInputStream(decodeBase64(value));
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            encryptionPort.decrypt(in, out, EncryptionType.SIGNATURE);
            return out.toString(StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new EncryptionException("Could not decrypt data", e);
        }
    }

    private byte[] decodeBase64(String value) {
        return Base64.getDecoder().decode(value);
    }
}
