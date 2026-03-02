package com.raven.calculator.configuration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private File tempPrivateKeyFile;
    private File tempPublicKeyFile;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();

        tempPrivateKeyFile = File.createTempFile("test_private", ".pem");
        String privateKeyPem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(kp.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";
        Files.writeString(tempPrivateKeyFile.toPath(), privateKeyPem);

        tempPublicKeyFile = File.createTempFile("test_public", ".pem");
        String publicKeyPem = "-----BEGIN PUBLIC KEY-----\n"
                + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(kp.getPublic().getEncoded())
                + "\n-----END PUBLIC KEY-----";
        Files.writeString(tempPublicKeyFile.toPath(), publicKeyPem);

        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "pathPrivateSecret", tempPrivateKeyFile.getAbsolutePath());
        ReflectionTestUtils.setField(jwtUtil, "pathPublicSecret", tempPublicKeyFile.getAbsolutePath());
    }

    @AfterEach
    void tearDown() {
        tempPrivateKeyFile.delete();
        tempPublicKeyFile.delete();
    }

    @Test
    void generateToken_shouldReturnNonEmptyToken() {
        String token = jwtUtil.generateToken("test@example.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertEquals(3, token.split("\\.").length, "JWT should have 3 parts separated by '.'");
    }

    @Test
    void validateToken_withValidToken_shouldReturnTrue() {
        String token = jwtUtil.generateToken("test@example.com");

        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_withMalformedToken_shouldReturnFalse() {
        assertFalse(jwtUtil.validateToken("malformed.token.value"));
    }

    @Test
    void validateToken_withEmptyString_shouldReturnFalse() {
        assertFalse(jwtUtil.validateToken(""));
    }

    @Test
    void validateToken_withRandomString_shouldReturnFalse() {
        assertFalse(jwtUtil.validateToken("not-a-jwt-at-all"));
    }

    @Test
    void extractUsername_shouldReturnSubjectUsedDuringGeneration() {
        String email = "user@domain.com";
        String token = jwtUtil.generateToken(email);

        String extracted = jwtUtil.extractUsername(token);

        assertEquals(email, extracted);
    }

    @Test
    void extractExpiration_shouldReturnFutureDate() {
        String token = jwtUtil.generateToken("test@example.com");

        Date expiration = jwtUtil.extractExpiration(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()), "Expiration should be in the future");
    }

    @Test
    void extractExpiration_shouldExpireApproximatelyInOneMinute() {
        long beforeGeneration = System.currentTimeMillis();
        String token = jwtUtil.generateToken("test@example.com");
        long afterGeneration = System.currentTimeMillis();

        Date expiration = jwtUtil.extractExpiration(token);
        long expirationMs = expiration.getTime();

        long expectedMin = beforeGeneration + 55_000;
        long expectedMax = afterGeneration + 65_000;
        assertTrue(expirationMs >= expectedMin && expirationMs <= expectedMax,
                "Token should expire approximately 1 minute after creation");
    }

    @Test
    void generateToken_differentUsers_shouldProduceDifferentTokens() {
        String token1 = jwtUtil.generateToken("user1@example.com");
        String token2 = jwtUtil.generateToken("user2@example.com");

        assertNotEquals(token1, token2);
    }

    @Test
    void validateToken_withTokenSignedByDifferentKey_shouldReturnFalse() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair differentKp = kpg.generateKeyPair();

        JwtUtil otherUtil = new JwtUtil();
        File otherPrivate = File.createTempFile("other_private", ".pem");
        File otherPublic = File.createTempFile("other_public", ".pem");
        try {
            Files.writeString(otherPrivate.toPath(),
                    "-----BEGIN PRIVATE KEY-----\n"
                            + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(differentKp.getPrivate().getEncoded())
                            + "\n-----END PRIVATE KEY-----");
            Files.writeString(otherPublic.toPath(),
                    "-----BEGIN PUBLIC KEY-----\n"
                            + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(differentKp.getPublic().getEncoded())
                            + "\n-----END PUBLIC KEY-----");

            ReflectionTestUtils.setField(otherUtil, "pathPrivateSecret", otherPrivate.getAbsolutePath());
            ReflectionTestUtils.setField(otherUtil, "pathPublicSecret", otherPublic.getAbsolutePath());

            String tokenFromOtherKey = otherUtil.generateToken("test@example.com");

            assertFalse(jwtUtil.validateToken(tokenFromOtherKey),
                    "Token signed by a different private key should fail validation");
        } finally {
            otherPrivate.delete();
            otherPublic.delete();
        }
    }
}
