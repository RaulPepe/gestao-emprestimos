# Sistema de Gestão de Empréstimos de Equipamentos

Trabalho final de Programação Web 2 - IFTM Campus Avançado Uberaba Parque Tecnológico.

Controle de retirada e devolução de equipamentos do laboratório. O aluno não tem login:
é identificado pelo nome e pela matrícula no momento do empréstimo. Apenas a equipe
(administradores e funcionários) acessa o sistema.

## Tecnologias

Java 17, Spring Boot 3.2 (MVC, Data JPA, Security, Validation), PostgreSQL + Flyway,
Thymeleaf + Layout Dialect, htmx 1.9, Tailwind CSS, SweetAlert2, Flatpickr e JasperReports 7.

## Como executar

1. Crie o banco `gestaoemprestimos` no PostgreSQL (usuário `appspring`, senha `12345`).
   O Flyway cria as tabelas e os dados de exemplo (migrations `V01` a `V07`).
2. Compile os relatórios: rode a classe `src/test/java/.../core/report/CompiladorRelatorios.java`
   (gera `emprestimos.jasper` e `itens_emprestimo.jasper` em `src/main/resources/relatorios`).
3. Rode `GestaoEmprestimosApplication` e acesse **https://localhost:8443**
   (http://localhost:8080 redireciona para o HTTPS).

| Usuário                 | Senha    | Perfil        | Acesso                                          |
|-------------------------|----------|---------------|-------------------------------------------------|
| `admin@email.com`       | `123456` | Administrador | Tudo, inclusive categorias, equipamentos e usuários |
| `funcionario@email.com` | `123456` | Funcionário   | Empréstimos e relatório PDF                     |

## Funcionalidades x requisitos

| Requisito | Onde |
|---|---|
| 1. Relacionamentos 1:N | `Categoria` → `Equipamento`; `Emprestimo` → `ItemEmprestimo` |
| 2. JPA/Flyway/Spring Data | `db/migration`, repositórios e `*Specs` (filtros dinâmicos) |
| 3. Thymeleaf + htmx, Tailwind, componentes JS | `templates/`, `static/js/app.js` (SweetAlert2, Flatpickr) |
| 4. Validação no backend | DTOs com Bean Validation, `@ValorUnico`, `@CamposIguais` e `EmprestimoService.validarRegras` |
| 5. Paginação | `PageWrapper` + `components/paginacao.html` (com ordenação por coluna) |
| 6. Páginas de erro | `templates/error/403.html`, `404.html`, `500.html` e `error.html` |
| 7. Senha, papéis e HTTPS | `SecurityConfig` (Argon2), `HttpsRedirectConfig`, `keystore.p12` |
| 8. Cadastro de usuários pelo admin | `/usuarios` e `/usuarios/novo` |
| 9. CRUD completo | Categorias e Equipamentos |
| 10. Relatório PDF com sub-relatório | `/relatorios/emprestimos` (`emprestimos.jrxml` + `itens_emprestimo.jrxml`) |

## Regras de negócio dos empréstimos

- De 1 a 5 equipamentos por empréstimo, todos **Disponíveis** no momento do registro.
- Devolução prevista entre a data do empréstimo e no máximo 30 dias depois.
- Aluno com empréstimo **atrasado** não pode retirar novos equipamentos.
- Ao registrar, os equipamentos ficam **Emprestados** e o usuário logado é gravado como responsável.
- Ao devolver, o empréstimo fica **Devolvido** e os equipamentos voltam a **Disponível**.
- Equipamento emprestado não muda de situação manualmente nem pode ser excluído; equipamento
  com histórico de empréstimos não é excluído (deve ser marcado como **Inativo**).
- Categoria com equipamentos vinculados não pode ser excluída.
