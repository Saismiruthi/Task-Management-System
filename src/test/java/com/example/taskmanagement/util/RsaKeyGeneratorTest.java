
package com.example.taskmanagement.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class RsaKeyGeneratorTest {

    @TempDir
    Path temp;

    @Test
    void writesKeyPairOnlyToRequestedDirectory() throws Exception {
        RsaKeyGenerator.main(new String[]{temp.toString()});

        String privatePem = Files.readString(temp.resolve("private.pem"));
        String publicPem = Files.readString(temp.resolve("public.pem"));

        assertTrue(privatePem.startsWith("-----BEGIN PRIVATE KEY-----"));
        assertTrue(publicPem.startsWith("-----BEGIN PUBLIC KEY-----"));
        assertTrue(privatePem.length() > 1000);
        assertTrue(publicPem.length() > 300);
    }

    @Test
    void usesSecretsDirectoryOnlyWhenNoOutputPathWasProvided() {
        assertEquals(
                temp,
                RsaKeyGenerator.outputDirectory(new String[0], temp)
        );

        assertEquals(
                Path.of("keys"),
                RsaKeyGenerator.outputDirectory(new String[]{"keys"}, temp)
        );
    }

    @Test
    void createsGeneratorInstance() {
        assertNotNull(new RsaKeyGenerator());
    }
}
