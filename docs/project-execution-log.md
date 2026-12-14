# Diário de Execução do Projeto
## Cloud Native User Platform

Este documento regista cronologicamente as operações realizadas durante
o desenvolvimento, configuração, validação e troubleshooting do projeto.

O objetivo é preservar o conhecimento técnico adquirido e permitir
a reprodução dos procedimentos.

---

# 1. Regras de documentação

Cada operação deve incluir:

- Data e hora.
- Objetivo.
- Comando completo.
- Resultado do terminal.
- Erros encontrados.
- Diagnóstico técnico.
- Correção aplicada.
- Verificação posterior.
- Decisão técnica.

Nunca incluir passwords, tokens, chaves privadas ou outros secrets.

É obrigatório distinguir factos confirmados de hipóteses.

---

# 2. Inventário da aplicação

## 2.1. Inventário dos ficheiros Java

**Data:** 21 de novembro de 2026.

**Objetivo:** Identificar as classes Java da aplicação.

**Comando executado:**

```powershell
Get-ChildItem .\user-service\src\main\java -File -Recurse |
    ForEach-Object { $_.FullName.Replace((Get-Location).Path + "\", "") }
```

Resultado: Foram identificados os packages:
- config
- controller
- dto
- exception
- model
- repository
- service
Foram encontrados ficheiros de backup, que foram preservados.
2.2. Inventário dos recursos
Objetivo: Identificar configurações Spring Boot e migrações Flyway.

Comando executado:
Get-ChildItem .\user-service\src\main\resources -File -Recurse |
    ForEach-Object { $_.FullName.Replace((Get-Location).Path + "\", "") }

Resultado confirmado:
- application.properties
- application-docker.properties
- application-docker.properties.backup
- application-docker.properties.bak
- V1__create_users_table.sql
- V2__add_password_to_users.sql
- V3__add_role_to_users.sql
2.3. Inventário dos testes
Objetivo: Identificar os testes automatizados.

Comando executado:
Get-ChildItem .\user-service\src\test -File -Recurse |
    ForEach-Object { $_.FullName.Replace((Get-Location).Path + "\", "") }

Resultado confirmado:
- AuthControllerIntegrationTest.java
- UserServiceApplicationTests.java
- AdminServiceTest.java
- UserServiceTest.java
3. Documentação da arquitetura
3.1. Verificação inicial
Objetivo: Confirmar que o documento estava vazio.

Comando:
(Get-Item .\docs\architecture\architecture-overview.md).Length

Resultado: 0 bytes.
3.2. Criação do documento
Foi utilizado PowerShell Set-Content com uma here-string
e codificação UTF-8.

Verificação posterior:
Get-Item .\docs\architecture\architecture-overview.md |
    Select-Object Name, Length

Resultado confirmado:
Name                     Length
----                     ------
architecture-overview.md 16954

Verificação do conteúdo:
Get-Content .\docs\architecture\architecture-overview.md -TotalCount 20

Resultado: Título, tecnologias, data e introdução apresentados
corretamente.

Conclusão: Documento gravado com sucesso.
4. Índice da documentação
4.1. Verificação inicial
Comando:
(Get-Item .\docs\README.md).Length

Resultado: 0 bytes.
4.2. Criação do índice
Foi utilizado Set-Content com uma here-string e codificação UTF-8.

Verificação posterior:
Get-Item .\docs\README.md |
    Select-Object Name, Length

Resultado confirmado:
Name      Length
----      ------
README.md 3334

5. Troubleshooting da validação Markdown
5.1. Primeira tentativa
Objetivo: Extrair as referências Markdown do índice.

Comando executado:
$links = Select-String -Path .\docs\README.md -Pattern '\]\(([^)]+\.md)\)' -AllMatches

foreach ($link in $links) {
    foreach ($match in $link.Matches) {
        $path = Join-Path .\docs $match.Groups[1].Value
        [PSCustomObject]@{
            Document = $match.Groups[1].Value
            Exists   = Test-Path $path
        }
    }
} | Format-Table -AutoSize

Erro:
An empty pipe element is not allowed.
FullyQualifiedErrorId: EmptyPipeElement

Diagnóstico: Erro de sintaxe na utilização do bloco foreach
diretamente na pipeline do PowerShell 5.1.
5.2. Segunda tentativa
Objetivo: Corrigir a sintaxe e guardar os resultados numa variável.

Comando executado:
$results = foreach ($link in $links) {
    foreach ($match in $link.Matches) {
        $relativePath = $match.Groups[1].Value
        $path = Join-Path .\docs $relativePath

        [PSCustomObject]@{
            Document = $relativePath
            Exists   = Test-Path $path
        }
    }
}

$results | Format-Table -AutoSize

Resultado: Nenhuma tabela foi apresentada.
5.3. Investigação adicional
Comando:
$links.Count

Resultado:
0

Interpretação: Nenhuma referência foi encontrada pela expressão
de pesquisa utilizada.

Inspeção adicional:
Get-Content .\docs\README.md | Select-String '\]\('

Foram apresentadas referências com caracteres de escape na representação
do resultado.

Comando adicional:
(Get-Content .\docs\README.md)[14]

Resultado: Linha vazia.

Estado: A causa da discrepância ainda não foi confirmada.
Não foi aplicada nenhuma correção ao README.
6. Criação do diário
6.1. Verificação inicial
Comando:
Test-Path .\docs\project-execution-log.md

Resultado:
False

O ficheiro ainda não existia.
6.2. Primeira tentativa de criação
Foi tentada a gravação do diário utilizando uma here-string
que continha exemplos de outras here-strings.

Erro encontrado:
Missing expression after unary operator '--'.
Unexpected token.
An empty pipe element is not allowed.

Diagnóstico: Um delimitador interno encerrou prematuramente
a here-string principal.

Correção: Remover delimitadores internos conflitantes.
7. Histórico de infraestrutura anterior
O projeto também possui histórico de operações e troubleshooting
relacionados com:
- WSL e Docker Desktop.
- PostgreSQL e conectividade JDBC.
- Docker Compose e hardening.
- Recuperação do kubeconfig Kubernetes.
- Criação do namespace user-platform.
- Deployment e Service.
- Secrets Kubernetes.
- Metrics Server.
- Health checks e probes.
- Horizontal Pod Autoscaler.
- Testes de carga.
- Scale-up e scale-down.
Estes procedimentos serão documentados em secções cronológicas
adicionais, utilizando as evidências das sessões anteriores.
8. Regras para as próximas sessões
1. Registar todos os comandos relevantes.
2. Preservar outputs e erros.
3. Documentar as correções.
4. Registar as verificações posteriores.
5. Não declarar sucesso sem evidência.
6. Não apagar registos anteriores.
7. Atualizar o diário durante a execução do projeto.
Projeto: Cloud Native User Platform
Idioma: Português
Documento: Diário cronológico de execução
## 2026-11-21 — Verificação da criação do diário

### 1. Verificação do tamanho do ficheiro

Comando executado:

```powershell
(Get-Item .\docs\project-execution-log.md).Length
```

Resultado:

```text
6521
```

Conclusão: o ficheiro foi criado e contém 6521 bytes.

### 2. Verificação do conteúdo inicial

Comando executado:

```powershell
Get-Content .\docs\project-execution-log.md -TotalCount 25
```

Resultado: foram apresentadas corretamente as primeiras 25 linhas, incluindo o título, a introdução e as regras de documentação.

Conclusão: a estrutura inicial e a formatação Markdown foram preservadas.
## 2026-11-21 — Análise da classe principal Spring Boot

### Objetivo
Identificar o ponto de entrada e as configurações principais da aplicação.

### Ficheiro analisado
user-service/src/main/java/com/eventura/userservice/UserServiceApplication.java

### Comando executado

```powershell
Get-Content .\user-service\src\main\java\com\eventura\userservice\UserServiceApplication.java -Encoding UTF8
```

### Resultado
- Package: com.eventura.userservice
- Classe principal: UserServiceApplication
- Anotação: @SpringBootApplication
- Exclusão: UserDetailsServiceAutoConfiguration.class
- Método de arranque: SpringApplication.run()

### Análise técnica
A aplicação utiliza a configuração automática do Spring Boot.

A exclusão de UserDetailsServiceAutoConfiguration impede a criação automática do utilizador de segurança predefinido e da respetiva palavra-passe temporária.

Esta exclusão não desativa o Spring Security. A configuração de segurança personalizada continua responsável pela autenticação e autorização.

### Conclusão
A classe UserServiceApplication constitui o ponto de entrada da aplicação e delega a inicialização ao SpringApplication.
## 2026-11-21 — Análise da configuração Spring Security

### Objetivo
Analisar a configuração de autenticação, autorização e proteção dos endpoints HTTP.

### Ficheiro analisado
user-service/src/main/java/com/eventura/userservice/config/SecurityConfig.java

### Comando executado

```powershell
Get-Content .\user-service\src\main\java\com\eventura\userservice\config\SecurityConfig.java -Encoding UTF8
```

### Componentes identificados
- @Configuration: identifica a classe de configuração Spring.
- @Bean: regista componentes no contexto Spring.
- SecurityFilterChain: define a cadeia de segurança HTTP.
- JwtAuthenticationFilter: processa a autenticação JWT.
- JwtService: fornece operações relacionadas com tokens.
- UserRepository: permite consultar utilizadores na base de dados.

### Configurações de segurança
1. CSRF desativado.
2. SessionCreationPolicy.STATELESS.
3. AuthenticationEntryPoint configurado para HTTP 401.
4. Endpoints de autenticação, erro e health check públicos.
5. Endpoints /api/admin/** protegidos com hasRole("ADMIN").
6. Restantes endpoints exigem autenticação.
7. JwtAuthenticationFilter executado antes de UsernamePasswordAuthenticationFilter.

### Análise técnica
A aplicação utiliza autenticação stateless baseada em JWT.

O servidor não depende de sessões HTTP tradicionais para manter o estado de autenticação dos utilizadores.

O filtro JWT é integrado na cadeia de filtros do Spring Security e permite processar os tokens antes da avaliação das regras de autorização.

A utilização de hasRole("ADMIN") corresponde à autoridade ROLE_ADMIN.

Os pedidos não autenticados aos recursos protegidos recebem HTTP 401 Unauthorized.

A desativação de CSRF é adequada ao modelo de API stateless utilizado, desde que não seja introduzida autenticação baseada em cookies enviados automaticamente pelo navegador.

### Decisões técnicas
- Utilizar JWT para autenticação.
- Utilizar Spring Security para autorização.
- Adotar autenticação stateless.
- Proteger os endpoints administrativos através de ROLE_ADMIN.
- Permitir os endpoints de health check para verificações de disponibilidade.

### Conclusão
SecurityConfig centraliza as regras de segurança HTTP da aplicação e integra o mecanismo de autenticação JWT com o controlo de acesso do Spring Security.
## 2026-11-21 — Análise do filtro de autenticação JWT

### Objetivo
Analisar a implementação do filtro responsável por processar tokens JWT nos pedidos HTTP.

### Ficheiro analisado
user-service/src/main/java/com/eventura/userservice/config/JwtAuthenticationFilter.java

### Comando executado

```powershell
Get-Content .\user-service\src\main\java\com\eventura\userservice\config\JwtAuthenticationFilter.java -Encoding UTF8
```

### Componentes identificados
- OncePerRequestFilter: classe base para filtros executados uma vez por pedido.
- JwtService: valida tokens e extrai o email.
- UserRepository: consulta os utilizadores na base de dados.
- SecurityContextHolder: mantém o contexto de segurança.
- UsernamePasswordAuthenticationToken: representa a autenticação.
- SimpleGrantedAuthority: representa a autoridade atribuída ao utilizador.

### Fluxo de processamento
1. Ler o cabeçalho HTTP Authorization.
2. Verificar a presença do prefixo Bearer.
3. Extrair o token JWT.
4. Validar o token através do JwtService.
5. Extrair o email do token.
6. Consultar o utilizador através do UserRepository.
7. Obter a role atual do utilizador na base de dados.
8. Criar o objeto UsernamePasswordAuthenticationToken.
9. Atualizar o SecurityContextHolder.
10. Continuar a cadeia de filtros.

### Tratamento de erros
- Token inválido ou expirado: HTTP 401.
- Utilizador inexistente: HTTP 401.
- JwtException ou IllegalArgumentException: limpeza do contexto e HTTP 401.
- Ausência do cabeçalho Bearer: o pedido continua para os restantes filtros.

### Análise técnica
A implementação utiliza autenticação stateless baseada em JWT.

As permissões são obtidas através da role atual armazenada na base de dados, permitindo que as regras de autorização utilizem as autoridades associadas ao utilizador.

A autenticação é disponibilizada aos restantes componentes do Spring Security através do SecurityContextHolder.

### Pontos a avaliar
- O acesso à base de dados em cada pedido autenticado introduz uma consulta adicional.
- Deve ser analisada a necessidade de verificar explicitamente o estado da conta do utilizador.
- As mensagens de erro podem ser uniformizadas linguisticamente.

### Conclusão
JwtAuthenticationFilter integra a autenticação JWT com o Spring Security, validando o token, identificando o utilizador e carregando as suas permissões atuais a partir da base de dados.

## 2026-11-21 — Análise do serviço de gestão JWT

### Objetivo
Analisar a geração, assinatura, leitura, validação e expiração dos tokens JWT.

### Ficheiro analisado
user-service/src/main/java/com/eventura/userservice/service/JwtService.java

### Comando executado

```powershell
Get-Content .\user-service\src\main\java\com\eventura\userservice\service\JwtService.java -Encoding UTF8
```

### Componentes identificados
- @Service: regista JwtService como componente Spring.
- SecretKey: representa a chave criptográfica.
- Decoders.BASE64: descodifica o segredo Base64.
- Keys.hmacShaKeyFor: constrói a chave HMAC.
- Jwts.builder: constrói tokens JWT.
- Jwts.parser: analisa e verifica tokens JWT.

### Carregamento do segredo
1. Consultar a variável de ambiente JWT_SECRET.
2. Se não estiver definida ou estiver vazia, procurar /run/secrets/jwt_secret.
3. Ler o ficheiro utilizando UTF-8.
4. Descodificar o segredo em Base64.
5. Construir a chave criptográfica HMAC.
6. Lançar IllegalStateException se não existir um segredo disponível.

### Geração do token
- Subject (sub): email do utilizador.
- Issued At (iat): instante de emissão.
- Expiration (exp): 60 minutos após a emissão.
- Assinatura: efetuada através da chave secreta HMAC.

### Validação do token
- Verificação da assinatura através de verifyWith(secretKey).
- Análise das claims através de parseSignedClaims(token).
- Verificação da existência do subject.
- Verificação de que o subject não está vazio.
- Verificação da existência da data de expiração.
- Verificação de que o token ainda não expirou.

### Análise técnica
A aplicação utiliza JWT assinado com uma chave simétrica HMAC.

O segredo pode ser fornecido por variável de ambiente ou através do ficheiro /run/secrets/jwt_secret.

A aplicação não utiliza um segredo predefinido quando as fontes de configuração não disponibilizam uma chave válida.

O token contém subject, instante de emissão e instante de expiração. A validade configurada é de 60 minutos.

As permissões do utilizador não são incluídas explicitamente no token. O JwtAuthenticationFilter consulta a role atual na base de dados.

### Pontos a avaliar
- Confirmar o algoritmo HMAC efetivamente selecionado e o comprimento da chave após descodificação Base64.
- Avaliar se o período de validade de 60 minutos é adequado.
- Avaliar uma estratégia de revogação de tokens, caso seja necessária.
- Controlar a precedência entre JWT_SECRET e o ficheiro secreto.
- Avaliar a inclusão de claims adicionais apenas se existir necessidade funcional.

### Conclusão
JwtService centraliza a gestão criptográfica dos tokens JWT, incluindo o carregamento do segredo, a geração de tokens assinados, a extração de claims e a validação da assinatura e da expiração.


## 2026-11-24 — Documentação do filtro de autenticação JWT

### Objetivo
Criar documentação temática detalhada sobre JwtAuthenticationFilter e a colaboração entre os componentes responsáveis pela autenticação JWT.

### Ficheiros analisados
- user-service/src/main/java/com/eventura/userservice/config/JwtAuthenticationFilter.java
- user-service/src/main/java/com/eventura/userservice/model/User.java
- user-service/src/main/java/com/eventura/userservice/repository/UserRepository.java
- user-service/src/main/java/com/eventura/userservice/service/JwtService.java
- user-service/src/main/java/com/eventura/userservice/config/SecurityConfig.java

### Comandos de análise e verificação executados

```powershell
Get-Content .\user-service\src\main\java\com\eventura\userservice\config\JwtAuthenticationFilter.java -Encoding UTF8
Get-Content .\user-service\src\main\java\com\eventura\userservice\model\User.java -Encoding UTF8
Get-Content .\user-service\src\main\java\com\eventura\userservice\repository\UserRepository.java -Encoding UTF8
Test-Path .\docs\security\jwt-authentication-filter.md
Get-Content .\docs\security\jwt-authentication-filter.md -Encoding UTF8 -TotalCount 35
Select-String -Path .\docs\security\jwt-authentication-filter.md -Pattern '^```|^[0-9]+\.\s|^#{1,6}\s'
```

### Resultado da criação
- O ficheiro docs/security/jwt-authentication-filter.md foi criado.
- Tamanho confirmado: 28 728 bytes.
- Data da gravação: 24/11/2026, 16:32:32.
- O documento contém explicações sobre o filtro JWT, JwtService, UserRepository, User, SecurityConfig, autenticação, authorities, SecurityContextHolder e respostas HTTP.
- A verificação inicial confirmou o título, a introdução, a tabela de componentes e a conclusão.

### Problemas identificados durante a gravação
1. A primeira tentativa de gravação falhou devido a um erro de sintaxe na expressão de criação da codificação UTF-8.
2. A tentativa seguinte falhou porque o método WriteAllText resolveu o caminho relativo a partir de C:\Users\eventura.
3. A gravação posterior com caminho absoluto foi bem-sucedida.
4. A primeira auditoria identificou um bloco Java sem delimitador Markdown de fecho e secções numeradas sem formatação de títulos Markdown.
5. Foi tentada uma correção automática com um bloco PowerShell extenso. A colagem fragmentada misturou instruções e conteúdo, pelo que o resultado não foi considerado válido.

### Recuperação e cópia de segurança
- Foi criada a cópia docs/security/jwt-authentication-filter.md.backup-formatting-20261124.
- Tamanho confirmado da cópia: 28 728 bytes.
- O documento original foi restaurado a partir dessa cópia com Copy-Item.
- A verificação posterior confirmou novamente 28 728 bytes, o título inicial e a conclusão.
- A cópia de segurança foi preservada.

### Ambiente de execução
- PowerShell 5.1.19041.6456.
- Codificação utilizada na gravação: UTF-8 sem BOM.

### Estado final
O documento temático foi recuperado e o seu conteúdo principal foi confirmado. A correção estrutural dos delimitadores Markdown e dos títulos das secções 4 a 28 permanece pendente.

Não foi efetuada qualquer alteração ao documento jwt-bcrypt-authorization.md durante esta atividade.

### Documento temático associado
docs/security/jwt-authentication-filter.md

### Próxima atividade
Auditar e corrigir a formatação Markdown do documento temático, preservando integralmente o conteúdo técnico e mantendo uma cópia de segurança.

## 2026-11-24 - Correção estrutural de jwt-authentication-filter.md

### Objetivo
Corrigir a estrutura Markdown do documento temático sem alterar o conteúdo técnico.

### Cópia de segurança
- Ficheiro: docs/security/jwt-authentication-filter.md.backup-formatting-20261124
- Tamanho: 28 728 bytes.
- SHA256 original e backup: CE6167C14D54009D138B8CA74E66BC2E4E9404D85BE4F2AB7186F297E00E993F
- Resultado: hashes iguais.

### Correções realizadas
1. Inserido o delimitador Markdown de fecho do bloco Java antes da secção 4.
2. Convertidas as secções 4 a 28 em títulos Markdown de terceiro nível (###).
3. Preservados os parágrafos, exemplos, listas e explicações técnicas.
4. Mantida intacta a cópia de segurança.

### Validação
- Ficheiro original: 29 517 bytes após correção.
- Documento de referência: 684 linhas.
- Documento corrigido: 684 linhas.
- Comparação com a transformação esperada: zero diferenças.
- Títulos corrigidos: 25.
- Blocos de código: abertura Java e respetivo fecho corretamente identificados.

### Resultado
Correção estrutural concluída e validada. A comparação linha por linha confirmou que não houve alterações adicionais ao conteúdo original.

### Próxima atividade
Auditar os restantes documentos temáticos da documentação do projeto, identificando problemas de estrutura, conteúdo incompleto, duplicações e necessidade de alinhamento com a implementação atual.

---

# Registo de execução — 26/11/2026

## 1. Objetivo da sessão

A sessão teve como objetivo continuar a consolidação da documentação técnica do projeto Cloud Native User Platform, com especial atenção ao documento:

`docs/security/jwt-bcrypt-authorization.md`

Pretendeu-se garantir que a documentação de segurança descreve de forma organizada e tecnicamente fundamentada os mecanismos de proteção de palavras-passe, autenticação baseada em JWT e autorização baseada em funções (RBAC).

O trabalho incidiu também na auditoria estrutural do documento e na preservação de cópias de segurança antes das alterações.

## 2. Estado inicial e proteção do documento

Antes das alterações, o documento apresentava:

- 940 linhas;
- 34 788 bytes;
- SHA-256: `497749EADA889DA5B7A7D761C74A1E0FC5B704043FEA1CCC74018737C0C172A7`.

Foi criada a seguinte cópia de segurança:

`docs/security/jwt-bcrypt-authorization.md.backup-20261126`

Esta cópia preserva o estado anterior à inclusão do novo capítulo sobre autorização e controlo de acesso.

## 3. Desenvolvimento do capítulo 3 — User, Repository e RBAC

Foi desenvolvido um capítulo dedicado à integração entre a entidade User, a persistência de dados, a autenticação JWT e a autorização baseada nas funções dos utilizadores.

O capítulo documenta os seguintes componentes:

### 3.1. Entidade User

Foi analisada a entidade JPA `User`, incluindo:

- Mapeamento da entidade para a tabela `users`;
- Identificador gerado pela base de dados;
- Validação dos campos;
- Restrição de unicidade do endereço de email;
- Armazenamento da palavra-passe sob a forma de hash BCrypt;
- Atribuição da função predefinida `ROLE_USER`;
- Construtores, getters e setters.

Foi também registada uma limitação da implementação atual: a entidade não possui um campo `enabled` ou `active` para controlar o estado da conta.

### 3.2. UserRepository

Foi documentada a interface `UserRepository`, baseada em `JpaRepository<User, Long>`, incluindo:

- Pesquisa de utilizadores por email através de `findByEmail`;
- Contagem de utilizadores por função através de `countByRole`;
- Atualização da função por identificador através de `updateRoleById`;
- Utilização de JPQL, `@Modifying` e parâmetros nomeados;
- Necessidade de contexto transacional nas operações de atualização.

Foi explicado que as atualizações JPQL em massa não sincronizam automaticamente as entidades que já estejam carregadas no contexto de persistência.

### 3.3. JwtAuthenticationFilter

Foi documentado o funcionamento do filtro JWT, incluindo:

1. Leitura do cabeçalho HTTP Authorization;
2. Identificação do esquema Bearer;
3. Validação do token através do JwtService;
4. Extração do email associado ao token;
5. Pesquisa do utilizador na base de dados;
6. Obtenção da função atual do utilizador;
7. Criação de `SimpleGrantedAuthority`;
8. Criação do objeto de autenticação;
9. Registo da autenticação no `SecurityContextHolder`;
10. Tratamento de tokens inválidos e resposta HTTP 401.

Foi destacada a decisão arquitetural de consultar a função atual na base de dados durante os pedidos autenticados, em vez de depender exclusivamente da função eventualmente incluída no token JWT.

Esta abordagem permite que alterações de função tenham efeito sem exigir necessariamente a emissão de um novo token, mas introduz uma consulta à base de dados por pedido autenticado.

### 3.4. SecurityConfig

Foi analisada a configuração de segurança, incluindo:

- Política de sessão stateless;
- Desativação de CSRF no contexto da API protegida por Bearer Tokens;
- Tratamento de pedidos não autenticados com HTTP 401;
- Permissão de acesso aos endpoints públicos de autenticação;
- Permissão do endpoint de erro;
- Permissão dos endpoints de health check do Actuator;
- Proteção dos endpoints administrativos através de `hasRole("ADMIN")`;
- Exigência de autenticação para os restantes endpoints;
- Posicionamento do filtro JWT antes de `UsernamePasswordAuthenticationFilter`.

Foi explicada a diferença entre HTTP 401 (não autenticado) e HTTP 403 (autenticado, mas sem autorização suficiente).

## 4. Fluxo integrado de autenticação e autorização

Foi documentada a interação entre os componentes de segurança:

1. O utilizador envia as credenciais para o endpoint de autenticação.
2. A aplicação valida as credenciais e utiliza BCrypt para verificar a palavra-passe.
3. Após autenticação bem-sucedida, é emitido um token JWT.
4. O cliente envia o token nas chamadas seguintes através do cabeçalho Authorization: Bearer.
5. O JwtAuthenticationFilter valida o token e identifica o utilizador.
6. A aplicação consulta a base de dados para obter a função atual desse utilizador.
7. O Spring Security utiliza as autoridades associadas à autenticação para avaliar as regras de acesso.
8. Os endpoints administrativos exigem a autoridade correspondente a ROLE_ADMIN.

Foi registada a distinção entre autenticação (identificar quem faz o pedido) e autorização (determinar o que esse utilizador pode executar).

## 5. Auditoria estrutural do documento Markdown

Após a inclusão do capítulo 3, foi realizada uma verificação estrutural do documento.

### 5.1. Problema identificado nos blocos de código

A primeira auditoria identificou:

- 1 891 linhas;
- 74 522 bytes;
- 19 delimitadores de blocos de código.

Foi detetado um bloco de código Java sem delimitador de fecho, iniciado aproximadamente na linha 987. A estrutura incorreta afetava a interpretação das secções seguintes pelo Markdown.

### 5.2. Tentativa de correção com caminho relativo

A primeira tentativa de correção utilizou um caminho relativo numa chamada à API .NET `System.IO.File`.

A operação falhou porque o caminho foi resolvido como:

`C:\Users\eventura\docs\security\jwt-bcrypt-authorization.md`

em vez do caminho dentro do repositório.

O erro apresentado foi `DirectoryNotFoundException`.

Foi verificado que a tentativa não tinha alterado o documento. A causa foi a resolução do caminho relativo na chamada .NET, e não um problema no conteúdo do ficheiro.

### 5.3. Correção com caminho absoluto

A correção foi executada utilizando o caminho absoluto do documento.

Após a correção, o documento passou a apresentar:

- 1 891 linhas;
- 74 532 bytes;
- 20 delimitadores de blocos de código.

A quantidade par de delimitadores confirmou a correção do desequilíbrio estrutural inicialmente identificado.

### 5.4. Correção da hierarquia dos títulos

Foi criada uma segunda cópia de segurança antes da correção dos títulos:

`docs/security/jwt-bcrypt-authorization.md.backup-before-heading-fix-20261126`

O SHA-256 dessa cópia foi:

`0254C604B1156E95656CB2024E4B5411F8E995F6B93001AE5938263D9E75C2C6`

Foram corrigidos 60 títulos que não apresentavam os marcadores Markdown adequados.

A hierarquia aplicada foi:

- `##` para as secções principais do capítulo 3;
- `###` para as respetivas subseções.

O objetivo foi assegurar uma estrutura coerente, facilitar a navegação e permitir a correta interpretação do documento por leitores Markdown.

## 6. Auditoria final e evidências

Depois das correções, foi realizada uma nova verificação estrutural.

Resultados finais:

| Verificação | Resultado |
|---|---:|
| Total de linhas | 1 893 |
| Tamanho | 74 763 bytes |
| Títulos principais do capítulo 3 | 11 |
| Subseções do capítulo 3 | 44 |
| Delimitadores de blocos de código | 20 |
| Títulos numerados sem marcadores Markdown | Nenhum |

SHA-256 final:

`FB7299185D232058DE7A1519564FA5E126AFF6B911373B6B0F4802544D3F1485`

O resultado confirma a integridade estrutural do documento no momento da auditoria.

Esta verificação foi estrutural. Não representa, por si só, uma auditoria integral de correção técnica de todo o projeto ou de todos os exemplos documentados.

## 7. Lições técnicas e decisões

Esta sessão permitiu consolidar as seguintes lições:

- As operações de escrita através de `System.IO.File` devem utilizar caminhos absolutos neste ambiente, evitando a resolução inesperada de caminhos relativos.
- Uma mensagem de sucesso só deve ser apresentada depois de a operação terminar sem exceções.
- A integridade de documentos importantes deve ser verificada através de tamanho, conteúdo e SHA-256.
- As cópias de segurança devem ser criadas antes de alterações estruturais significativas.
- A documentação temática deve preservar explicações técnicas, decisões arquiteturais, limitações e fluxos de funcionamento, não se limitando a uma lista de ficheiros ou comandos.
- Uma auditoria estrutural do Markdown deve verificar títulos, hierarquia e equilíbrio dos blocos de código.

## 8. Estado e continuidade

O documento `docs/security/jwt-bcrypt-authorization.md` foi atualizado e passou na auditoria estrutural realizada nesta sessão.

As cópias de segurança anteriores foram preservadas.

O diário cronológico está a ser atualizado para registar esta atividade e as respetivas evidências.

Próxima atividade: continuar a revisão da documentação temática do projeto, distinguindo a documentação já concluída dos componentes técnicos que ainda necessitam de implementação, validação ou melhoria.

---

# 9. Auditoria final da visão geral da arquitetura

**Data:** 26 de novembro de 2026

**Documento revisto:** `docs/architecture/architecture-overview.md`

**Contexto:** revisão estrutural, formatação Markdown, navegação interna e integridade documental do projeto Cloud Native User Platform.

## 9.1. Objetivo da atividade

Foi realizada uma revisão da visão geral da arquitetura com o objetivo de melhorar a legibilidade, consistência e qualidade da documentação técnica.

A revisão incidiu sobre:

- Hierarquia dos títulos Markdown.
- Delimitação dos diagramas e da árvore do repositório.
- Conversão de tabelas para sintaxe Markdown.
- Verificação dos blocos de código.
- Validação dos links internos.
- Atualização das datas de documentação.
- Preservação de cópias de segurança.
- Verificação da integridade através de comparação textual e SHA-256.

Esta atividade foi uma auditoria documental. Não implicou alterações ao código da aplicação, aos containers, à base de dados ou aos manifestos Kubernetes.

## 9.2. Documento e cópias de segurança

Documento principal:

`docs/architecture/architecture-overview.md`

Foram preservadas as seguintes cópias de segurança:

- `architecture-overview.md.backup-20261126`
- `architecture-overview.md.backup-tables-20261126`
- `architecture-overview.md.backup-final-review-20261126`

As cópias correspondem a diferentes momentos da revisão e permitem recuperar estados anteriores do documento.

A cópia `architecture-overview.md.backup-final-review-20261126` foi utilizada como referência direta para a comparação final de integridade.

## 9.3. Correções da estrutura Markdown

Foram realizadas as seguintes melhorias:

1. Delimitação dos diagramas ASCII através de blocos de código Markdown.
2. Organização da árvore do repositório num bloco de código identificado como `text`.
3. Correção da hierarquia dos títulos.
4. Utilização de `##` para secções principais.
5. Utilização de `###` para subseções.

A hierarquia de títulos facilita a navegação, melhora a interpretação do documento por leitores Markdown e permite que ferramentas de documentação reconheçam corretamente a estrutura.

Na auditoria final foram identificados 29 títulos Markdown.

## 9.4. Conversão das tabelas

Três conjuntos de informação foram convertidos para tabelas Markdown.

### Tabela PostgreSQL

Documenta as propriedades da base de dados utilizada pela aplicação:

| Propriedade | Valor |
|---|---|
| Sistema de gestão | PostgreSQL |
| Versão | 16 |
| Base de dados | userdb |
| Utilizador da aplicação | user_service_app |
| Container Docker | userdb-postgres |
| Porta | 5432 |

### Tabela Flyway

Documenta a evolução do esquema da base de dados:

| Migração | Descrição |
|---|---|
| V1__create_users_table.sql | Criação da tabela de utilizadores |
| V2__add_password_to_users.sql | Adição da palavra-passe |
| V3__add_role_to_users.sql | Adição da role |

### Tabela de decisões arquiteturais

Foi também organizada a relação entre tecnologias, mecanismos e objetivos arquiteturais, incluindo Spring Boot, DTOs, JWT, BCrypt, PostgreSQL, Flyway, Docker, Kubernetes Deployment, ClusterIP, HPA, Actuator e mecanismos de hardening.

A conversão permite apresentar informação técnica de forma estruturada e consistente, sem depender de alinhamentos manuais de texto.

## 9.5. Diagnóstico e correção da verificação PowerShell

Durante a validação das tabelas foi utilizada inicialmente a seguinte abordagem:

`Select-String -InputObject $lines -Pattern $pattern`

A abordagem não produziu os resultados esperados porque, neste contexto, o array de linhas foi tratado como um objeto de entrada, em vez de ser pesquisado como ficheiro linha a linha.

A ausência de resultados não demonstrava que as tabelas estivessem ausentes.

A verificação foi corrigida através da pesquisa direta no ficheiro:

`Select-String -Path $file -Pattern '^\| Propriedade \| Valor \|'`

Foram posteriormente confirmados os três cabeçalhos:

- `| Propriedade | Valor |`
- `| Migração | Descrição |`
- `| Decisão | Objetivo |`

Os dados das tabelas foram também inspecionados através da opção `-Context`.

A validação confirmou que os três conjuntos de informação estavam presentes e que os antigos cabeçalhos em texto simples já não existiam.

**Lição técnica:** quando se pretende pesquisar um ficheiro com `Select-String`, deve utilizar-se `-Path`. A utilização de `-InputObject` com arrays exige atenção à forma como o PowerShell processa os objetos recebidos.

## 9.6. Auditoria dos links internos

Foram identificados e verificados nove links internos na secção de documentos relacionados.

Os destinos foram resolvidos relativamente ao diretório do documento de arquitetura.

Resultado:

| Verificação | Resultado |
|---|---:|
| Links encontrados | 9 |
| Links válidos | 9 |
| Links inválidos | 0 |

Todos os documentos referenciados foram encontrados no repositório.

## 9.7. Atualização das datas

Foram atualizadas duas referências temporais:

- Data da documentação no cabeçalho.
- Data de referência na nota de manutenção.

Ambas passaram de 20 para 26 de novembro de 2026.

A alteração foi efetuada apenas depois de confirmar que cada referência antiga existia exatamente uma vez.

Foi criada uma cópia de segurança antes da escrita.

## 9.8. Auditoria final de integridade

A última verificação comparou o conteúdo atual com a cópia de segurança criada imediatamente antes da atualização das datas.

O conteúdo esperado foi reconstruído aplicando à cópia de segurança exclusivamente as duas substituições de data.

A comparação textual, utilizando `System.StringComparison.Ordinal`, confirmou:

`Apenas as duas datas foram alteradas: True`

### Resultados estruturais

| Verificação | Resultado |
|---|---:|
| Total de linhas | 517 |
| Delimitadores de blocos de código | 6 |
| Blocos de código equilibrados | Sim |
| Títulos Markdown | 29 |
| Tabelas identificadas | 3 |
| Links internos | 9 |
| Links inválidos | 0 |
| Referências antigas à data de 20 de novembro | 0 |

### SHA-256 final

`6390CA4ADEAED3BBA8C225F3BD67AE0539B147372A7711F30463000D412282A7`

O hash identifica o conteúdo do documento no momento da auditoria e permite futuras comparações de integridade.

## 9.9. Decisão técnica e resultado

A revisão de `docs/architecture/architecture-overview.md` foi concluída com resultado aprovado.

O documento apresenta uma estrutura Markdown consistente, três tabelas corretamente formatadas, nove referências internas válidas e data de documentação atualizada.

A comparação com a cópia de segurança confirmou que as únicas alterações finais foram as duas atualizações de data.

A auditoria foi estrutural e documental. Não deve ser interpretada como uma validação integral da correção funcional da aplicação ou de todos os componentes da infraestrutura.

**Estado:** APROVADO — auditoria estrutural e integridade documental confirmadas.

**Próxima atividade:** continuar a revisão dos restantes documentos temáticos, preservando as explicações técnicas, decisões, limitações, comandos executados e evidências de validação.


---

# 10. Consolidação da documentação técnica — 26/11/2026

## 10.1. Documentação de autoscaling horizontal (HPA)

Foi concluída a documentação `docs/kubernetes/hpa-autoscaling.md`.

- Tamanho: 10.681 bytes.
- Linhas: 289.
- Títulos: 16.
- Delimitadores de código: 30, equilibrados.
- Linhas de tabelas: 30.

O documento descreve o Horizontal Pod Autoscaler com `autoscaling/v2`, mínimo de uma réplica, máximo de três réplicas e objetivo de utilização média de CPU de 70%. Explica a dependência do Metrics Server, o funcionamento da recolha de métricas, o diagnóstico e a interpretação do comportamento do HPA.

Foi documentada uma distinção importante: a existência de um gerador de carga e de um HPA configurado não demonstra, por si só, que ocorreu um aumento efetivo de réplicas. Não se afirma que o escalonamento tenha sido observado sem evidência correspondente.

## 10.2. Estratégia e resultados de testes

Foi criado `docs/testing/testing-strategy.md`.

- Tamanho: 7.413 bytes.
- Linhas: 166.
- Títulos: 13.
- Delimitadores de código: 6, equilibrados.
- Linhas de tabelas: 34.
- SHA256: `8415D6BF97B3D7887FB0C939E6E10699AF5DE85A9E6AC0E653F0FB564F962E9D`.

A documentação apresenta quatro classes de testes e 18 resultados bem-sucedidos nos relatórios Maven Surefire consultados:

| Classe de teste | Testes aprovados |
| --- | ---: |
| AuthControllerIntegrationTest | 8 |
| AdminServiceTest | 8 |
| UserServiceTest | 1 |
| UserServiceApplicationTests | 1 |
| Total | 18 |

Os resultados foram consultados nos relatórios existentes. Não representam uma nova execução do Maven nesta etapa de documentação.

## 10.3. Guia de troubleshooting

Foi criado e validado `docs/troubleshooting/troubleshooting.md`.

- Linhas: 256.
- Títulos: 38.
- Delimitadores de código: 18, equilibrados.
- Linhas de tabelas: 0.
- Tamanho: 9.269 bytes.
- SHA256: `EEF1DFE1EC61CA2254DE2269C6D537CB012BC978F1AB68D9DBCBFE999CDA5D4A`.

O guia reúne diagnósticos e resoluções relacionados com a ligação ao Kubernetes, kubeconfig e certificados, namespace, conectividade com PostgreSQL, Metrics Server, métricas do HPA, comportamento do autoscaling, PowerShell e integridade Markdown.

## 10.4. Validação e qualidade documental

Foram utilizadas verificações PowerShell para contar linhas e títulos, verificar o equilíbrio dos delimitadores de blocos de código, identificar linhas de tabelas, consultar metadados dos ficheiros e calcular hashes SHA256.

Durante a produção documental, ocorreram dificuldades de sintaxe e interpretação de here-strings no PowerShell 5.1. Para tornar a criação e atualização dos documentos mais previsível, foi adotada a construção de conteúdo através de arrays de strings e a gravação com `System.IO.File`, utilizando UTF-8 sem BOM.

As cópias de segurança foram criadas antes das alterações aos documentos existentes, preservando a possibilidade de recuperação.

## 10.5. Estado desta etapa

A documentação temática de HPA, testes e troubleshooting foi criada e submetida às verificações estruturais indicadas. A auditoria global dos ficheiros Markdown e das ligações internas do README permanece como etapa seguinte.

## 11. Auditoria final e integridade da documentação — 26/11/2026

### 11.1. Objetivo da auditoria

Foi realizada uma auditoria final aos documentos Markdown existentes na pasta docs, excluindo os ficheiros de cópia de segurança.

O objetivo foi verificar a estrutura Markdown, a correspondência dos delimitadores de blocos de código, a organização dos títulos e a integridade dos ficheiros através de hashes SHA-256.

### 11.2. Resultado da auditoria estrutural

| Indicador | Resultado |
|---|---:|
| Documentos Markdown analisados | 13 |
| Documentos com delimitadores de código desequilibrados | 0 |
| Documentos aprovados na validação dos blocos de código | 13 |
| Documentos com erros estruturais identificados nesta auditoria | 0 |
| Resultado | APROVADO |

Todos os 13 documentos analisados apresentaram uma quantidade par de delimitadores de blocos de código. Esta validação confirma a correspondência estrutural dos delimitadores, não substituindo uma revisão semântica de cada exemplo de código.

### 11.3. Correções de estrutura Markdown

Durante a revisão foram identificados e corrigidos blocos de código que não tinham delimitadores de fecho:

- spring-boot-user-service.md: encerramento do bloco que continha a estrutura de diretórios do projeto.
- docker-containerization.md: encerramento do bloco de código que continha o Dockerfile.
- kubernetes-deployment.md: encerramento do bloco que continha o diagrama de arquitetura.
- project-execution-log.md: correção de um bloco de código que já se encontrava sem delimitador de fecho. A inspeção inicial identificou 17 delimitadores; após a correção, o documento passou a apresentar 18.

A correção do diário cronológico foi precedida pela criação de uma cópia de segurança. O mesmo procedimento foi aplicado aos documentos técnicos corrigidos.

### 11.4. Normalização do documento PostgreSQL e Flyway

O documento database/postgresql-flyway.md foi revisto para utilizar uma hierarquia de títulos Markdown consistente.

- 13 títulos de secção convertidos para o nível ##.
- 17 títulos de subseção convertidos para o nível ###.
- 21 itens de listas numeradas preservados como conteúdo de lista.
- Total de linhas após a alteração: 330.
- A estrutura original de blocos de código foi preservada; o documento não utilizava delimitadores de código.

### 11.5. Validação das ligações internas do README

Foi também realizada a validação das 12 ligações internas apresentadas no README.md.

- Ligações verificadas: 12.
- Ligações válidas: 12.
- Ligações quebradas: 0.

### 11.6. Cópias de segurança criadas

Antes das alterações estruturais foram preservadas cópias dos documentos originais:

- application/spring-boot-user-service.md.backup-before-fence-repair-20261126
- docker/docker-containerization.md.backup-before-fence-repair-20261126
- kubernetes/kubernetes-deployment.md.backup-before-fence-repair-20261126
- database/postgresql-flyway.md.backup-before-heading-format-20261126
- project-execution-log.md.backup-before-markdown-fence-repair-20261126
- project-execution-log.md.backup-before-final-audit-20261126

### 11.7. Registo de integridade SHA-256

Foram calculados hashes SHA-256 para os documentos após as correções e antes desta atualização final do diário cronológico.

| Documento | SHA-256 |
|---|---|
| application/spring-boot-user-service.md | 4317ED662D0C0CE0F1A8B5557D46CE5495D04F6528B44EEA3927C2F70D783F62 |
| architecture/architecture-overview.md | 6390CA4ADEAED3BBA8C225F3BD67AE0539B147372A7711F30463000D412282A7 |
| database/postgresql-flyway.md | 6FBFFB55DD44B7C2E08295359882EE6AE88627411DA4540AB471F37CD13CF3DF |
| docker/docker-containerization.md | 5BA75352096605477A0E4A0C6AE638C94633B2F0A16DB361003DC131CC3847FC |
| kubernetes/hpa-autoscaling.md | B2C630A2BE61CA3BEDCB58D530F04B6EC571440EB094ED21E25323224A5BD793 |
| kubernetes/kubernetes-deployment.md | A8C1C8214DF939DF1EA1F522DDBE5FAC597ADB105056C67AAD4047A8E8F31D94 |
| kubernetes/metrics-server.md | 7D42BF9E5A70477C7EC75A042A2B26968F6AD89537218D7049DDCF0DD4D73C22 |
| README.md | 921A1CCADBE7072BA5C0D11F3A1ACE415B6F831A8BCB70774BCBA76AE52720FB |
| security/jwt-authentication-filter.md | D514EBAC0F2C9BF2EBF120FF8FAE4A280BEF1789FB503EB6046274A8CDD76554 |
| security/jwt-bcrypt-authorization.md | FB7299185D232058DE7A1519564FA5E126AFF6B911373B6B0F4802544D3F1485 |
| testing/testing-strategy.md | 8415D6BF97B3D7887FB0C939E6E10699AF5DE85A9E6AC0E653F0FB564F962E9D |
| troubleshooting/troubleshooting.md | EEF1DFE1EC61CA2254DE2269C6D537CB012BC978F1AB68D9DBCBFE999CDA5D4A |

O hash SHA-256 definitivo do próprio project-execution-log.md será calculado depois da gravação desta secção, uma vez que qualquer alteração ao diário modifica o seu hash.

### 11.8. Conclusão

A auditoria estrutural da documentação foi concluída com resultado APROVADO. Os 13 documentos Markdown passaram a validação dos delimitadores de código, as 12 ligações internas do README foram verificadas e as correções identificadas foram registadas.

Esta atividade incidiu sobre a documentação. Não representa uma nova execução dos testes da aplicação nem uma nova demonstração de escalabilidade do HPA.

## 12. Preparação do repositório Git para CI/CD — segurança e exclusões

### 12.1. Objetivo

Antes de implementar GitHub Actions, foi iniciada a preparação do repositório para publicação segura. A atividade incluiu a inspeção dos ficheiros rastreados e não rastreados, a análise dos ficheiros .gitignore e a identificação nominal de segredos e backups.

### 12.2. Estado inicial e inspeções

O repositório encontrava-se na branch main, sincronizado com origin/main na inspeção inicial. Existiam alterações locais no .gitignore principal e diversos diretórios e ficheiros ainda não rastreados, incluindo user-service, k8s, docs e compose.yaml.

A inspeção do .gitignore principal confirmou regras para .env, .env.* e target/. O .gitignore interno de user-service já continha .secrets/, .env e target/.

Foram identificados os ficheiros locais user-service/.secrets/db_password.txt e user-service/.secrets/jwt_secret.txt, bem como o backup backups/userdb-before-k8s-recovery.dump.

Também foram identificadas cópias de segurança de documentação, configurações, Maven e Kubernetes. Os ficheiros SQL das migrações Flyway foram classificados como conteúdo oficial e não devem ser excluídos.

### 12.3. Alteração do .gitignore principal

Foram acrescentadas as seguintes regras, preservando as regras preexistentes:

```gitignore
**/.secrets/
/backups/
*.dump
*.backup
*.backup-*
*.bak
*.before-consolidation-*
```

A alteração foi realizada com PowerShell e System.IO.File.AppendAllText, utilizando a codificação UTF-8 sem BOM previamente definida em $encoding.

### 12.4. Validação

Foi executado git check-ignore -v para nove caminhos representativos. Os nove foram reconhecidos como ignorados, incluindo os dois segredos, o dump PostgreSQL e cópias de segurança de documentação, configuração e manifestos.

Resultado: 9/9 caminhos protegidos.

### 12.5. Decisões e limitações

Foi decidido manter os dois ficheiros .gitignore, atribuindo ao ficheiro principal a proteção transversal de segredos e backups e ao ficheiro interno as regras específicas do módulo Maven.

A validação de git check-ignore confirma regras de exclusão, mas não inspeciona o conteúdo dos ficheiros nem remove ficheiros já rastreados. Por isso, não foram executados git add, git commit ou git push nesta etapa.

Ficou pendente a revisão do conteúdo das configurações oficiais, incluindo application.properties, application-docker.properties e compose.yaml, antes de qualquer publicação.

### 12.6. Documentação técnica

Foi criado o documento docs/security/git-repository-security.md para preservar o contexto, as regras, os comandos, os resultados, as decisões e as limitações desta atividade.

### 12.7. Estado

Proteção inicial dos segredos e backups: CONCLUÍDA E VALIDADA.

Auditoria do conteúdo dos ficheiros candidatos a publicação: PENDENTE.

Publicação inicial no GitHub: PENDENTE.

### 12.8. Pesquisa de certificados e chaves

Foi pesquisado no repositório um conjunto de extensões associadas a certificados, chaves privadas, pedidos de assinatura e keystores.

Não foram encontrados ficheiros correspondentes às extensões pesquisadas. Esta conclusão limita-se às extensões e aos diretórios abrangidos pela pesquisa.

### 12.9. Pesquisa de padrões de credenciais

Foi executada uma pesquisa de padrões associados a passwords, secrets, tokens, API keys, chaves privadas e identificadores de credenciais cloud.

Os resultados foram revistos por ficheiro e linha, sem apresentar os valores encontrados no terminal. A maioria correspondia a nomes de propriedades, variáveis de ambiente, campos DTO, exemplos ou referências documentais.

Foi confirmada uma password literal em user-service/src/main/resources/application.properties, na propriedade spring.datasource.password.

### 12.10. Remoção da password literal

Antes da alteração foi criada uma cópia de segurança com o nome application.properties.backup-before-secret-removal-20261129.

SHA-256 do ficheiro original e da cópia de segurança: 2CB579F646DBEF9924A7C6745AA54DB05C41F9EBE285DE1920F4FBB566EEF934.

A propriedade spring.datasource.password foi removida de application.properties, preservando as restantes configurações.

SHA-256 do ficheiro após a alteração: 2B3ADD685AD982AAB1E10DA7E5DC23C61492DA4C9F9199A7FAB21A0DBF37ACA3.

O valor anteriormente configurado foi disponibilizado à sessão PowerShell através de SPRING_DATASOURCE_PASSWORD, sem ser apresentado no terminal.

A validação posterior confirmou zero passwords literais no ficheiro. A remoção da configuração não correspondeu à rotação da password na base de dados; essa rotação permanece pendente de avaliação caso a credencial continue válida.

### 12.11. Disponibilização dos segredos para os testes

O segredo JWT foi carregado a partir de user-service/.secrets/jwt_secret.txt para a variável de ambiente JWT_SECRET da sessão PowerShell.

A validação confirmou que SPRING_DATASOURCE_PASSWORD e JWT_SECRET estavam definidas, sem apresentar os respetivos valores.

### 12.12. Execução e validação Maven

Foi executado inicialmente .\\mvnw.cmd clean verify no diretório user-service. Essa primeira execução terminou com BUILD FAILURE: 18 testes executados, zero falhas e nove erros.

Posteriormente, foi carregada a variável JWT_SECRET a partir do ficheiro local de segredo e repetido o comando .\\mvnw.cmd clean verify.

A segunda execução terminou com BUILD SUCCESS.

Resultados dos testes:

| Classe de teste | Testes | Falhas | Erros |
|---|---:|---:|---:|
| AuthControllerIntegrationTest | 8 | 0 | 0 |
| AdminServiceTest | 8 | 0 | 0 |
| UserServiceTest | 1 | 0 | 0 |
| UserServiceApplicationTests | 1 | 0 | 0 |
| Total | 18 | 0 | 0 |

Durante a execução, a aplicação estabeleceu ligação à base de dados PostgreSQL 16.15. O Flyway validou as três migrações e confirmou que o esquema se encontrava atualizado na versão 3.

A compilação e a criação do JAR, incluindo o repackage do Spring Boot, terminaram com sucesso.

Foram também observados avisos não bloqueantes relativos a spring.jpa.open-in-view no contexto dos testes e ao carregamento dinâmico do agente Mockito. Estes avisos ficam registados para avaliação posterior.

### 12.13. Estado após a auditoria de credenciais

| Atividade | Estado observado |
|---|---|
| Pesquisa de ficheiros de certificados e chaves | Concluída para as extensões pesquisadas |
| Revisão dos resultados da pesquisa de padrões | Concluída |
| Remoção da password literal de application.properties | Concluída e validada |
| Preservação do ficheiro original | Backup criado e hash confirmado |
| Variáveis SPRING_DATASOURCE_PASSWORD e JWT_SECRET | Definidas na sessão de teste |
| Testes Maven | 18 executados, sem falhas ou erros |
| Rotação da password da base de dados | Pendente de avaliação |
| Revisão final de todos os ficheiros candidatos a publicação | Pendente |
| Primeiro commit e publicação no GitHub | Pendentes |

Esta validação corresponde a uma execução local. Não foi executado ainda um pipeline GitHub Actions. Não foram realizados git add, commit ou push nesta etapa.

### 12.14. Registo complementar de integridade documental

O documento docs/security/git-repository-security.md foi criado e auditado depois da auditoria estrutural original registada na secção 11.

A validação confirmou 254 linhas, 25 títulos, 14 delimitadores de código equilibrados e codificação UTF-8 sem BOM.

SHA-256 validado de docs/security/git-repository-security.md:

87F6807DA4E919285DA5EB53B4E83B7B7A1920290E87C36FF041EA48ED667DB4

O backup anterior à atualização do documento foi preservado e o seu SHA-256 corresponde ao valor original registado na auditoria.

Este registo é complementar à tabela histórica da secção 11.7. Os hashes dessa tabela não foram substituídos, pois representam o estado dos documentos no momento da auditoria original.

# 13. Recuperação do ambiente Docker e Kubernetes após reinício do computador — 05/12/2026
## 13.1. Contexto da ocorrência

Após o desligamento e posterior arranque do computador, verificou-se que o container PostgreSQL `userdb-postgres` se encontrava parado. A indisponibilidade da base de dados provocou falhas de ligação nas aplicações que dependem dela, tanto no ambiente Docker como no Kubernetes.

O objectivo desta intervenção foi diagnosticar a causa, recuperar os serviços e verificar a integridade dos dados antes de efectuar qualquer alteração à configuração.

## 13.2. Diagnóstico inicial dos containers

Foram consultados os containers com `docker ps -a` e o estado do PostgreSQL com `docker inspect userdb-postgres --format '{{json .State}}'`.

O PostgreSQL apresentava inicialmente o estado `Exited (255)`. O container da aplicação também tinha apresentado falhas de ligação à base de dados.

A análise dos logs com `docker logs userdb-postgres --tail 150` mostrou mensagens de recuperação automática do PostgreSQL após interrupções anteriores. Não foi encontrada evidência directa de corrupção dos dados.

## 13.3. Verificação da persistência e integridade da base de dados

A inspecção dos mounts com `docker inspect userdb-postgres --format '{{json .Mounts}}'` confirmou que os dados estavam armazenados num volume Docker persistente, montado em `/var/lib/postgresql/data`.

Após iniciar o PostgreSQL, foram executadas as seguintes verificações:

- `docker exec userdb-postgres pg_isready -U user_service_app -d userdb` — confirmou que o servidor aceitava ligações.
- `Test-NetConnection 127.0.0.1 -Port 5432` — confirmou a disponibilidade da porta TCP local.
- Uma consulta SQL confirmou a base de dados `userdb`, o utilizador `user_service_app` e a versão PostgreSQL 16.15.
- A consulta às tabelas confirmou a presença de `users` e `flyway_schema_history`.
- A consulta ao histórico Flyway confirmou as migrações V1, V2 e V3 com estado `success = true`.

Não foi necessário recriar a base de dados, eliminar volumes ou executar novamente as migrações manualmente.

## 13.4. Recuperação da aplicação Docker

Os logs da aplicação foram consultados com `docker logs user-service --tail 100`.

Após a recuperação da base de dados, a aplicação conseguiu estabelecer ligação através de `jdbc:postgresql://userdb-postgres:5432/userdb`. O Flyway validou as três migrações e confirmou que o esquema estava actualizado na versão 3.

O arranque do Spring Boot foi concluído e o endpoint de readiness foi testado através de `Invoke-WebRequest -Uri "http://localhost:8081/actuator/health/readiness" -UseBasicParsing`, que devolveu HTTP 200.

## 13.5. Recuperação da aplicação Kubernetes

No namespace `user-platform`, a consulta `kubectl get pods -n user-platform -o wide` confirmou que o Pod da aplicação estava `1/1 Running`.

A consulta `kubectl get deployment user-service -n user-platform` confirmou uma réplica disponível (`1/1`). Os logs do Deployment confirmaram a ligação à base de dados através de `host.docker.internal:5432`, a validação das três migrações Flyway e o arranque do Spring Boot.

O comando `kubectl top pods -n user-platform` também devolveu métricas para o Pod. O HPA apresentou utilização de CPU de 3%, abaixo do alvo de 70%, e regressou a uma réplica.

## 13.6. Diagnóstico da política de reinício do PostgreSQL

A inspecção da política de reinício revelou que o PostgreSQL tinha `RestartPolicy=no`, enquanto o container `user-service` tinha `RestartPolicy=unless-stopped`.

A inspecção das labels do PostgreSQL não revelou labels de Docker Compose. A pesquisa no `compose.yaml` da raiz identificou apenas a definição do serviço `user-service`, não uma definição do PostgreSQL.

Esta evidência indicou que a política de reinício do PostgreSQL não estava configurada para o iniciar automaticamente após uma reinicialização do Docker Engine.

## 13.7. Correcção aplicada

Foi aplicada a seguinte alteração ao container existente:

`docker update --restart unless-stopped userdb-postgres`

A configuração foi confirmada com `docker inspect userdb-postgres --format '{{json .HostConfig.RestartPolicy}}'`, cujo resultado indicou `Name=unless-stopped`.

A alteração foi feita sem recriar o container e sem eliminar ou modificar o volume de dados.

## 13.8. Resultado e estado final

No final da intervenção, as verificações confirmaram:

- PostgreSQL operacional e a aceitar ligações.
- Volume persistente mantido e tabelas da aplicação presentes.
- Três migrações Flyway validadas.
- Aplicação Docker operacional, com readiness HTTP 200.
- Deployment Kubernetes com uma réplica disponível.
- Métricas de CPU disponíveis e HPA a apresentar utilização válida.
- Política de reinício do PostgreSQL alterada para `unless-stopped`.

A causa operacional imediata foi a indisponibilidade do container PostgreSQL após o arranque do computador, associada à política de reinício `no`. A alteração da política reduz a possibilidade de repetição desta situação quando o Docker Engine reiniciar.

Como melhoria estrutural futura, deverá ser avaliada a inclusão do PostgreSQL no ficheiro Compose, preservando cuidadosamente o volume, a rede, as credenciais e as restantes definições existentes. Essa alteração não faz parte desta intervenção.

# 14. Criação e teste de recuperação de backup PostgreSQL — 06/12/2026

## 14.1. Objectivo

Antes de avançar com alterações relacionadas com a gestão de credenciais e Docker Secrets, foi criado um backup actualizado da base de dados PostgreSQL e realizado um teste isolado de restauração.

O objectivo foi verificar não apenas a legibilidade do ficheiro de backup, mas também a capacidade efectiva de recuperar a estrutura e os dados da base de dados, sem modificar a base original.

## 14.2. Criação e identificação do backup

Foi criado um backup da base de dados `userdb` através do comando:

`docker exec userdb-postgres sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc -f "$1"' sh $containerBackup`

O ficheiro foi posteriormente copiado do container para o computador através de `docker cp`.

Identificação do backup:

- Ficheiro: `backups\userdb-pre-secret-migration-20261206-165351.dump`
- Tamanho: 12.958 bytes.
- Formato: PostgreSQL Custom (`PGDMP`).
- SHA-256: `60E35F660CFDB77FB26988C11416BBE69656BBCE46588AA44CF9878AD0B78BE9`.

A listagem do arquivo através de `pg_restore --list` confirmou 21 entradas no TOC, incluindo as tabelas `users` e `flyway_schema_history`, os respectivos dados, a sequência `users_id_seq`, constraints e índices.

## 14.3. Preparação do ambiente de teste

Foi confirmada a existência do backup dentro do container PostgreSQL e verificado que a base de teste ainda não existia.

Foi criada uma base de dados isolada:

`userdb_restore_test_20261206`

Comando utilizado:

`docker exec userdb-postgres createdb -U postgres -O postgres userdb_restore_test_20261206`

A criação terminou com código de saída 0.

A base original `userdb` foi mantida intacta.

## 14.4. Restauração do backup

A restauração foi executada na base temporária:

`docker exec userdb-postgres pg_restore --exit-on-error --verbose --no-owner --no-acl -U postgres -d userdb_restore_test_20261206 /tmp/userdb-pre-secret-migration-20261206-165351.dump`

O comando terminou com código de saída 0.

Foram restaurados sem erros:

- Tabela `flyway_schema_history`.
- Tabela `users`.
- Dados das duas tabelas.
- Sequência `users_id_seq` e respectiva associação.
- Valores por defeito.
- Constraints de chave primária e unicidade.
- Índice do histórico Flyway.

As opções `--no-owner` e `--no-acl` foram utilizadas para excluir a restauração dos proprietários e das permissões originais. Por conseguinte, este teste valida a estrutura e os dados, não a recuperação integral das permissões e propriedades originais.

## 14.5. Comparação dos dados recuperados

Foram executadas consultas SQL de contagem nas duas bases de dados.

Resultados da base original `userdb`:

| Tabela | Registos |
|---|---:|
| users | 95 |
| flyway_schema_history | 3 |

Resultados da base restaurada `userdb_restore_test_20261206`:

| Tabela | Registos |
|---|---:|
| users | 95 |
| flyway_schema_history | 3 |

As contagens coincidiram integralmente.

## 14.6. Validação do histórico Flyway

A consulta ao histórico Flyway da base restaurada confirmou:

| Versão | Descrição | Estado |
|---|---|---|
| V1 | create users table | success |
| V2 | add password to users | success |
| V3 | add role to users | success |

As três migrações estavam presentes e apresentavam `success = true`.

## 14.7. Resultado e conclusão

O teste demonstrou que:

- O backup local foi criado e identificado por SHA-256.
- O arquivo PostgreSQL foi reconhecido pelo `pg_restore`.
- A restauração numa base de dados isolada terminou sem erros.
- As tabelas e os respectivos dados foram recuperados.
- As contagens de registos coincidiram com as da base original.
- O histórico das três migrações Flyway foi recuperado correctamente.
- A base de dados original não foi modificada pelo teste.

O backup foi considerado recuperável relativamente à estrutura e aos dados testados.

O teste não valida a recuperação de ACLs, proprietários, credenciais externas, configuração dos containers ou funcionamento da aplicação após uma recuperação completa.

No final desta etapa, a base temporária `userdb_restore_test_20261206` e a cópia do backup em `/tmp` permanecem disponíveis no container. A sua limpeza será realizada numa etapa posterior, após preservação dos resultados.

O ficheiro de backup local deverá ser mantido como cópia de recuperação.

## 14.8. Actualização da documentação PostgreSQL

Em 07/12/2026 foi actualizado o documento `docs/database/postgresql-flyway.md`, consolidando a documentação de backup e recuperação PostgreSQL.

A secção 10 foi reorganizada e ampliada para documentar:

- Identificação e características do backup `userdb-pre-secret-migration-20261206-165351.dump`.
- Formato, tamanho e hash SHA-256 do ficheiro.
- Inspecção do arquivo com `pg_restore --list`.
- Teste de restauração na base temporária `userdb_restore_test_20261206`.
- Comparação das contagens das tabelas `users` e `flyway_schema_history`.
- Verificação do histórico das migrações Flyway V1, V2 e V3.
- Limitações do teste e procedimento geral de recuperação.

A actualização foi preparada num ficheiro candidato e validada antes da substituição do documento original.

As verificações confirmaram que:

- As secções 1 a 9 permaneceram idênticas ao documento anterior.
- As secções 11 a 13 permaneceram idênticas ao documento anterior.
- A nova secção 10 contém as subseções 10.1 a 10.4.
- O documento definitivo corresponde exactamente ao candidato validado.

SHA-256 do documento actualizado:

`6D7CB6C791E4E38F40E13834514869F80CB8B9011778271E2F87763CA0AF44E7`

O backup anterior à actualização foi preservado em:

`backups/postgresql-flyway-pre-backup-recovery-20261207.md`

A base de dados temporária de restauração e a cópia do backup em `/tmp` no container PostgreSQL permanecem disponíveis. A limpeza não foi executada nesta etapa.

## 14.9. Limpeza dos recursos temporários do teste de restauração

Em 07/12/2026 foi realizada a limpeza dos recursos temporários utilizados no teste de restauração PostgreSQL.

Foram executadas as seguintes operações:

1. Remoção da base temporária userdb_restore_test_20261206 através de dropdb.
2. Remoção da cópia temporária /tmp/userdb-pre-secret-migration-20261206-165351.dump do container userdb-postgres.

As verificações posteriores confirmaram:

- A consulta PostgreSQL não devolveu a base temporária.
- A verificação do ficheiro em /tmp devolveu REMOVIDO.
- O backup local backups/userdb-pre-secret-migration-20261206-165351.dump permanece preservado.
- O SHA-256 do backup local continua a ser 60E35F660CFDB77FB26988C11416BBE69656BBCE46588AA44CF9878AD0B78BE9.

A base original userdb, o container PostgreSQL e o volume persistente não foram alvo da limpeza.

Antes desta actualização foi criado o backup backups/project-execution-log-pre-cleanup-20261207.md.
SHA-256 do diário antes da actualização: B04E5D47FBFC773D293A0A4F979676ADB1886E7FB6AE34E8C86DC440FC8E249F.
