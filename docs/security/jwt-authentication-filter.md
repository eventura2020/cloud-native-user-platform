# Segurança da aplicação — Filtro de autenticação JWT

## 1. Objetivo e âmbito

Este documento explica detalhadamente o funcionamento do filtro de autenticação JWT implementado na aplicação Cloud Native User Platform.

O componente principal é `JwtAuthenticationFilter`, responsável por analisar os pedidos HTTP que apresentam um token JWT, solicitar a validação desse token, identificar o utilizador correspondente na base de dados e estabelecer a identidade autenticada no contexto de segurança do Spring.

A documentação também explica a colaboração entre cinco componentes:

- `JwtAuthenticationFilter`: processa o token recebido no pedido HTTP.
- `JwtService`: gera, analisa e valida tokens JWT.
- `UserRepository`: consulta os dados dos utilizadores.
- `User`: representa a entidade persistida na tabela `users`.
- `SecurityConfig`: configura a cadeia de filtros e as regras de autorização.

O objetivo é compreender o código, o fluxo de autenticação, as decisões arquiteturais e os limites da implementação.

## 2. Localização dos componentes

| Componente | Ficheiro |
|---|---|
| Filtro JWT | `user-service/src/main/java/com/eventura/userservice/config/JwtAuthenticationFilter.java` |
| Serviço JWT | `user-service/src/main/java/com/eventura/userservice/service/JwtService.java` |
| Repositório | `user-service/src/main/java/com/eventura/userservice/repository/UserRepository.java` |
| Entidade | `user-service/src/main/java/com/eventura/userservice/model/User.java` |
| Configuração de segurança | `user-service/src/main/java/com/eventura/userservice/config/SecurityConfig.java` |

## 3. Código implementado

### 3.1. JwtAuthenticationFilter.java

Código analisado:

```java
package com.eventura.userservice.config;

import com.eventura.userservice.model.User;
import com.eventura.userservice.repository.UserRepository;
import com.eventura.userservice.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);

        try {
            if (!jwtService.isTokenValid(token)) {
                SecurityContextHolder.clearContext();
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Token JWT invalido ou expirado");
                return;
            }

            String email = jwtService.extractEmail(token);
            Optional<User> optionalUser = userRepository.findByEmail(email);

            if (optionalUser.isEmpty()) {
                SecurityContextHolder.clearContext();
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Utilizador nao encontrado");
                return;
            }

            User user = optionalUser.get();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            user.getEmail(),
                            null,
                            List.of(new SimpleGrantedAuthority(user.getRole())));

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request));

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (JwtException | IllegalArgumentException exception) {
            SecurityContextHolder.clearContext();
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Token JWT invalido ou expirado");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
```
### 4. Responsabilidade de OncePerRequestFilter
A classe herda de OncePerRequestFilter, uma classe abstrata disponibilizada pelo Spring Web.

Esta classe fornece uma estrutura para implementar filtros que, no fluxo normal de processamento, devem ser executados uma vez por pedido HTTP.

O método implementado pela aplicação é:

doFilterInternal()

Este método recebe três elementos fundamentais:
- HttpServletRequest: representa o pedido HTTP recebido.
- HttpServletResponse: representa a resposta HTTP.
- FilterChain: permite continuar a execução da cadeia de filtros.
O filtro JWT participa no processamento dos pedidos HTTP e integra a autenticação baseada em tokens com o mecanismo de segurança do Spring.

A expressão uma vez por pedido deve ser entendida no contexto normal de execução. Os diferentes tipos de dispatch do Servlet, como async e error dispatch, podem ter regras próprias de execução dos filtros.
### 5. Injeção de dependências
A classe declara duas dependências:
private final JwtService jwtService;
private final UserRepository userRepository;

5.1. JwtService
O JwtService disponibiliza as operações necessárias para trabalhar com tokens JWT.

Neste filtro são utilizadas duas operações:
- isTokenValid(token): verifica a validade do token.
- extractEmail(token): extrai o endereço de email do subject do token.
O filtro não implementa diretamente a lógica criptográfica de validação. Essa responsabilidade está centralizada no serviço.
5.2. UserRepository
O UserRepository permite consultar o utilizador correspondente ao email extraído do token.

A pesquisa é realizada através de:

userRepository.findByEmail(email)

A utilização do repositório permite recuperar os dados atuais do utilizador, incluindo a sua role.
5.3. Construtor
public JwtAuthenticationFilter(
        JwtService jwtService,
        UserRepository userRepository) {
    this.jwtService = jwtService;
    this.userRepository = userRepository;
}

O construtor recebe as duas dependências e atribui-as aos campos da classe.

Este mecanismo permite que o filtro utilize componentes geridos pelo contexto Spring, sem criar manualmente novas instâncias de JwtService ou UserRepository.

Na configuração atual, o filtro é disponibilizado como Bean através do método jwtAuthenticationFilter() da classe SecurityConfig.
### 6. Leitura do cabeçalho Authorization
O primeiro passo do processamento consiste em obter o cabeçalho HTTP:
String authorizationHeader = request.getHeader("Authorization");

O cabeçalho Authorization é utilizado para transmitir as credenciais de autenticação no pedido HTTP.

Para autenticação com Bearer Token, o formato esperado é:
Authorization: Bearer <token-JWT>

A palavra Bearer identifica o esquema de autenticação utilizado. O valor seguinte corresponde ao token que o cliente apresenta para demonstrar a sua identidade.

O token deve ser transmitido através de HTTPS para proteger a comunicação entre o cliente e o serviço.
### 7. Verificação do esquema Bearer
O filtro verifica se o cabeçalho existe e se começa com o prefixo Bearer :
if (authorizationHeader == null
        || !authorizationHeader.startsWith("Bearer ")) {
    filterChain.doFilter(request, response);
    return;
}

Existem duas situações possíveis.
7.1. Cabeçalho ausente
Se o pedido não possuir o cabeçalho Authorization, o filtro não tenta autenticar o utilizador.
7.2. Esquema diferente de Bearer
Se o cabeçalho existir, mas utilizar outro esquema de autenticação, o filtro também não tenta processar o valor.

Nos dois casos, chama filterChain.doFilter() para permitir que o pedido continue pela cadeia de filtros.

Isto não significa que o pedido esteja autenticado ou que tenha autorização para aceder ao endpoint.

As regras definidas em SecurityConfig continuam a ser aplicadas. Um pedido sem autenticação pode ser recusado posteriormente pelo Spring Security.

A comparação com startsWith("Bearer ") é sensível a maiúsculas e minúsculas. Assim, o código espera especificamente o prefixo Bearer .
### 8. Extração do token
Quando o cabeçalho contém o esquema esperado, o filtro executa:
String token = authorizationHeader.substring(7);

O prefixo Bearer  contém sete caracteres:
- B
- e
- a
- r
- e
- r
- espaço
O método substring(7) obtém a parte do cabeçalho que começa depois desses sete caracteres.

O resultado é o token JWT que será submetido à validação.
### 9. Validação do token JWT
O filtro chama:
if (!jwtService.isTokenValid(token)) {
    SecurityContextHolder.clearContext();
    response.sendError(
            HttpServletResponse.SC_UNAUTHORIZED,
            "Token JWT invalido ou expirado");
    return;
}

A responsabilidade da validação pertence ao JwtService.

Na implementação analisada, a validação inclui:
- Verificação criptográfica da assinatura.
- Verificação de que o subject existe e não está vazio.
- Verificação de que a data de expiração existe.
- Verificação de que o token ainda não expirou.
O serviço utiliza a chave secreta configurada para verificar a assinatura do token.

Um token que não possa ser validado não deve ser utilizado para estabelecer uma identidade autenticada.
9.1. Limpeza do contexto de segurança
SecurityContextHolder.clearContext() remove o contexto de segurança associado à execução atual.

Esta operação evita manter uma identidade de autenticação que não deve ser considerada válida naquele processamento.
9.2. Resposta HTTP 401
A constante:

HttpServletResponse.SC_UNAUTHORIZED

corresponde ao código HTTP 401 Unauthorized.

O filtro envia uma resposta de erro e termina o processamento através de return.

Assim, o pedido não continua para os componentes seguintes da cadeia de filtros.
### 10. Extração da identidade do utilizador
Depois de validar o token, o filtro executa:
String email = jwtService.extractEmail(token);

O JwtService obtém o subject do JWT.

Na implementação atual, o subject corresponde ao email do utilizador.

O subject é uma claim standard do JWT e representa a identidade principal associada ao token.

É importante distinguir:
- Validar a assinatura: verificar se o token foi assinado com a chave esperada e não foi alterado.
- Extrair o subject: obter a identidade declarada no token.
- Consultar a base de dados: verificar se existe atualmente um utilizador associado a essa identidade.
Estas operações desempenham funções diferentes no processo de autenticação.
### 11. Pesquisa do utilizador na base de dados
O filtro utiliza:
Optional<User> optionalUser = userRepository.findByEmail(email);

O repositório analisado declara:
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    long countByRole(String role);

    @Modifying
    @Query("UPDATE User u SET u.role = :role WHERE u.id = :id")
    int updateRoleById(
            @Param("id") Long id,
            @Param("role") String role
    );
}

11.1. JpaRepository
JpaRepository<User, Long> disponibiliza operações de persistência para a entidade User.

O primeiro parâmetro identifica a entidade gerida pelo repositório.

O segundo identifica o tipo da chave primária.

Entre as operações herdadas encontram-se:
- save();
- findById();
- findAll();
- deleteById();
- count().
11.2. Consulta derivada findByEmail
O Spring Data JPA interpreta o nome findByEmail e cria automaticamente uma consulta baseada na propriedade email da entidade.

Conceptualmente, a consulta corresponde a:
SELECT *
FROM users
WHERE email = ?;

A implementação SQL efetiva é gerada pelo mecanismo de persistência.
11.3. Utilização de Optional
O tipo Optional<User> permite representar dois resultados:
- Um utilizador foi encontrado.
- Não existe utilizador correspondente ao email.
Isto permite ao filtro tratar explicitamente a ausência do utilizador sem depender de um resultado nulo.
11.4. Outros métodos do repositório
O método countByRole(String role) permite contar os utilizadores que possuem determinada role.

O método updateRoleById() executa uma atualização JPQL:
@Modifying
@Query("UPDATE User u SET u.role = :role WHERE u.id = :id")

- @Query define explicitamente a consulta.
- @Modifying indica que a consulta altera dados.
- @Param associa os parâmetros Java aos parâmetros da consulta.
- O valor int representa o número de registos afetados.
As consultas de atualização com @Modifying devem ser executadas dentro de uma transação adequada. Também é necessário considerar a sincronização do contexto de persistência quando se utilizam atualizações diretas.
### 12. Tratamento de utilizador inexistente
O código verifica:
if (optionalUser.isEmpty()) {
    SecurityContextHolder.clearContext();
    response.sendError(
            HttpServletResponse.SC_UNAUTHORIZED,
            "Utilizador nao encontrado");
    return;
}

Mesmo que um token possua uma assinatura válida, a aplicação exige que exista um utilizador correspondente na base de dados.

Se a consulta não encontrar o utilizador:
1. O contexto de segurança é limpo.
2. A aplicação envia HTTP 401.
3. O processamento do pedido é interrompido.
Esta decisão evita estabelecer uma identidade autenticada com base apenas na existência de um token válido.

O comportamento também permite que um utilizador removido da base de dados deixe de ser reconhecido por pedidos posteriores, mesmo que o token ainda não tenha atingido a sua expiração.
### 13. Recuperação do utilizador
Quando o utilizador existe, o filtro executa:
User user = optionalUser.get();

A partir deste momento, dispõe do objeto User recuperado da base de dados.

A entidade analisada contém os seguintes atributos:
- id;
- name;
- email;
- password;
- role.
A role é particularmente importante para o processo de autorização.

Na implementação analisada, a role é obtida do registo atual da base de dados, e não diretamente de uma claim de role do JWT.
### 14. Criação da autenticação Spring Security
O filtro constrói o objeto de autenticação:
UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority(user.getRole())));

Este é um componente central da integração com o Spring Security.

O construtor utilizado recebe três argumentos:
1. Principal.
2. Credentials.
3. Authorities.
14.1. Principal
user.getEmail()

O principal representa a identidade do utilizador autenticado.

Neste projeto, é utilizado o endereço de email.
14.2. Credentials
null

As credenciais são definidas como null.

O filtro não necessita de transportar a palavra-passe original do utilizador para estabelecer a autenticação baseada no JWT.

A prova de autenticação utilizada neste fluxo é o token validado.
14.3. Authorities
List.of(new SimpleGrantedAuthority(user.getRole()))

As authorities representam as permissões ou autoridades atribuídas à identidade autenticada.

O filtro cria uma SimpleGrantedAuthority com a role recuperada da base de dados.

Por exemplo:
- ROLE_ADMIN
- ROLE_USER
A aplicação utiliza estas authorities posteriormente nas regras de autorização do Spring Security.
### 15. Diferença entre Role e Authority
No Spring Security, uma authority representa uma autoridade associada a uma identidade autenticada.

Uma role é normalmente representada por uma authority com uma convenção de nomenclatura.

Por exemplo:

ROLE_ADMIN

Na configuração:
.requestMatchers("/api/admin/**").hasRole("ADMIN")

O método hasRole("ADMIN") utiliza a convenção do prefixo ROLE_.

Por isso, a autoridade ROLE_ADMIN corresponde à regra hasRole("ADMIN").

É importante manter a consistência entre os valores guardados na base de dados e as regras de autorização.
### 16. Associação dos detalhes do pedido
Depois de criar o objeto de autenticação, o filtro executa:
authentication.setDetails(
        new WebAuthenticationDetailsSource()
                .buildDetails(request));

Este código associa detalhes do pedido HTTP ao objeto de autenticação.

A implementação padrão do Spring Security pode incluir informação como:
- Endereço IP remoto.
- Identificador da sessão HTTP, quando aplicável.
Estes detalhes complementam a informação de autenticação, mas não substituem a identidade ou as authorities.
### 17. Estabelecimento do SecurityContext
O passo seguinte é:
SecurityContextHolder.getContext()
        .setAuthentication(authentication);

O SecurityContextHolder disponibiliza o contexto de segurança utilizado pelo Spring Security.

Ao colocar o objeto Authentication nesse contexto, o filtro informa o mecanismo de segurança de que o pedido possui uma identidade autenticada.

A partir desse momento, os componentes seguintes da cadeia podem consultar a identidade e as authorities associadas ao pedido.

É importante distinguir três estados:
1. O token foi recebido.
2. O token foi validado e o utilizador foi recuperado.
3. O objeto Authentication foi colocado no SecurityContext.
É no terceiro passo que o filtro estabelece efetivamente o contexto de autenticação.
### 18. Tratamento de exceções
O filtro utiliza:
catch (JwtException | IllegalArgumentException exception) {
    SecurityContextHolder.clearContext();
    response.sendError(
            HttpServletResponse.SC_UNAUTHORIZED,
            "Token JWT invalido ou expirado");
    return;
}

São capturadas duas categorias de exceções.
18.1. JwtException
Representa exceções relacionadas com operações JWT.

Podem incluir problemas de parsing, assinatura ou validade do token.
18.2. IllegalArgumentException
Representa argumentos inválidos fornecidos às operações executadas.
18.3. Comportamento perante a exceção
Quando uma destas exceções ocorre:
1. O contexto de segurança é limpo.
2. É enviada uma resposta HTTP 401.
3. O processamento do pedido é interrompido.
O código não regista o detalhe da exceção nesta classe.

A resposta enviada ao cliente também não expõe diretamente a mensagem técnica da exceção capturada.
### 19. Continuação da cadeia de filtros
No final do método, quando não ocorreu nenhuma condição de interrupção, é executado:
filterChain.doFilter(request, response);

Esta chamada permite que o pedido continue a ser processado pelos filtros seguintes.

Quando o token foi validado e o utilizador foi recuperado, o contexto de segurança já contém a identidade autenticada.

Quando não existe um cabeçalho Bearer, o pedido também continua, mas sem que este filtro estabeleça uma autenticação.

A decisão final de permitir ou recusar o acesso depende das regras de autorização configuradas no Spring Security.
### 20. Integração com SecurityConfig
A classe SecurityConfig define o filtro como Bean:
@Bean
public JwtAuthenticationFilter jwtAuthenticationFilter(
        JwtService jwtService,
        UserRepository userRepository) {
    return new JwtAuthenticationFilter(jwtService, userRepository);
}

Este método permite ao contexto Spring criar o filtro e fornecer-lhe as dependências necessárias.

A cadeia de segurança inclui o filtro através de:
.addFilterBefore(
        jwtAuthenticationFilter,
        UsernamePasswordAuthenticationFilter.class);

Isto posiciona o filtro JWT antes do UsernamePasswordAuthenticationFilter.

A posição permite ao filtro processar a autenticação JWT antes da execução do filtro de autenticação por username e password.

A classe SecurityConfig também estabelece as regras de autorização:
.authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/auth/**", "/error",
                "/actuator/health", "/actuator/health/**").permitAll()
        .requestMatchers("/api/admin/**").hasRole("ADMIN")
        .anyRequest().authenticated())

Estas regras determinam quais os endpoints públicos, quais exigem uma role administrativa e quais exigem autenticação.

A existência de um filtro JWT não substitui as regras de autorização.
### 21. Fluxo completo de autenticação
O fluxo normal de um pedido autenticado pode ser representado da seguinte forma:
CLIENTE
   |
   | Pedido HTTP
   | Authorization: Bearer <JWT>
   v
JWT AUTHENTICATION FILTER
   |
   | Lê o cabeçalho Authorization
   v
VERIFICAÇÃO DO PREFIXO BEARER
   |
   v
EXTRAÇÃO DO TOKEN
   |
   v
JWT SERVICE
   |
   | Verifica assinatura e validade
   v
EXTRAÇÃO DO SUBJECT
   |
   | Email
   v
USER REPOSITORY
   |
   | findByEmail(email)
   v
BASE DE DADOS
   |
   | Devolve o utilizador
   v
RECUPERAÇÃO DA ROLE
   |
   v
CRIAÇÃO DO AUTHENTICATION
   |
   v
SECURITY CONTEXT HOLDER
   |
   v
CONTINUAÇÃO DA CADEIA DE FILTROS
   |
   v
REGRAS DE AUTORIZAÇÃO
   |
   v
ENDPOINT DA APLICAÇÃO

### 22. Comportamentos e respostas HTTP
Situação    Comportamento do filtro
Cabeçalho Authorization ausente    Continua a cadeia sem estabelecer autenticação.
Esquema diferente de Bearer    Continua a cadeia sem estabelecer autenticação.
Token inválido ou expirado    Limpa o contexto e envia HTTP 401.
Token válido, mas utilizador inexistente    Limpa o contexto e envia HTTP 401.
Token válido e utilizador encontrado    Estabelece Authentication e continua a cadeia.
Exceção JwtException    Limpa o contexto e envia HTTP 401.
Exceção IllegalArgumentException    Limpa o contexto e envia HTTP 401.


A resposta final de um pedido sem token depende das regras de segurança e do endpoint solicitado.

Por exemplo, um endpoint público pode permitir o acesso sem autenticação. Um endpoint protegido exigirá uma identidade autenticada.
### 23. Decisão arquitetural: consultar a role na base de dados
Uma decisão importante desta implementação é recuperar o utilizador através do email e obter a sua role atual da base de dados.

Esta abordagem tem vantagens:
- A role utilizada na autorização corresponde ao valor atual persistido.
- Uma alteração de role pode ser considerada nos pedidos seguintes.
- A aplicação não depende exclusivamente de uma role incorporada num token emitido anteriormente.
- Um utilizador removido da base de dados deixa de poder ser autenticado através deste fluxo.
Existe também um custo operacional: cada pedido que contém um token Bearer válido pode originar uma consulta à base de dados.

Este comportamento deve ser considerado na avaliação de desempenho e capacidade da aplicação.
### 24. Limitações e pontos de melhoria
A implementação cumpre a função de estabelecer autenticação através de JWT, mas existem aspetos que podem ser avaliados em evoluções futuras.
24.1. Consulta à base de dados por pedido
A pesquisa por email ocorre em cada pedido que contém um token Bearer.

Em ambientes com grande volume de tráfego, esta consulta pode representar um custo adicional.

Qualquer estratégia de cache deve considerar cuidadosamente a revogação, a atualização de roles e a consistência dos dados.
24.2. Estado da conta
A entidade User.java analisada contém os campos id, name, email, password e role.

Não foram identificados campos como enabled, active ou accountLocked.

Consequentemente, o filtro atualmente analisado não verifica explicitamente se a conta está desativada ou bloqueada.

Se estes requisitos forem introduzidos, será necessário implementar a respetiva validação.
24.3. Sensibilidade do prefixo Bearer
A utilização de startsWith("Bearer ") exige a grafia exata do prefixo.

Uma eventual alteração deve manter um tratamento consistente do esquema de autenticação e dos valores inválidos.
24.4. Tratamento de exceções
O filtro devolve HTTP 401 para as exceções capturadas.

É importante que falhas de infraestrutura, como indisponibilidade da base de dados, não sejam confundidas com credenciais inválidas.

As exceções de persistência não estão explicitamente tratadas neste bloco e devem ser avaliadas no tratamento global de erros.
24.5. Revogação de tokens
O filtro valida a assinatura e a expiração, e confirma a existência do utilizador.

Não existe neste código uma lista de revogação de tokens nem um mecanismo explícito de invalidação individual de tokens ainda válidos.
### 25. Segurança e boas práticas
A implementação deve ser considerada em conjunto com as restantes medidas de segurança do projeto:
- Utilizar HTTPS para proteger tokens durante o transporte.
- Manter a chave JWT fora do código-fonte.
- Utilizar segredos geridos de forma segura.
- Não registar tokens completos nos logs.
- Definir uma duração de validade adequada para os tokens.
- Proteger os endpoints através de regras explícitas de autorização.
- Manter as roles consistentes entre a base de dados e o Spring Security.
- Evitar expor detalhes internos de exceções aos clientes.
- Monitorizar falhas de autenticação sem divulgar credenciais.
- Avaliar mecanismos de revogação se os requisitos de segurança o exigirem.
### 26. Relação entre os componentes de segurança
Componente    Responsabilidade
JwtService    Geração, parsing, extração de claims e validação de tokens JWT.
JwtAuthenticationFilter    Processamento do Bearer Token e estabelecimento do contexto de autenticação.
UserRepository    Consulta e operações de persistência sobre os utilizadores.
User    Representação da identidade e dos atributos do utilizador.
SecurityConfig    Configuração da cadeia de filtros e das regras de autorização.
PasswordConfig    Disponibilização do mecanismo BCrypt através de PasswordEncoder.


A separação de responsabilidades torna a implementação mais organizada e facilita a manutenção.

O serviço JWT não precisa de conhecer as regras de autorização dos endpoints.

O filtro não precisa de implementar a criptografia do token.

O repositório não precisa de conhecer o protocolo HTTP.

A configuração de segurança coordena estes componentes e define as políticas de acesso.
### 27. Conceitos fundamentais para estudo DevOps e segurança
Esta implementação permite estudar vários conceitos relevantes:
- Autenticação baseada em tokens.
- JSON Web Token (JWT).
- Bearer Authentication.
- Spring Security Filter Chain.
- OncePerRequestFilter.
- Injeção de dependências.
- Spring Data JPA.
- Consultas derivadas.
- Optional.
- Authorities e roles.
- SecurityContextHolder.
- Respostas HTTP 401.
- Separação de responsabilidades.
- Gestão de identidade e autorização.
Estes conceitos são relevantes para compreender como uma aplicação Spring Boot protege endpoints e integra mecanismos de autenticação com uma base de dados.
### 28. Conclusão
JwtAuthenticationFilter constitui a ligação entre o token JWT apresentado pelo cliente e o contexto de segurança utilizado pelo Spring Security.

O filtro recebe o pedido HTTP, identifica o esquema Bearer, extrai o token, solicita a sua validação ao JwtService, recupera o utilizador através do UserRepository e constrói um objeto Authentication com a identidade e a role atual do utilizador.

Depois de estabelecer esse objeto no SecurityContextHolder, permite que o pedido continue pela cadeia de filtros.

A autorização efetiva é posteriormente determinada pelas regras configuradas em SecurityConfig.

A implementação demonstra uma separação entre validação criptográfica, recuperação de identidade, estabelecimento de autenticação e autorização.

A análise dos processos de registo, login e alteração de roles deverá complementar esta documentação, permitindo compreender o ciclo completo de gestão de identidade da aplicação.
