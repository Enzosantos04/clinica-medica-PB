package br.edu.infnet.clinica.exception;

public class NaoAutenticadoException extends RuntimeException {
    public NaoAutenticadoException() {
        super("Usuario nao autenticado. Faca login.");
    }
}
