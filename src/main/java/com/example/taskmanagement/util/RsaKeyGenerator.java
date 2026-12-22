
package com.example.taskmanagement.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

public class RsaKeyGenerator {

    public static void main(String[] args) throws Exception {

        // Generate RSA key pair
        KeyPairGenerator generator =
                KeyPairGenerator.getInstance("RSA");

        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        // Convert private key to PEM format
        String privateKey = convertToPem(
                "PRIVATE KEY",
                keyPair.getPrivate().getEncoded()
        );

        // Convert public key to PEM format
        String publicKey = convertToPem(
                "PUBLIC KEY",
                keyPair.getPublic().getEncoded()
        );

        // Create secrets folder
        Path outputDirectory = outputDirectory(args, Path.of("secrets"));
        Files.createDirectories(outputDirectory);

        // Save both keys
        Files.writeString(
                outputDirectory.resolve("private.pem"),
                privateKey
        );

        Files.writeString(
                outputDirectory.resolve("public.pem"),
                publicKey
        );

        System.out.println("RSA Keys Generated Successfully!");
    }

    static Path outputDirectory(String[] args, Path defaultDirectory) {
        return args.length == 0 ? defaultDirectory : Path.of(args[0]);
    }

    private static String convertToPem(
            String type, byte[] encoded) {

        String base64 = Base64.getMimeEncoder(
                64, new byte[]{'\n'}
        ).encodeToString(encoded);

        return "-----BEGIN " + type + "-----\n"
                + base64 + "\n"
                + "-----END " + type + "-----\n";
    }
}
