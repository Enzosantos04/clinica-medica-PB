package br.edu.infnet.clinica.exception;

public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String recurso, Integer id) {
        super(recurso + " " + id + " nao encontrado(a).");
    }
}
