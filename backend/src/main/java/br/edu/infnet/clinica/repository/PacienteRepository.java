package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.Paciente;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static br.edu.infnet.clinica.repository.CsvUtil.*;

@Repository
public class PacienteRepository extends CsvRepository<Paciente> {

    public PacienteRepository(@Value("${clinica.csv.diretorio}") String diretorio) {
        super(diretorio, "pacientes.csv");
    }

    public Optional<Paciente> findByEmail(String email) {
        return filtrar(p -> p.getEmail().equalsIgnoreCase(email), null).stream().findFirst();
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    @Override protected String[] cabecalho() {
        return new String[]{"id", "nome", "email", "senhaHash", "telefone", "dataNascimento"};
    }

    @Override protected List<String> paraLinha(Paciente p) {
        return Arrays.asList(txt(p.getId()), p.getNome(), p.getEmail(), p.getSenhaHash(), p.getTelefone(),
                txt(p.getDataNascimento()));
    }

    @Override protected Paciente deLinha(List<String> c) {
        return new Paciente(inteiro(c.get(0)), c.get(1), c.get(2), c.get(3), str(c.get(4)), data(c.get(5)));
    }

    @Override protected Integer idDe(Paciente p) { return p.getId(); }
    @Override protected void atribuirId(Paciente p, Integer id) { p.setId(id); }
}
