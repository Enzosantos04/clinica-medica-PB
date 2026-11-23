# Sistema de Gestão de Consultas Médicas — TP4

Back-end **Spring Boot** com API REST e **persistência em arquivos CSV**. O cliente é uma **interface de linha de comando (CLI)** em Java que usa essa API.

```
clinica-medica/
├── backend/                       API REST (Spring Boot 3, Java 17+)
│   └── src/main/java/br/edu/infnet/clinica/
│       ├── entity/        entidades do domínio (Paciente, Medico, Consulta, Receita...)
│       ├── repository/    persistência CSV (CsvRepository genérico + 1 repositório por entidade)
│       ├── service/       REGRAS DE NEGÓCIO (ConsultaService, AgendaService, ProntuarioService...)
│       ├── controller/    endpoints REST (só traduzem HTTP <-> service)
│       ├── dto/           corpos de requisição/resposta
│       ├── exception/     exceções de negócio + tratamento global (HTTP 400/401/403/404/422)
│       └── config/        BCrypt, usuário logado, dados iniciais
├── cli/                           cliente de terminal (HttpClient + Jackson)
├── docs/TP4-projeto.md            cabeçalhos de métodos + diagramas de sequência
└── dados/                         arquivos CSV (criados na 1ª execução)
```

## Como executar

Requisitos: JDK 17 ou superior e Maven.

```bash
mvn package                                   # compila e roda os testes
java -jar backend/target/backend-1.0.0.jar    # terminal 1: API em http://localhost:8080
java -jar cli/target/cli-1.0.0.jar            # terminal 2: CLI
```

Usuários de teste:

| Perfil   | E-mail               | Senha    | Observação                         |
|----------|----------------------|----------|------------------------------------|
| **Admin**| **admin@clinica.com**| **123456** | único que cadastra médicos e especialidades |
| Médico   | ana@clinica.com      | 123456   | Clínica Geral, Cardiologia         |
| Médico   | carlos@clinica.com   | 123456   | Dermatologia                       |
| Paciente | maria@email.com      | 123456   | —                                  |
| Paciente | joao@email.com       | 123456   | —                                  |

Médicos não se cadastram sozinhos: só o administrador cadastra médicos, pelo menu "Cadastrar médico". Pacientes podem se cadastrar pela tela inicial.
Para recomeçar do zero, apague a pasta `dados/`. Se a porta 8080 estiver ocupada, use `--server.port=8081` no back-end e passe a URL ao CLI: `java -jar cli/target/cli-1.0.0.jar http://localhost:8081`.

## Persistência CSV

| Arquivo              | Colunas |
|----------------------|---------|
| administradores.csv  | id, nome, email, senhaHash |
| especialidades.csv   | id, nome |
| medicos.csv          | id, nome, email, senhaHash, crm, ufCrm, especialidadeIds (`1;2`) |
| pacientes.csv        | id, nome, email, senhaHash, telefone, dataNascimento |
| horarios.csv         | id, medicoId, inicio, fim, bloqueado |
| consultas.csv        | id, criadaEm, status, motivoCancelamento, pacienteId, horarioId, especialidadeId, consultaOrigemId |
| anotacoes.csv        | id, consultaId, registradaEm, conteudo |
| exames.csv           | id, consultaId, solicitadaEm, nomeExame, orientacoes |
| receitas.csv         | id, consultaId, emitidaEm, observacoes |
| itens_receita.csv    | id, receitaId, medicamento, dose, viaAdministracao, frequencia, duracao, orientacoes |
| lembretes.csv        | id, consultaId, envioPrevisto, enviadoEm, canal, status |

As associações são gravadas como ids e resolvidas na carga. O formato segue a RFC 4180: campos com vírgula, aspas ou quebra de linha ficam entre aspas. Cada gravação passa por um arquivo `.tmp`, que depois substitui o original; assim, uma falha no meio da escrita não corrompe o CSV.

## Endpoints

| Método | Rota | UC | Perfil |
|---|---|---|---|
| POST | /api/auth/login | — | público |
| POST | /api/pacientes | — | público |
| POST | /api/admin/medicos · /api/admin/especialidades | cadastro | **somente admin** |
| GET | /api/especialidades · /api/medicos?especialidadeId= · /api/medicos/{id}/horarios-disponiveis | UC01 | público |
| POST | /api/consultas | UC01 | paciente |
| PATCH | /api/consultas/{id}/reagendar | UC02 | paciente |
| PATCH | /api/consultas/{id}/cancelar | UC03 / UC11 | paciente / médico (motivo obrigatório) |
| GET | /api/lembretes · POST /api/lembretes/processar | UC04 | paciente |
| GET | /api/consultas/minhas | UC05 | paciente |
| GET | /api/prontuario | UC06 | paciente |
| POST | /api/consultas/{id}/anotacoes | UC07 | médico |
| POST | /api/consultas/{id}/exames | UC08 | médico |
| POST | /api/consultas/{id}/receitas | UC09 | médico |
| POST | /api/consultas/{id}/retorno | UC10 | médico ou paciente |
| GET | /api/pacientes/meus · /api/pacientes/{id}/historico · /api/pacientes/{id}/prontuario | UC12 | médico |
| GET/POST/PATCH | /api/horarios, /api/horarios/meus, /api/horarios/{id}/bloquear\|desbloquear | agenda | médico |
| PATCH | /api/consultas/{id}/concluir · GET /api/consultas/agenda | atendimento | médico |

Autenticação: o login confere a senha com o `senhaHash` (BCrypt) e devolve `usuarioId`, `perfil`, `nome` e um **token assinado** (formato JWT, HMAC-SHA256, implementado em `TokenService` sem dependências extras). O token guarda o id, o perfil e a validade (8 h por padrão). O CLI envia esse token em `Authorization: Bearer <token>`. A API tira o id e o perfil do token, depois de conferir a assinatura e a validade, e não de cabeçalhos livres. Assim, um cliente não consegue se passar por outro usuário nem trocar de perfil: token ausente, adulterado ou expirado recebe **401**, e perfil sem permissão recebe **403**.

Configuração (`application.properties`):

| Propriedade | Padrão | Descrição |
|---|---|---|
| `clinica.auth.segredo` | variável `CLINICA_AUTH_SEGREDO`; se vazia, um segredo aleatório gerado a cada inicialização | chave HMAC, com no mínimo 32 caracteres. Com o segredo aleatório, os tokens deixam de valer quando a API reinicia (é só fazer login de novo). |
| `clinica.auth.validade-horas` | `8` | validade do token |
