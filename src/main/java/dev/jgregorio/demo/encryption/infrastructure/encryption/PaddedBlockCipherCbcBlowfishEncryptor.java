package dev.jgregorio.demo.encryption.infrastructure.encryption;

import org.bouncycastle.crypto.BufferedBlockCipher;
import org.bouncycastle.crypto.CryptoException;
import org.bouncycastle.crypto.engines.BlowfishEngine;
import org.bouncycastle.crypto.modes.CBCBlockCipher;
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class PaddedBlockCipherCbcBlowfishEncryptor {

  private final KeyParameter key;
  private final SecureRandom secureRandom;

  public PaddedBlockCipherCbcBlowfishEncryptor(byte[] key) {
    this.key = new KeyParameter(key);
    this.secureRandom = new SecureRandom();
  }

  public PaddedBlockCipherCbcBlowfishEncryptor(String key) {
    this(key.getBytes(StandardCharsets.UTF_8));
  }

  private BufferedBlockCipher createCipher() {
    return new PaddedBufferedBlockCipher(new CBCBlockCipher(new BlowfishEngine()));
  }

  public byte[] encrypt(byte[] data) throws CryptoException {
    if (data == null || data.length == 0) {
      return new byte[0];
    }

    byte[] iv = new byte[8]; // Blowfish block size is 8 bytes
    secureRandom.nextBytes(iv);

    BufferedBlockCipher cipher = createCipher();
    cipher.init(true, new ParametersWithIV(key, iv));

    int size = cipher.getOutputSize(data.length);
    byte[] result = new byte[size];
    int olen = cipher.processBytes(data, 0, data.length, result, 0);
    olen += cipher.doFinal(result, olen);

    if (olen < size) {
      byte[] tmp = new byte[olen];
      System.arraycopy(result, 0, tmp, 0, olen);
      result = tmp;
    }

    // Prepend IV to the encrypted data
    byte[] finalResult = new byte[iv.length + result.length];
    System.arraycopy(iv, 0, finalResult, 0, iv.length);
    System.arraycopy(result, 0, finalResult, iv.length, result.length);

    return finalResult;
  }

  public byte[] decrypt(byte[] data) throws CryptoException {
    if (data == null || data.length == 0) {
      return new byte[0];
    }
    
    if (data.length <= 8) {
      throw new CryptoException("Invalid data length: missing IV");
    }

    byte[] iv = new byte[8];
    System.arraycopy(data, 0, iv, 0, 8);

    byte[] cipherText = new byte[data.length - 8];
    System.arraycopy(data, 8, cipherText, 0, data.length - 8);

    BufferedBlockCipher cipher = createCipher();
    cipher.init(false, new ParametersWithIV(key, iv));

    int size = cipher.getOutputSize(cipherText.length);
    byte[] result = new byte[size];
    int olen = cipher.processBytes(cipherText, 0, cipherText.length, result, 0);
    olen += cipher.doFinal(result, olen);

    if (olen < size) {
      byte[] tmp = new byte[olen];
      System.arraycopy(result, 0, tmp, 0, olen);
      result = tmp;
    }

    return result;
  }

  public void encryptStream(InputStream in, OutputStream out) throws CryptoException, IOException {
    byte[] iv = new byte[8];
    secureRandom.nextBytes(iv);
    out.write(iv);
    
    BufferedBlockCipher cipher = createCipher();
    cipher.init(true, new ParametersWithIV(key, iv));
    
    processStream(in, out, cipher);
  }

  public void decryptStream(InputStream in, OutputStream out) throws CryptoException, IOException {
    byte[] iv = new byte[8];
    int read = in.read(iv);
    if (read < 8) {
        throw new CryptoException("Invalid stream: missing IV");
    }
    
    BufferedBlockCipher cipher = createCipher();
    cipher.init(false, new ParametersWithIV(key, iv));
    
    processStream(in, out, cipher);
  }

  private void processStream(InputStream in, OutputStream out, BufferedBlockCipher cipher) throws CryptoException, IOException {
    byte[] buffer = new byte[4096];
    byte[] outBuffer = new byte[cipher.getUpdateOutputSize(buffer.length)];
    
    int numRead;
    while ((numRead = in.read(buffer)) != -1) {
        int outLen = cipher.processBytes(buffer, 0, numRead, outBuffer, 0);
        if (outLen > 0) {
            out.write(outBuffer, 0, outLen);
        }
    }
    
    byte[] finalOut = new byte[cipher.getOutputSize(0)];
    int finalOutLen = cipher.doFinal(finalOut, 0);
    if (finalOutLen > 0) {
        out.write(finalOut, 0, finalOutLen);
    }
  }
}
