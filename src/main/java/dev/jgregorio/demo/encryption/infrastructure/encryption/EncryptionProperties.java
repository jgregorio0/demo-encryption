package dev.jgregorio.demo.encryption.infrastructure.encryption;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@ConfigurationProperties(prefix = "app.encryption")
@Getter
@Setter
@RequiredArgsConstructor
public class EncryptionProperties {
  private String signatureKey;
  private String userKey;
}
