package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.entity.Perfil;
import br.edu.infnet.clinica.exception.NaoAutenticadoException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Emite e valida tokens de sessao assinados (formato JWT, algoritmo HS256).
 * O token carrega o id do usuario, o perfil e a validade. A assinatura HMAC-SHA256 impede que o
 * cliente altere esses dados: qualquer mudanca invalida o token, e a API responde 401.
 */
@Service
public class TokenService {

    private static final String ALGORITMO = "HmacSHA256";
    private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64D = Base64.getUrlDecoder();
    private static final String CABECALHO = B64.encodeToString(
            "{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

    private final ObjectMapper json = new ObjectMapper();
    private final byte[] segredo;
    private final Duration validade;
    private final Clock relogio;

    @Autowired
    public TokenService(@Value("${clinica.auth.segredo:}") String segredo,
                        @Value("${clinica.auth.validade-horas:8}") long validadeHoras) {
        this(segredo, Duration.ofHours(validadeHoras), Clock.systemUTC());
    }

    /**
     * Sem segredo configurado, gera um aleatorio a cada inicializacao (os tokens deixam de valer
     * quando a API reinicia). Em producao, defina clinica.auth.segredo com pelo menos 32 caracteres.
     */
    public TokenService(String segredo, Duration validade, Clock relogio) {
        if (segredo == null || segredo.isBlank()) {
            this.segredo = new byte[32];
            new SecureRandom().nextBytes(this.segredo);
        } else if (segredo.length() < 32) {
            throw new IllegalStateException("clinica.auth.segredo deve ter pelo menos 32 caracteres.");
        } else {
            this.segredo = segredo.getBytes(StandardCharsets.UTF_8);
        }
        this.validade = validade;
        this.relogio = relogio;
    }

    public String emitir(Integer usuarioId, Perfil perfil) {
        long agora = relogio.instant().getEpochSecond();
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("sub", usuarioId);
        dados.put("perfil", perfil.name());
        dados.put("iat", agora);
        dados.put("exp", agora + validade.toSeconds());
        try {
            String corpo = B64.encodeToString(json.writeValueAsBytes(dados));
            String conteudo = CABECALHO + "." + corpo;
            return conteudo + "." + B64.encodeToString(assinar(conteudo));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao gerar o token.", e);
        }
    }

    /** Confere assinatura e validade; qualquer problema vira NaoAutenticadoException (401). */
    public UsuarioLogado validar(String token) {
        if (token == null) {
            throw new NaoAutenticadoException();
        }
        String[] partes = token.split("\\.", -1);
        if (partes.length != 3 || !CABECALHO.equals(partes[0])) {
            throw new NaoAutenticadoException();
        }
        try {
            byte[] esperada = assinar(partes[0] + "." + partes[1]);
            if (!MessageDigest.isEqual(esperada, B64D.decode(partes[2]))) {
                throw new NaoAutenticadoException();
            }
            JsonNode dados = json.readTree(B64D.decode(partes[1]));
            if (relogio.instant().getEpochSecond() >= dados.path("exp").asLong(0)) {
                throw new NaoAutenticadoException();
            }
            return new UsuarioLogado(dados.get("sub").asInt(), Perfil.valueOf(dados.get("perfil").asText()));
        } catch (NaoAutenticadoException e) {
            throw e;
        } catch (Exception e) {
            throw new NaoAutenticadoException();
        }
    }

    private byte[] assinar(String conteudo) throws GeneralSecurityException {
        Mac mac = Mac.getInstance(ALGORITMO);
        mac.init(new SecretKeySpec(segredo, ALGORITMO));
        return mac.doFinal(conteudo.getBytes(StandardCharsets.UTF_8));
    }
}
