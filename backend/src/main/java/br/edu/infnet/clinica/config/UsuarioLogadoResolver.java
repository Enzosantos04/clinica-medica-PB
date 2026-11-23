package br.edu.infnet.clinica.config;

import br.edu.infnet.clinica.exception.NaoAutenticadoException;
import br.edu.infnet.clinica.service.TokenService;
import br.edu.infnet.clinica.service.UsuarioLogado;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Le o cabecalho "Authorization: Bearer <token>" (token devolvido pelo login), confere a assinatura
 * e injeta o UsuarioLogado nos controllers. O id e o perfil vem do token assinado, nunca de
 * cabecalhos livres, entao o cliente nao consegue se passar por outro usuario ou perfil.
 */
@Component
public class UsuarioLogadoResolver implements HandlerMethodArgumentResolver {

    private static final String PREFIXO = "Bearer ";

    private final TokenService tokenService;

    public UsuarioLogadoResolver(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(UsuarioLogado.class);
    }

    @Override
    public UsuarioLogado resolveArgument(MethodParameter parameter, ModelAndViewContainer mav,
                                         NativeWebRequest request, WebDataBinderFactory binderFactory) {
        String autorizacao = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (autorizacao == null || !autorizacao.startsWith(PREFIXO)) {
            throw new NaoAutenticadoException();
        }
        return tokenService.validar(autorizacao.substring(PREFIXO.length()).trim());
    }
}
