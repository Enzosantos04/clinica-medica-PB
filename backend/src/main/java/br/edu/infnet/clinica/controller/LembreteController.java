package br.edu.infnet.clinica.controller;

import br.edu.infnet.clinica.dto.Responses.LembreteResponse;
import br.edu.infnet.clinica.service.LembreteService;
import br.edu.infnet.clinica.service.UsuarioLogado;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/** UC04 */
@RestController
@RequestMapping("/api/lembretes")
public class LembreteController {

    private final LembreteService lembreteService;

    public LembreteController(LembreteService lembreteService) {
        this.lembreteService = lembreteService;
    }

    @GetMapping
    public List<LembreteResponse> meus(UsuarioLogado usuario) {
        return lembreteService.listarDoPaciente(usuario).stream().map(LembreteResponse::de).toList();
    }

    /** Dispara manualmente o envio (o mesmo processo roda automaticamente a cada minuto). */
    @PostMapping("/processar")
    public Map<String, Integer> processar() {
        return Map.of("enviados", lembreteService.enviarPendentes());
    }
}
