package org.progetti.accessdeskapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Esercizio di studio: test sul token JWT.
 *
 * CONTESTO (cosa fa il progetto, verificato su SecurityConfig e JwtService):
 *  - JwtEncoder: NimbusJwtEncoder con chiave HS256. Firma il token.
 *  - JwtDecoder: NimbusJwtDecoder con la stessa chiave, algoritmo HS256, nessun validatore
 *    personalizzato. Verifica firma e scadenza (con 60 secondi di tolleranza, il clock skew
 *    di default di Spring: un token scaduto da pochi secondi passa ancora).
 *  - JwtService.generateAccessToken NON va bene per il token scaduto: la scadenza e' fissa
 *    a now + 900 secondi. Per i casi di errore costruisci tu i claims.
 *
 * COME PARTIRE (copia l'impostazione da DemoDataSeederTests):
 *  - @SpringBootTest con le properties inline: security.jwt.secret, spring.datasource.url,
 *    spring.datasource.username, spring.datasource.password.
 *  - security.jwt.secret deve essere Base64 di almeno 32 byte, altrimenti SecurityConfig
 *    non crea la chiave. Il modo piu' semplice: usa lo stesso valore che trovi gia' in
 *    DemoDataSeederTests.
 *  - Usa un nome diverso per il database H2 (mem:...), cosi' non condividi lo stato con
 *    l'altro test.
 *
 * Se lo lanci: ./mvnw test -Dtest=JwtTokenTests
 */
// TODO: aggiungi @SpringBootTest(properties = { ... }) come in DemoDataSeederTests
@SpringBootTest(properties = {
        "security.jwt.secret=dGVzdC1vbmx5LXNlY3JldC1rZXktYXQtbGVhc3QtMzItYnl0ZXMtbG9uZw==",
        "spring.datasource.url=jdbc:h2:mem:jwt-token-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@ActiveProfiles("demo")
class JwtTokenTests {

    @Autowired JwtEncoder encoder;
    @Autowired JwtDecoder decoder;

    @Test
    void validTokenIsDecoded() {
        // 1. PREPARO: costruisci un JwtClaimsSet con subject, issuedAt = adesso e
        //    expiresAt = adesso + qualche minuto. Poi un JwsHeader con MacAlgorithm.HS256
        //    (guarda come lo fa JwtService).
        // 2. ESEGUO: encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue()
        //    ti da' la stringa del token. Poi decoder.decode(token).
        // 3. CONTROLLO: il subject del Jwt decodificato e' quello che hai messo?
        //    Con assertThat(...).isEqualTo(...).
        // TODO: scrivi il test

        var now = Instant.now();

        JwtClaimsSet jwtClaimsSet = JwtClaimsSet.builder()
                .subject("fabio")
                .issuedAt(now)
                .expiresAt(now.plus(Duration.of(1, ChronoUnit.MINUTES)))
                .build();
        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256)
                .build();
        JwtEncoderParameters jwtEncoderParameters = JwtEncoderParameters.from(jwsHeader ,jwtClaimsSet);
        var jwtI = encoder.encode(jwtEncoderParameters);
        var jwtO = decoder.decode(jwtI.getTokenValue());
        assertThat(jwtO.getSubject()).isEqualTo("fabio");
    }

    @Test
    void expiredTokenIsRejected() {
        // PREPARO: stessa cosa del test sopra, ma con le date nel passato.
        //  - expiresAt: almeno 1 ora fa (il decoder tollera 60 secondi, quindi "10 secondi fa"
        //    non basta).
        //  - issuedAt: DEVE essere prima di expiresAt, per esempio 2 ore fa. Se lasci issuedAt
        //    a "adesso" il token potrebbe non nascere nemmeno (da verificare lanciando il test).
        // ESEGUO e CONTROLLO insieme: la decodifica deve lanciare un'eccezione. Usa
        //    assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class)
        //    (servono gli import di AssertJ e di JwtException).
        // DOMANDA per te: se il test passa, come sei sicuro che sia fallito per la scadenza
        //    e non per un altro motivo? Pensa a cosa puoi aggiungere al controllo.
        // TODO: scrivi il test
    }

    @Test
    void tamperedTokenIsRejected() {
        // PREPARO: parti da un token valido (come nel primo test).
        // Un JWT e' fatto di tre parti separate da un punto: header.payload.firma.
        // Per "manometterlo" cambia qualcosa nella stringa (per esempio un carattere del
        // payload, o la firma). Pensa a quale modifica e' piu' significativa: se cambi il
        // payload ma non la firma, cosa dovrebbe succedere al controllo della firma?
        // ESEGUO e CONTROLLO: come nel test del token scaduto, la decodifica deve fallire.
        // TODO: scrivi il test
    }
}
