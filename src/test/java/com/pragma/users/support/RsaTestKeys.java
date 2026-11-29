package com.pragma.users.support;

import org.springframework.core.io.ByteArrayResource;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public record RsaTestKeys(ByteArrayResource privateKey, ByteArrayResource publicKey) {

    public static RsaTestKeys generate() throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();

        return new RsaTestKeys(
                toPem(pair.getPrivate().getEncoded(), "PRIVATE KEY"),
                toPem(pair.getPublic().getEncoded(), "PUBLIC KEY")
        );
    }

    private static ByteArrayResource toPem(byte[] key, String type) {
        String base64 = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(key);
        String pem = "-----BEGIN " + type + "-----\n"
                + base64
                + "\n-----END " + type + "-----\n";
        return new ByteArrayResource(pem.getBytes(StandardCharsets.US_ASCII));
    }
}
