package br.edu.infnet.clinica.config;

import br.edu.infnet.clinica.entity.Perfil;
import br.edu.infnet.clinica.exception.NaoAutenticadoException;
import br.edu.infnet.clinica.service.UsuarioLogado;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Converte os cabecalhos X-Usuario-Id e X-Perfil (devolvidos pelo login e enviados pelo CLI)
 * em um UsuarioLogado injetado nos controllers.
 */
@Component
public class UsuarioLogadoResolver implements HandlerMethodArgumentResolver {

    public static final String HEADER_ID = "X-Usuario-Id";
    public static final String HEADER_PERFIL = "X-Perfil";

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(UsuarioLogado.class);
    }

    @Override
    public UsuarioLogado resolveArgument(MethodParameter parameter, ModelAndViewContainer mav,
                                         NativeWebRequest request, WebDataBinderFactory binderFactory) {
        String id = request.getHeader(HEADER_ID);
        String perfil = request.getHeader(HEADER_PERFIL);
        if (id == null || perfil == null) {
            throw new NaoAutenticadoException();
        }
        try {
            return new UsuarioLogado(Integer.valueOf(id), Perfil.valueOf(perfil));
        } catch (IllegalArgumentException e) {
            throw new NaoAutenticadoException();
        }
    }
}
