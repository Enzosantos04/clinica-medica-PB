package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.entity.Perfil;
import br.edu.infnet.clinica.exception.AcessoNegadoException;

/** Identidade de quem faz a requisicao (obtida no login e enviada pelo CLI). */
public record UsuarioLogado(Integer id, Perfil perfil) {

    public void exigirPaciente() {
        if (perfil != Perfil.PACIENTE) {
            throw new AcessoNegadoException("Operacao permitida apenas para pacientes.");
        }
    }

    public void exigirAdmin() {
        if (perfil != Perfil.ADMIN) {
            throw new AcessoNegadoException("Operacao permitida apenas para administradores.");
        }
    }

    public void exigirMedico() {
        if (perfil != Perfil.MEDICO) {
            throw new AcessoNegadoException("Operacao permitida apenas para medicos.");
        }
    }
}
