package dev.jgregorio.demo.encryption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = Application.class)
public class EncryptionIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void encrypt_shouldReturnValueEncrypted() {
        // Given
        String input = "value";
        String expectedOutput = "by3JEvs1tIVibH83F2wHfQ==";
        // When
        ResponseEntity<String> response = restTemplate.postForEntity("/encryptions?value=" + input, null, String.class);
        // Then
        assertEquals(200, response.getStatusCode().value());
        var encrypted = response.getBody();
        assertNotNull(encrypted);
        assertEquals(expectedOutput, encrypted);
    }

    @Test
    void decrypt_shouldReturnValueDecrypted() {
        // Given
        String input = "by3JEvs1tIVibH83F2wHfQ==";
        String expectedOutput = "value";
        // When
        ResponseEntity<String> response = restTemplate.getForEntity("/encryptions?value=" + input, String.class);
        // Then
        assertEquals(200, response.getStatusCode().value());
        var decrypted = response.getBody();
        assertNotNull(decrypted);
        assertEquals(expectedOutput, decrypted);
    }
}
