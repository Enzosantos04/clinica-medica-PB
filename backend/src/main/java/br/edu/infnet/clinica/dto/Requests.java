package br.edu.infnet.clinica.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Corpos de requisicao recebidos pela API REST. */
public final class Requests {

    private Requests() {
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String senha) {
    }

    public record CadastroPacienteRequest(@NotBlank String nome, @NotBlank @Email String email,
                                          @NotBlank @Size(min = 6) String senha, String telefone,
                                          @Past LocalDate dataNascimento) {
    }

    public record CadastroMedicoRequest(@NotBlank String nome, @NotBlank @Email String email,
                                        @NotBlank @Size(min = 6) String senha,
                                        @NotBlank @Pattern(regexp = "\\d{4,7}", message = "deve ter de 4 a 7 digitos") String crm,
                                        @NotBlank @Pattern(regexp = "[A-Za-z]{2}", message = "deve ser a sigla da UF") String ufCrm,
                                        @NotEmpty List<Integer> especialidadeIds) {
    }

    public record EspecialidadeRequest(@NotBlank String nome) {
    }

    public record HorarioRequest(@NotNull LocalDateTime inicio, @NotNull LocalDateTime fim) {
    }

    public record AgendarConsultaRequest(@NotNull Integer horarioId, @NotNull Integer especialidadeId) {
    }

    public record ReagendarRequest(@NotNull Integer novoHorarioId) {
    }

    public record CancelarRequest(String motivo) {
    }

    public record RetornoRequest(@NotNull Integer horarioId) {
    }

    public record AnotacaoRequest(@NotBlank String conteudo) {
    }

    public record ExameRequest(@NotBlank String nomeExame, String orientacoes) {
    }

    public record ItemReceitaRequest(@NotBlank String medicamento, @NotBlank String dose,
                                     @NotBlank String viaAdministracao, @NotBlank String frequencia,
                                     @NotBlank String duracao, String orientacoes) {
    }

    public record ReceitaRequest(String observacoes, @NotEmpty List<@Valid ItemReceitaRequest> itens) {
    }
}
