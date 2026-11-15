package br.edu.infnet.clinica.cli;

/** Lancada quando o usuario digita 0 num campo: abandona a operacao e volta ao menu atual. */
public class OperacaoCanceladaException extends RuntimeException {
    public OperacaoCanceladaException() {
        super("Operacao cancelada. Voltando ao menu.");
    }
}
