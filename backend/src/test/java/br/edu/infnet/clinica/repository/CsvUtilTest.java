package br.edu.infnet.clinica.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvUtilTest {

    @Test
    void gravaELeCamposComVirgulaAspasEQuebraDeLinha(@TempDir Path dir) {
        Path arquivo = dir.resolve("t.csv");
        List<String> linha = Arrays.asList("1", "a, b", "diz \"oi\"", "linha1\nlinha2", null);
        CsvUtil.gravar(arquivo, new String[]{"id", "x", "y", "z", "w"}, List.of(linha));
        List<List<String>> lidas = CsvUtil.ler(arquivo);
        assertEquals(1, lidas.size());
        assertEquals(List.of("1", "a, b", "diz \"oi\"", "linha1\nlinha2", ""), lidas.get(0));
    }
}
