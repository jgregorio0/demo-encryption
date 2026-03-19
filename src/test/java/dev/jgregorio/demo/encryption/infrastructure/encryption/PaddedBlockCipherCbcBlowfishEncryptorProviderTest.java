package dev.jgregorio.demo.encryption.infrastructure.encryption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.jgregorio.demo.encryption.domain.EncryptionException;
import dev.jgregorio.demo.encryption.domain.EncryptionType;

@ExtendWith(MockitoExtension.class)
class PaddedBlockCipherCbcBlowfishEncryptorProviderTest {

    @Mock
    private EncryptionProperties properties;

    private PaddedBlockCipherCbcBlowfishEncryptorProvider provider;

    private static final String SIGNATURE_KEY = "sig-secret-key-123!";
    private static final String USER_KEY = "user-secret-key-456@";

    @BeforeEach
    void setUp() {
        lenient().when(properties.getSignatureKey()).thenReturn(SIGNATURE_KEY);
        lenient().when(properties.getUserKey()).thenReturn(USER_KEY);
        provider = new PaddedBlockCipherCbcBlowfishEncryptorProvider(properties);
    }

    @Test
    void testEncryptDecryptStream_Signature() throws Exception {
        String plainText = "Streaming data for signature verification";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(plainText.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream();

        provider.encrypt(inputStream, encryptedStream, EncryptionType.SIGNATURE);

        byte[] encryptedBytes = encryptedStream.toByteArray();
        assertTrue(encryptedBytes.length > 0);

        ByteArrayInputStream decryptInputStream = new ByteArrayInputStream(encryptedBytes);
        ByteArrayOutputStream decryptedStream = new ByteArrayOutputStream();

        provider.decrypt(decryptInputStream, decryptedStream, EncryptionType.SIGNATURE);

        String decryptedText = decryptedStream.toString(StandardCharsets.UTF_8);
        assertEquals(plainText, decryptedText);
    }

    @Test
    void testEncryptDecryptStream_WorkerAttendance() throws Exception {
        String plainText = "Streaming data for worker attendance logs. This could be a very large file.";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(plainText.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream();

        provider.encrypt(inputStream, encryptedStream, EncryptionType.WORKER_ATTENDANCE);

        byte[] encryptedBytes = encryptedStream.toByteArray();
        assertTrue(encryptedBytes.length > 0);

        ByteArrayInputStream decryptInputStream = new ByteArrayInputStream(encryptedBytes);
        ByteArrayOutputStream decryptedStream = new ByteArrayOutputStream();

        provider.decrypt(decryptInputStream, decryptedStream, EncryptionType.WORKER_ATTENDANCE);

        String decryptedText = decryptedStream.toString(StandardCharsets.UTF_8);
        assertEquals(plainText, decryptedText);
    }

    @Test
    void testDecryptStreamCorruptedData_ThrowsException() {
        byte[] corruptedBytes = "short".getBytes();
        ByteArrayInputStream in = new ByteArrayInputStream(corruptedBytes);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        assertThrows(EncryptionException.class, () -> provider.decrypt(in, out, EncryptionType.SIGNATURE));
    }
}
