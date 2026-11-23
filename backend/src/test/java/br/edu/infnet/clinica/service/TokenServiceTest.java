package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.entity.Perfil;
import br.edu.infnet.clinica.exception.NaoAutenticadoException;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private static final String SEGREDO = "segredo-de-teste-com-mais-de-32-caracteres";
    private static final Instant AGORA = Instant.parse("2026-01-01T12:00:00Z");

    private TokenService servico(String segredo, Instant agora) {
        return new TokenService(segredo, Duration.ofHours(8), Clock.fixed(agora, ZoneOffset.UTC));
    }

    @Test
    void tokenValidoDevolveIdEPerfil() {
        TokenService s = servico(SEGREDO, AGORA);
        UsuarioLogado u = s.validar(s.emitir(7, Perfil.MEDICO));
        assertEquals(7, u.id());
        assertEquals(Perfil.MEDICO, u.perfil());
    }

    @Test
    void trocarPerfilNoTokenInvalidaAssinatura() {
        TokenService s = servico(SEGREDO, AGORA);
        String[] partes = s.emitir(1, Perfil.PACIENTE).split("\\.");
        String corpo = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8)
                .replace("PACIENTE", "ADMIN");
        String adulterado = partes[0] + "."
                + Base64.getUrlEncoder().withoutPadding().encodeToString(corpo.getBytes(StandardCharsets.UTF_8))
                + "." + partes[2];
        assertThrows(NaoAutenticadoException.class, () -> s.validar(adulterado));
    }

    @Test
    void tokenAssinadoComOutroSegredoERecusado() {
        String token = servico("outro-segredo-qualquer-com-mais-de-32-chars", AGORA).emitir(1, Perfil.ADMIN);
        assertThrows(NaoAutenticadoException.class, () -> servico(SEGREDO, AGORA).validar(token));
    }

    @Test
    void tokenExpiradoERecusado() {
        String token = servico(SEGREDO, AGORA).emitir(1, Perfil.PACIENTE);
        TokenService depois = servico(SEGREDO, AGORA.plus(Duration.ofHours(8)));
        assertThrows(NaoAutenticadoException.class, () -> depois.validar(token));
    }

    @Test
    void tokenMalformadoERecusado() {
        TokenService s = servico(SEGREDO, AGORA);
        assertThrows(NaoAutenticadoException.class, () -> s.validar("abc"));
        assertThrows(NaoAutenticadoException.class, () -> s.validar("a.b.c"));
        assertThrows(NaoAutenticadoException.class, () -> s.validar(null));
    }

    @Test
    void segredoCurtoNaoEAceito() {
        assertThrows(IllegalStateException.class, () -> servico("curto", AGORA));
    }
}
