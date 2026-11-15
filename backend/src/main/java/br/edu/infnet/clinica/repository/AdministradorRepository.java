package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.Administrador;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static br.edu.infnet.clinica.repository.CsvUtil.*;

@Repository
public class AdministradorRepository extends CsvRepository<Administrador> {

    public AdministradorRepository(@Value("${clinica.csv.diretorio}") String diretorio) {
        super(diretorio, "administradores.csv");
    }

    public Optional<Administrador> findByEmail(String email) {
        return filtrar(a -> a.getEmail().equalsIgnoreCase(email), null).stream().findFirst();
    }

    @Override protected String[] cabecalho() { return new String[]{"id", "nome", "email", "senhaHash"}; }

    @Override protected List<String> paraLinha(Administrador a) {
        return Arrays.asList(txt(a.getId()), a.getNome(), a.getEmail(), a.getSenhaHash());
    }

    @Override protected Administrador deLinha(List<String> c) {
        return new Administrador(inteiro(c.get(0)), c.get(1), c.get(2), c.get(3));
    }

    @Override protected Integer idDe(Administrador a) { return a.getId(); }
    @Override protected void atribuirId(Administrador a, Integer id) { a.setId(id); }
}
