# Spring Boot User Service

**Projeto:** Cloud Native User Platform
**Componente:** user-service
**Framework:** Spring Boot 3.5.16
**Linguagem:** Java 21
**Persistência:** Spring Data JPA / Hibernate
**Base de dados:** PostgreSQL
**Última atualização:** 26 de novembro de 2026

---

## 1. Objetivo e âmbito

O `user-service` é o serviço responsável pela gestão de utilizadores da plataforma Cloud Native User Platform.

A aplicação disponibiliza uma API REST para:

- Registo de utilizadores.
- Autenticação através de credenciais.
- Emissão de tokens JWT.
- Consulta de utilizadores.
- Criação, atualização e eliminação de utilizadores.
- Gestão administrativa de roles.
- Exposição de endpoints de saúde para integração com Kubernetes.

O serviço foi desenvolvido como componente de uma plataforma de estudo e demonstração de práticas DevOps e Cloud Native.

A implementação permite demonstrar a integração entre aplicação Java, persistência relacional, autenticação, autorização, containerização e orquestração.

## 2. Tecnologias e dependências

A configuração Maven (`pom.xml`) identifica as seguintes tecnologias:

| Tecnologia | Finalidade |
|---|---|
| Java 21 | Linguagem e plataforma de execução |
| Spring Boot 3.5.16 | Framework principal |
| Spring Web | Exposição de endpoints REST |
| Spring Data JPA | Persistência e acesso a dados |
| Hibernate | Implementação ORM |
| Spring Security | Autenticação e proteção de endpoints |
| Spring Validation | Validação de dados de entrada |
| Spring Boot Actuator | Endpoints operacionais e de saúde |
| PostgreSQL Driver | Conectividade com PostgreSQL |
| Flyway Core | Gestão de migrações |
| Flyway Database PostgreSQL | Suporte de migrações PostgreSQL |
| JJWT 0.12.6 | Criação e processamento de JWT |
| Lombok | Processamento de anotações em compilação |
| Spring Boot Test | Infraestrutura de testes |
| Spring Security Test | Testes relacionados com segurança |

O projeto utiliza Maven como ferramenta de gestão de dependências e construção.

O plugin `spring-boot-maven-plugin` permite empacotar a aplicação num artefacto executável.

## 3. Estrutura da aplicação

O código principal está organizado no pacote:

`com.eventura.userservice`

A estrutura segue uma separação de responsabilidades por camadas.

```text
user-service/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/eventura/userservice/
    │   │   ├── UserServiceApplication.java
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── exception/
    │   │   ├── model/
    │   │   ├── repository/
    │   │   └── service/
    │   └── resources/
    │       ├── application.properties
    │       ├── application-docker.properties
    │       └── db/migration/
    └── test/
        └── java/com/eventura/userservice/

```

3.1. Classe principal
Ficheiro:

UserServiceApplication.java

A classe utiliza @SpringBootApplication e inicia o contexto Spring através de SpringApplication.run().

A configuração exclui explicitamente UserDetailsServiceAutoConfiguration.

Esta exclusão evita que o Spring Boot configure automaticamente o serviço de utilizadores temporário com password gerada, uma vez que a aplicação possui o seu próprio mecanismo de autenticação.
3.2. Controllers
Os controllers recebem pedidos HTTP, validam os dados de entrada através das anotações aplicáveis e encaminham a operação para os serviços.
Controller    Prefixo    Responsabilidade
AuthController    /api/auth    Registo e autenticação
UserController    /api/users    Operações CRUD de utilizadores
AdminController    /api/admin    Operações administrativas


Os controllers utilizam ResponseEntity para controlar os códigos HTTP e os corpos das respostas.
3.3. Services
A camada de serviços concentra as regras de negócio.
Serviço    Responsabilidade
AuthService    Registo, verificação de credenciais e emissão de JWT
UserService    Consulta e operações CRUD
AdminService    Alteração controlada das roles
JwtService    Operações relacionadas com tokens JWT


A separação entre controllers e serviços reduz o acoplamento entre a interface HTTP e as regras de negócio.
3.4. Repository
UserRepository estende JpaRepository<User, Long>.

Disponibiliza operações de persistência e consultas, incluindo:
- Pesquisa por endereço de email.
- Contagem de utilizadores por role.
- Atualização da role de um utilizador através de uma consulta JPQL.
A utilização de Spring Data JPA reduz a necessidade de implementar manualmente operações CRUD comuns.
3.5. Model
A entidade User representa a tabela users.

Os atributos identificados na implementação são:
- id
- name
- email
- password
- role
A entidade utiliza @Entity e @Table(name = "users").

O identificador é gerado através de GenerationType.IDENTITY.

O email é obrigatório e possui uma restrição de unicidade. O campo password armazena o hash da palavra-passe, e não deve ser utilizado para devolver credenciais ao cliente.

A role inicial é ROLE_USER.
3.6. DTOs
Os Data Transfer Objects separam os dados recebidos e devolvidos pela API da entidade persistida.

A implementação inclui:
DTO    Finalidade
RegisterRequestDTO    Dados de registo
LoginRequestDTO    Credenciais de autenticação
AuthResponseDTO    Resultado da autenticação e token
UserRequestDTO    Dados para operações sobre utilizadores
UserResponseDTO    Dados de utilizador devolvidos pela API
ChangeRoleRequestDTO    Pedido de alteração de role


Esta separação evita expor diretamente a entidade JPA nos contratos HTTP.
4. API REST
Os endpoints abaixo foram identificados nos controllers da aplicação.
4.1. Autenticação
Prefixo: /api/auth
Método    Endpoint    Operação    Resposta de sucesso
POST    /api/auth/register    Registar utilizador    201 Created
POST    /api/auth/login    Autenticar utilizador    200 OK


O endpoint de registo recebe um RegisterRequestDTO, executa validação com @Valid e encaminha o pedido para AuthService.

O serviço normaliza o email, verifica se já existe, cria o utilizador e codifica a palavra-passe através do PasswordEncoder.

O endpoint de login verifica o email e a palavra-passe. Quando as credenciais são válidas, solicita ao JwtService a geração de um token.
4.2. Gestão de utilizadores
Prefixo: /api/users
Método    Endpoint    Operação    Resposta de sucesso
GET    /api/users    Listar utilizadores    200 OK
GET    /api/users/{id}    Consultar utilizador    200 OK
POST    /api/users    Criar utilizador    201 Created
PUT    /api/users/{id}    Atualizar utilizador    200 OK
DELETE    /api/users/{id}    Eliminar utilizador    204 No Content


As operações são encaminhadas para UserService.

O serviço verifica a existência do utilizador e a unicidade do email nas operações aplicáveis.

As respostas utilizam UserResponseDTO, evitando devolver diretamente a entidade persistida.
4.3. Operações administrativas
Prefixo: /api/admin
Método    Endpoint    Operação
GET    /api/admin/test    Endpoint de teste de acesso administrativo
PUT    /api/admin/users/{userId}/role    Alterar a role de um utilizador


O endpoint de teste devolve a mensagem:

Acesso administrativo autorizado.

A alteração de roles é encaminhada para AdminService.

O serviço aceita apenas ROLE_USER e ROLE_ADMIN, verifica a identidade autenticada e protege contra a despromoção do próprio administrador e contra a despromoção do último administrador.

A proteção efetiva destes endpoints depende também das regras configuradas no Spring Security.
5. Fluxo de registo e autenticação
5.1. Registo
Fluxo lógico identificado no código:
1. O cliente envia os dados de registo.
2. O controller recebe o RegisterRequestDTO.
3. @Valid ativa a validação aplicável.
4. AuthService normaliza o email.
5. O serviço verifica se o email já existe.
6. É criada uma entidade User.
7. A palavra-passe é codificada com PasswordEncoder.
8. A entidade é persistida através de UserRepository.
9. É devolvido um UserResponseDTO.
O registo não devolve o hash da palavra-passe.
5.2. Login
1. O cliente envia email e palavra-passe.
2. O controller recebe LoginRequestDTO.
3. AuthService normaliza o email.
4. O utilizador é procurado na base de dados.
5. O hash armazenado é comparado com a palavra-passe recebida.
6. Em caso de sucesso, JwtService gera o token.
7. É devolvido AuthResponseDTO.
Quando o utilizador não existe ou a palavra-passe não corresponde, é lançada InvalidCredentialsException.
6. Validação e tratamento de erros
A aplicação utiliza Jakarta Validation e Spring Validation.

Os controllers aplicam @Valid aos DTOs recebidos.

O tratamento centralizado de exceções é implementado em:

GlobalExceptionHandler.java

A implementação inclui tratamento para erros de validação através de MethodArgumentNotValidException.

As respostas de validação são convertidas num mapa de campos e respetivas mensagens, permitindo devolver erros HTTP 400 de forma estruturada.

Existem também exceções específicas para situações como:
- Email duplicado.
- Credenciais inválidas.
- Utilizador não encontrado.
A centralização do tratamento de erros evita replicar a mesma lógica em todos os controllers.
7. Persistência e transações
A aplicação utiliza Spring Data JPA e Hibernate.

O mapeamento da entidade User é validado contra o esquema existente através de:

spring.jpa.hibernate.ddl-auto=validate

Esta opção é importante: o Hibernate valida a compatibilidade entre o modelo e a base de dados, mas não é responsável por criar ou alterar o esquema.

A evolução do esquema é delegada ao Flyway.

O serviço utiliza @Transactional em operações que necessitam de fronteiras transacionais, incluindo o registo e a alteração administrativa de roles.
8. Configuração da aplicação
Existem dois ficheiros principais de configuração.
8.1. application.properties
Representa a configuração de desenvolvimento local.

Define:
- Nome da aplicação.
- URL e utilizador da base de dados local.
- Validação JPA.
- Opções de visualização e formatação SQL.
- Ativação do Flyway.
- Localização das migrações.
A configuração atualmente contém credenciais de desenvolvimento diretamente no ficheiro.

Risco e recomendação: não versionar credenciais reais. Antes de disponibilizar publicamente o repositório, retirar esses valores do ficheiro e utilizar variáveis de ambiente ou um mecanismo de gestão de secrets.
8.2. application-docker.properties
Representa a configuração utilizada no ambiente Docker.

Define a ligação PostgreSQL através do hostname:

userdb-postgres

Utiliza a base de dados userdb e o utilizador de aplicação user_service_app.

A propriedade:

spring.config.import=optional:configtree:/run/secrets/

permite importar propriedades a partir de ficheiros montados no diretório de secrets.

Esta abordagem evita colocar a password da base de dados diretamente na configuração Docker da aplicação.

O perfil Docker também desativa Open Session in View através de:

spring.jpa.open-in-view=false
8.3. Actuator e health probes
A configuração Docker expõe o endpoint health do Spring Boot Actuator.

As propriedades permitem ativar os probes de saúde e impedir a exposição pública dos detalhes internos do estado da aplicação.

Esta configuração suporta a integração com as probes de liveness e readiness do Kubernetes.

A existência das propriedades não prova, isoladamente, que as probes estejam a funcionar no cluster; essa validação depende dos resultados operacionais do Kubernetes.
9. Construção e execução
A aplicação é construída através do Maven.

A partir do diretório user-service, os comandos habituais são:
.\mvnw.cmd clean test

Executa a limpeza, compilação e testes definidos no projeto.

Para empacotar a aplicação:
.\mvnw.cmd clean package

O artefacto executável é produzido no diretório target.

O Dockerfile utiliza o artefacto JAR para construir a imagem da aplicação.

Os resultados efetivos dos testes e da construção devem ser registados no documento de estratégia de testes e no diário cronológico, com base nos outputs realmente obtidos.
10. Segurança e responsabilidades
A aplicação integra Spring Security, JWT e BCrypt.

As responsabilidades estão distribuídas entre:
- SecurityConfig: configuração de segurança HTTP.
- JwtAuthenticationFilter: processamento da autenticação Bearer.
- JwtService: operações sobre tokens.
- PasswordConfig: configuração do encoder de passwords.
- AuthService: autenticação e registo.
- AdminService: regras administrativas.
O detalhe da implementação de JWT, BCrypt e autorização encontra-se nos documentos:
- ../security/jwt-bcrypt-authorization.md
- ../security/jwt-authentication-filter.md
Esta documentação evita duplicar a explicação aprofundada dos mecanismos de segurança.
11. Limitações e considerações operacionais
A aplicação está orientada para uma demonstração técnica e aprendizagem DevOps.

Devem ser consideradas as seguintes limitações:
1. A configuração local contém credenciais de desenvolvimento que devem ser externalizadas.
2. A configuração Docker depende da existência e montagem correta dos secrets.
3. A aplicação depende de PostgreSQL disponível e acessível.
4. A validação Hibernate não substitui as migrações Flyway.
5. Os endpoints administrativos dependem da correta configuração das regras de autorização.
6. Os health checks devem ser validados no ambiente Kubernetes.
7. A configuração demonstrativa não deve ser considerada automaticamente adequada a produção.
12. Documentação relacionada
- [Índice da documentação](../README.md)
- [Visão geral da arquitetura](../architecture/architecture-overview.md)
- [PostgreSQL e Flyway](../database/postgresql-flyway.md)
- [JWT, BCrypt e autorização](../security/jwt-bcrypt-authorization.md)
- [Filtro de autenticação JWT](../security/jwt-authentication-filter.md)
- [Estratégia de testes](../testing/testing-strategy.md)
- [Diário cronológico](../project-execution-log.md)
Estado: documentação técnica inicial consolidada a partir da implementação analisada.
Âmbito da validação: estrutura e código-fonte; não representa, por si só, uma nova execução de testes.
