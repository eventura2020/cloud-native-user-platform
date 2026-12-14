# Estratégia de Testes — Cloud Native User Platform

## 1. Objetivo

Este documento descreve a estratégia de testes automatizados do serviço `user-service`, desenvolvido com Spring Boot e Java 21.

Os testes verificam o comportamento dos componentes da aplicação, os fluxos de autenticação e autorização, as regras de gestão de administradores e a capacidade de inicialização do contexto Spring.

## 2. Organização dos testes

Os testes automatizados encontram-se em `user-service/src/test/java/com/eventura/userservice`.

| Classe | Tipo de verificação | Testes registados |
|---|---|---:|
| `AuthControllerIntegrationTest` | Integração e fluxos de autenticação/autorização | 8 |
| `AdminServiceTest` | Regras de negócio e gestão de funções administrativas | 8 |
| `UserServiceTest` | Comportamento do serviço de utilizadores | 1 |
| `UserServiceApplicationTests` | Inicialização do contexto Spring | 1 |
| **Total** | | **18** |

## 3. Testes de autenticação e autorização

A classe `AuthControllerIntegrationTest` contém oito cenários:

| Método de teste | Comportamento verificado |
|---|---|
| `shouldRegisterUserSuccessfully` | Registo de um utilizador com sucesso. |
| `shouldLoginAndReturnJwtToken` | Login e devolução de um token JWT. |
| `shouldRejectLoginWithIncorrectPassword` | Rejeição de credenciais com palavra-passe incorreta. |
| `shouldRejectAccessToUsersWithoutJwtToken` | Rejeição de acesso sem token JWT. |
| `shouldAccessUsersWithValidJwtToken` | Acesso com token JWT válido. |
| `shouldRejectAccessToUsersWithInvalidJwtToken` | Rejeição de token JWT inválido. |
| `shouldRejectAdminAccessForRegularUser` | Bloqueio de acesso administrativo a utilizador normal. |
| `shouldAllowAdminAccessForAdminUser` | Autorização de acesso administrativo para administrador. |

Estes cenários verificam os principais fluxos de segurança da API, incluindo autenticação baseada em JWT e autorização dependente da função do utilizador.

## 4. Testes das regras administrativas

A classe `AdminServiceTest` contém oito cenários:

| Método de teste | Regra verificada |
|---|---|
| `shouldNotDemoteLastAdministrator` | Impedir a despromoção do último administrador. |
| `shouldThrowUserNotFoundExceptionWhenUserDoesNotExist` | Tratar a tentativa de alteração de um utilizador inexistente. |
| `shouldPromoteUserToAdministrator` | Promover um utilizador para administrador. |
| `shouldPreventAdministratorFromDemotingThemselves` | Impedir que um administrador retire a própria função administrativa. |
| `shouldRejectInvalidRole` | Rejeitar funções não permitidas. |
| `shouldNotUpdateRoleWhenUserAlreadyHasRequestedRole` | Evitar atualização desnecessária quando a função já corresponde ao pedido. |
| `shouldThrowExceptionWhenRoleUpdateFails` | Tratar uma falha na atualização da função. |
| `shouldRejectUnauthenticatedUser` | Rejeitar operações administrativas sem autenticação. |

Estes testes protegem regras de negócio importantes para impedir a perda de privilégios administrativos e alterações não autorizadas.

## 5. Testes do serviço de utilizadores

A classe `UserServiceTest` contém o cenário `findByIdShouldReturnUserResponseDTO`.

O teste verifica a pesquisa de um utilizador pelo identificador e a devolução dos dados através de `UserResponseDTO`.

## 6. Teste de inicialização da aplicação

A classe `UserServiceApplicationTests` contém o método `contextLoads`.

Este teste verifica se o contexto da aplicação Spring consegue ser inicializado durante a execução da suite de testes.

## 7. Execução dos testes

A suite pode ser executada a partir do diretório `user-service` através do Maven:

```powershell
cd .\user-service
mvn test
```

O comando `mvn test` executa os testes configurados no projeto e permite identificar falhas e erros antes de avançar para o empacotamento da aplicação.

Para executar uma classe específica:

```powershell
mvn -Dtest=AuthControllerIntegrationTest test
mvn -Dtest=AdminServiceTest test
mvn -Dtest=UserServiceTest test
mvn -Dtest=UserServiceApplicationTests test
```

## 8. Relatórios Surefire

O Maven Surefire gera relatórios de execução em:

`user-service/target/surefire-reports/`

Os ficheiros `.txt` apresentam resumos legíveis, enquanto os ficheiros `TEST-*.xml` contêm resultados estruturados que podem ser consumidos por ferramentas de integração contínua.

Os relatórios permitem analisar:

- Número de testes executados.
- Número de falhas.
- Número de erros.
- Número de testes ignorados.
- Duração da execução.

## 9. Resultados registados

A inspeção dos relatórios Surefire existentes em 26 de novembro de 2026 confirmou os seguintes resultados:

| Classe | Executados | Falhas | Erros | Ignorados |
|---|---:|---:|---:|---:|
| `AuthControllerIntegrationTest` | 8 | 0 | 0 | 0 |
| `AdminServiceTest` | 8 | 0 | 0 | 0 |
| `UserServiceTest` | 1 | 0 | 0 | 0 |
| `UserServiceApplicationTests` | 1 | 0 | 0 | 0 |
| **Total** | **18** | **0** | **0** | **0** |

**Resultado registado: 18 testes executados, sem falhas, erros ou testes ignorados.**

Nota: estes números foram obtidos através dos relatórios Surefire já existentes no diretório `target`. A inspeção dos relatórios não representa uma nova execução dos testes.

## 10. Relação com CI/CD

A execução dos testes automatizados deve integrar o pipeline de CI/CD, antes da criação e publicação da imagem Docker.

Fluxo recomendado:

```text
Alteração do código
        |
        v
Compilação Maven
        |
        v
Execução dos testes
        |
        v
Análise dos resultados
        |
        v
Empacotamento da aplicação
        |
        v
Construção da imagem Docker
```

Se os testes falharem, o pipeline deve interromper a progressão para as etapas seguintes, evitando promover uma versão que não passou pelas verificações automatizadas.

## 11. Limitações e oportunidades de melhoria

Os 18 testes existentes verificam fluxos importantes, mas não representam, por si só, uma cobertura integral da aplicação.

Como evolução da estratégia, recomenda-se:

- Acrescentar testes unitários para mais métodos de `UserService`.
- Testar os cenários de validação dos DTOs e respostas HTTP de erro.
- Expandir os testes dos endpoints CRUD de utilizadores.
- Verificar a persistência e as migrações Flyway em cenários de integração dedicados.
- Introduzir testes de configuração e segurança dos endpoints Actuator.
- Avaliar a cobertura de código com uma ferramenta como JaCoCo.
- Integrar a publicação dos relatórios no pipeline CI/CD.

Estas são recomendações de evolução e não funcionalidades de teste que se afirmam já implementadas.

## 12. Conclusão

A estratégia atual estabelece uma base de testes automatizados para os fluxos essenciais de autenticação, autorização, gestão administrativa, serviço de utilizadores e inicialização da aplicação.

Os relatórios Surefire inspecionados registam 18 testes aprovados, sem falhas ou erros. A integração destes testes no pipeline CI/CD permite estabelecer uma verificação automática da qualidade antes da construção e distribuição dos artefactos.
