package dev.jgregorio.demo.encryption.infrastructure.encryption;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import dev.jgregorio.demo.encryption.application.out.EncryptionPort;
import dev.jgregorio.demo.encryption.domain.EncryptionException;
import dev.jgregorio.demo.encryption.domain.EncryptionType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaddedBlockCipherCbcBlowfishEncryptorProvider implements EncryptionPort {

    private final EncryptionProperties properties;

    private final Map<EncryptionType, PaddedBlockCipherCbcBlowfishEncryptor> encryptors = new ConcurrentHashMap<>();

    private static EncryptionException handleEncryptorException(String message, Exception e) {
        log.error(message, e);
        throw new EncryptionException(message, e);
    }

    @Override
    public void encrypt(InputStream input, OutputStream output, EncryptionType type) {
        try {
            getEncryptor(type).encryptStream(input, output);
        } catch (Exception e) {
            throw handleEncryptorException("Could not encrypt data stream", e);
        }
    }

    @Override
    public void decrypt(InputStream input, OutputStream output, EncryptionType type) {
        try {
            getEncryptor(type).decryptStream(input, output);
        } catch (Exception e) {
            throw handleEncryptorException("Could not decrypt data stream", e);
        }
    }

    private PaddedBlockCipherCbcBlowfishEncryptor getEncryptor(EncryptionType type) {
        return encryptors.computeIfAbsent(type, k -> switch (k) {
            case SIGNATURE -> new PaddedBlockCipherCbcBlowfishEncryptor(properties.getSignatureKey());
            case WORKER_ATTENDANCE -> new PaddedBlockCipherCbcBlowfishEncryptor(properties.getUserKey());
        });
    }

}
