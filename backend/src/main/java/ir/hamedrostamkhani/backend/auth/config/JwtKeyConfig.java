package ir.hamedrostamkhani.backend.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;


@Configuration
public class JwtKeyConfig {

    @Bean
    public KeyPair jwtKeyPair(
            @Value("${app.security.jwt.private-key}")
            Resource privateKeyResource,

            @Value("${app.security.jwt.public-key}")
            Resource publicKeyResource
    ) {
        try {
            PrivateKey privateKey =
                    readPrivateKey(privateKeyResource);

            PublicKey publicKey =
                    readPublicKey(publicKeyResource);

            return new KeyPair(publicKey, privateKey);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not load JWT RSA key pair",
                    e
            );
        }
    }

    @Bean
    public JwtEncoder jwtEncoder(KeyPair jwtKeyPair) {
        return NimbusJwtEncoder.withKeyPair(
                (RSAPublicKey) jwtKeyPair.getPublic(),
                (RSAPrivateKey) jwtKeyPair.getPrivate()
        ).build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            KeyPair jwtKeyPair,
            @Value("${app.security.jwt.issuer}")
            String issuer
    ) {
        NimbusJwtDecoder decoder =
                NimbusJwtDecoder.withPublicKey(
                        (RSAPublicKey) jwtKeyPair.getPublic()
                ).build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(issuer)
        );

        return decoder;
    }

    private PrivateKey readPrivateKey(
            Resource resource
    ) throws Exception {

        String key = readKey(resource)
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded =
                Base64.getDecoder().decode(key);

        return KeyFactory
                .getInstance("RSA")
                .generatePrivate(
                        new PKCS8EncodedKeySpec(decoded)
                );
    }

    private PublicKey readPublicKey(
            Resource resource
    ) throws Exception {

        String key = readKey(resource)
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded =
                Base64.getDecoder().decode(key);

        return KeyFactory
                .getInstance("RSA")
                .generatePublic(
                        new X509EncodedKeySpec(decoded)
                );
    }

    private String readKey(
            Resource resource
    ) throws IOException {

        return new String(
                resource.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8
        );
    }
}