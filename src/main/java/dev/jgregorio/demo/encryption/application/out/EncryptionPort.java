package dev.jgregorio.demo.encryption.application.out;

import java.io.InputStream;
import java.io.OutputStream;

import dev.jgregorio.demo.encryption.domain.EncryptionType;

public interface EncryptionPort {

    void encrypt(InputStream input, OutputStream output, EncryptionType type);

    void decrypt(InputStream input, OutputStream output, EncryptionType type);
}
