# Cloud Native User Platform
## Visão Geral da Arquitetura

**Tipo de projeto:** Plataforma cloud-native para gestão de utilizadores
**Aplicação principal:** User Service
**Tecnologia principal:** Java 21 e Spring Boot 3.5.16
**Orquestração:** Kubernetes
**Base de dados:** PostgreSQL 16
**Data da documentação:** 26 de novembro de 2026

---

## 1. Objetivo do projeto

O Cloud Native User Platform é um projeto de implementação e estudo de práticas
Cloud Native e DevOps, tendo como componente principal um serviço REST de gestão
de utilizadores.

O projeto procura demonstrar a integração entre desenvolvimento de aplicações,
persistência de dados, segurança, containerização, orquestração, monitorização
e automação operacional.

Também constitui uma base técnica para uma futura Proof of Concept (PoC)
relacionada com a plataforma Yummy Catering.

Os objetivos técnicos incluem:

- Desenvolver uma aplicação REST com Spring Boot.
- Implementar registo, autenticação e gestão de utilizadores.
- Proteger os endpoints através de autenticação JWT e autorização por roles.
- Persistir dados em PostgreSQL.
- Gerir alterações ao esquema da base de dados com Flyway.
- Containerizar a aplicação com Docker.
- Executar e gerir a aplicação em Kubernetes.
- Implementar health checks e probes.
- Monitorizar recursos através do Metrics Server.
- Demonstrar escalabilidade horizontal através de Horizontal Pod Autoscaler.
- Manter documentação técnica e evidências de execução.

Este projeto tem finalidade de aprendizagem, validação técnica e demonstração.
A sua configuração atual não deve ser automaticamente considerada uma
arquitetura pronta para produção.

---

## 2. Visão geral da arquitetura

A solução está organizada em camadas funcionais.

```text
                  CLIENTES / CONSUMIDORES
                            |
                            | HTTP
                            v
                 +----------------------+
                 |     User Service     |
                 |                      |
                 |    Spring Boot       |
                 |       REST API       |
                 +----------------------+
                            |
             +--------------+--------------+
             |              |              |
             v              v              v
       Controllers       Security       Actuator
             |          JWT / Roles     Health Checks
             |
             v
          Services
             |
             v
         Repository
             |
             v
       PostgreSQL 16
```







A aplicação é executada num container Docker e, no ambiente Kubernetes,
é gerida por um Deployment.



```text
                    KUBERNETES CLUSTER
                    Namespace: user-platform

                +---------------------------+
                |       HPA                 |
                |  CPU target: 70%           |
                |  Min: 1 / Max: 3 replicas |
                +-------------+-------------+
                              |
                              v
                +---------------------------+
                |       Deployment          |
                |       user-service        |
                +-------------+-------------+
                              |
                    +---------+---------+
                    |                   |
                    v                   v
              +-----------+       +-----------+
              |   Pod     |       |   Pod     |
              | User      |       | User      |
              | Service   |       | Service   |
              +-----+-----+       +-----+-----+
                    |                   |
                    +---------+---------+
                              |
                              v
                    +------------------+
                    | Kubernetes       |
                    | Service          |
                    | ClusterIP: 8080  |
                    +------------------+

                              |
                              v
                    PostgreSQL 16
                    host.docker.internal:5432
```



O número de Pods é controlado pelo HPA, dentro dos limites definidos
no manifesto Kubernetes.
## 3. Componentes principais
### 3.1. User Service
O User Service é a aplicação central da plataforma.

Tecnologias identificadas:
- Java 21.
- Spring Boot 3.5.16.
- Spring Security.
- Spring Data JPA.
- Hibernate.
- Flyway.
- PostgreSQL JDBC Driver.
- Spring Boot Actuator.
- Maven.
A aplicação disponibiliza endpoints REST para operações relacionadas
com utilizadores, autenticação e administração.

O código está organizado no package principal:

com.eventura.userservice
### 3.2. Controllers
Os controllers representam a camada de entrada HTTP da aplicação.

Classes identificadas:
- UserController.java
- AuthController.java
- AdminController.java
Responsabilidades:
- Receber pedidos HTTP.
- Encaminhar operações para os serviços.
- Devolver respostas ao consumidor da API.
- Separar a interface REST das regras de negócio.
### 3.3. Services
A camada de serviços concentra a lógica de negócio.

Classes identificadas:
- UserService.java
- AuthService.java
- AdminService.java
- JwtService.java
Existem também exceções específicas para situações como credenciais
inválidas, utilizadores inexistentes e emails duplicados.
### 3.4. Repository e Model
A persistência utiliza Spring Data JPA.

Componentes identificados:
- User.java: entidade que representa um utilizador.
- UserRepository.java: interface de acesso aos dados.
A entidade User inclui informação de autenticação e uma role utilizada
no processo de autorização.
### 3.5. DTO
A aplicação utiliza Data Transfer Objects para separar os dados
recebidos e devolvidos pela API da representação interna da entidade.

DTOs identificados:
- RegisterRequestDTO
- LoginRequestDTO
- AuthResponseDTO
- UserRequestDTO
- UserResponseDTO
- ChangeRoleRequestDTO
### 3.6. Security e configuração
A segurança está organizada no package:

com.eventura.userservice.config

Classes identificadas:
- SecurityConfig.java
- JwtAuthenticationFilter.java
- PasswordConfig.java
A solução utiliza autenticação JWT, autorização baseada em roles
e BCrypt para proteção das palavras-passe.

A configuração de segurança é stateless.
### 3.7. Tratamento de exceções
A classe GlobalExceptionHandler.java centraliza o tratamento
de determinadas exceções da aplicação.

Inclui tratamento de erros de validação, permitindo devolver respostas
HTTP apropriadas, incluindo HTTP 400 para erros de validação.
## 4. Base de dados
A persistência é realizada em PostgreSQL 16.

Informação do ambiente identificado:
| Propriedade | Valor |
|---|---|
| Sistema de gestão | PostgreSQL |
| Versão | 16 |
| Base de dados | userdb |
| Utilizador da aplicação | user_service_app |
| Container Docker | userdb-postgres |
| Porta | 5432 |


A aplicação utiliza Flyway para gerir a evolução do esquema.

Migrações identificadas:
| Migração | Descrição |
|---|---|
| V1__create_users_table.sql | Criação da tabela de utilizadores |
| V2__add_password_to_users.sql | Adição da palavra-passe |
| V3__add_role_to_users.sql | Adição da role |


A versão do esquema confirmada no ambiente é a versão 3.

O Hibernate utiliza validação do esquema, em vez de assumir a
responsabilidade de o criar ou alterar automaticamente.
## 5. Segurança da aplicação
A segurança é um dos componentes fundamentais da arquitetura.

Mecanismos implementados:
- Autenticação baseada em JWT.
- Autorização baseada em roles.
- Password hashing com BCrypt.
- Spring Security em modo stateless.
- Validação de credenciais.
- Proteção dos endpoints administrativos.
- Utilização de Docker Secrets e Kubernetes Secrets.
- Execução dos containers sem privilégios de root.
A role do utilizador é obtida a partir dos dados persistidos e utilizada
na construção das authorities do contexto de segurança.

O endpoint administrativo de teste:

/api/admin/test

permite verificar o acesso administrativo com um token autorizado.

Os segredos da aplicação não devem ser incluídos neste documento,
em ficheiros versionados ou em outputs públicos.
## 6. Containerização com Docker
A aplicação é empacotada numa imagem Docker baseada em:

eclipse-temurin:21-jre

Características identificadas no Dockerfile:
- Java Runtime Environment 21.
- Utilizador não privilegiado appuser.
- UID 10001.
- Diretório de trabalho /app.
- Porta da aplicação 8080.
- Execução do ficheiro JAR da aplicação.
A configuração Docker Compose permite executar a aplicação e a base
de dados no ambiente local, com rede e secrets configurados.

A configuração do container da aplicação inclui medidas de hardening,
como:
- Filesystem read-only.
- Execução como utilizador não root.
- Limites de memória e CPU.
- Privilégios desativados.
A imagem identificada no Deployment Kubernetes é:

user-service:1.3
## 7. Orquestração com Kubernetes
A aplicação é executada no namespace:

user-platform

Os principais recursos Kubernetes identificados são:
Recurso    Nome    Finalidade
Namespace    user-platform    Isolamento lógico dos recursos
Deployment    user-service    Gestão dos Pods
Service    user-service    Comunicação interna
Secret    user-service-secrets    Disponibilização de segredos
HPA    user-service    Escalabilidade horizontal


### 7.1. Deployment
O Deployment gere o ciclo de vida dos Pods da aplicação.

Configuração identificada:
- Imagem user-service:1.3.
- Porta do container: 8080.
- Estratégia RollingUpdate.
- maxSurge: 1.
- maxUnavailable: 0.
- Execução como UID 10001.
- Filesystem do container read-only.
- Recursos CPU e memória definidos.
- Readiness probe.
- Liveness probe.
- Service Account token desativado para o Pod.
O manifesto define uma réplica inicial. O HPA pode ajustar esse número
automaticamente.
### 7.2. Service
O Service utiliza o tipo:

ClusterIP

Expõe internamente a aplicação na porta TCP 8080 e encaminha o tráfego
para os Pods selecionados através do label app: user-service.

O Service fornece um ponto de acesso estável dentro do cluster,
independentemente das alterações ao número ou aos endereços IP dos Pods.
### 7.3. Secrets
O Kubernetes Secret utilizado pela aplicação chama-se:

user-service-secrets

Os valores são disponibilizados ao container através de um volume
montado em:

/run/secrets

O volume é montado em modo read-only.
## 8. Health checks e observabilidade
A aplicação utiliza Spring Boot Actuator para disponibilizar endpoints
de saúde.

Endpoints configurados:
- /actuator/health
- /actuator/health/readiness
- /actuator/health/liveness
As probes Kubernetes utilizam os endpoints de readiness e liveness.

Readiness probe: determina se o Pod está preparado para receber
tráfego.

Liveness probe: permite ao Kubernetes detetar situações em que
o processo da aplicação deixou de funcionar corretamente.

O Metrics Server fornece métricas de utilização de recursos ao Kubernetes,
incluindo CPU e memória dos Pods.

No ambiente Docker Desktop foi utilizada uma configuração específica
do Metrics Server, incluindo --kubelet-insecure-tls, para ultrapassar
problemas de validação TLS dos certificados kubelet.

Esta adaptação é específica do laboratório e não deve ser copiada
automaticamente para ambientes de produção.
## 9. Escalabilidade horizontal
A aplicação utiliza Horizontal Pod Autoscaler (HPA) com API:

autoscaling/v2

Configuração identificada:
Parâmetro    Valor
Réplicas mínimas    1
Réplicas máximas    3
Métrica    CPU
Utilização média pretendida    70%


O objetivo de 70% é calculado relativamente ao CPU request dos containers,
e não relativamente ao CPU limit.

O teste de carga realizado utilizou um Pod BusyBox com 20 processos
em paralelo, enviando pedidos HTTP contínuos ao endpoint de liveness.

Os eventos do HPA confirmaram alterações de escala:

1 → 3 → 2 → 1

Foi assim demonstrado o funcionamento do scale-up e do scale-down
automáticos no ambiente de laboratório.
## 10. Fluxos principais de comunicação
### 10.1. Fluxo de autenticação
1. O cliente envia um pedido de autenticação.
2. O AuthController recebe o pedido.
3. O AuthService valida as credenciais.
4. O UserRepository consulta os dados persistidos.
5. A palavra-passe é verificada através do mecanismo BCrypt.
6. O JwtService participa na emissão do token JWT.
7. A aplicação devolve a resposta de autenticação.
### 10.2. Fluxo de pedido autenticado
1. O cliente envia um pedido com o token JWT.
2. O JwtAuthenticationFilter processa o token.
3. A identidade e a role do utilizador são verificadas.
4. O Spring Security aplica as regras de autorização.
5. O pedido autorizado chega ao controller correspondente.
6. A camada de serviço executa a operação.
7. O repository acede à base de dados quando necessário.
8. A aplicação devolve a resposta HTTP.
### 10.3. Fluxo de escalabilidade
1. O Metrics Server recolhe métricas dos recursos.
2. O HPA consulta a utilização média de CPU.
3. O HPA compara a utilização observada com o objetivo de 70%.
4. Quando necessário, altera o número desejado de réplicas.
5. O Deployment gere a criação ou remoção dos Pods.
6. O Service continua a disponibilizar um ponto de acesso estável.
## 11. Estrutura do repositório
A estrutura principal identificada é:

```text
cloud-native-user-platform/
|
+-- user-service/
|   +-- src/
|   |   +-- main/
|   |   |   +-- java/
|   |   |   +-- resources/
|   |   |       +-- db/migration/
|   |   +-- test/
|   +-- Dockerfile
|
+-- k8s/
|   +-- deployment.yaml
|   +-- service.yaml
|   +-- hpa.yaml
|   +-- metrics-server.yaml
|   +-- metrics-server-docker-desktop.yaml
|   +-- tests/
|
+-- docs/
|   +-- architecture/
|   +-- application/
|   +-- database/
|   +-- docker/
|   +-- kubernetes/
|   +-- security/
|   +-- testing/
|   +-- troubleshooting/
|
+-- backups/
+-- compose.yaml
+-- README.md
```

Esta representação é uma visão simplificada dos diretórios principais,
não um inventário exaustivo de todos os ficheiros.
## 12. Decisões arquiteturais relevantes
| Decisão | Objetivo |
|---|---|
| Spring Boot | Implementação da API REST |
| Separação por camadas | Organização e manutenção do código |
| DTOs | Separação entre API e entidade |
| JWT | Autenticação stateless |
| BCrypt | Proteção das palavras-passe |
| PostgreSQL | Persistência relacional |
| Flyway | Versionamento do esquema |
| Docker | Portabilidade da aplicação |
| Kubernetes Deployment | Gestão do ciclo de vida dos Pods |
| ClusterIP | Comunicação interna do cluster |
| HPA | Escalabilidade horizontal |
| Actuator | Health checks |
| Non-root | Redução de privilégios |
| Read-only root filesystem | Hardening do container |
| Kubernetes Secrets | Disponibilização de informação sensível |


## 13. Estado e limitações da arquitetura
O ambiente foi validado em Docker Desktop Kubernetes.

Foram confirmados:
- Deployment da aplicação em execução.
- Pod da aplicação em estado Running e Ready.
- Service Kubernetes do tipo ClusterIP.
- PostgreSQL acessível pela aplicação.
- Health checks da aplicação.
- Metrics Server funcional durante os testes.
- HPA capaz de aumentar e reduzir o número de réplicas.
- Teste de carga com tráfego HTTP interno ao cluster.
A base de dados PostgreSQL permanece num container Docker externo
ao namespace Kubernetes. A aplicação acede-lhe através de
host.docker.internal:5432.

Esta configuração é válida para o laboratório Docker Desktop, mas
representa uma dependência externa ao cluster.

Antes de uma utilização em produção, devem ser avaliados, entre outros:
- Alta disponibilidade da base de dados.
- Gestão e rotação de secrets.
- TLS e exposição segura dos serviços.
- Persistência e recuperação de dados.
- Estratégia de backup e disaster recovery.
- Observabilidade centralizada.
- Gestão de imagens e vulnerabilidades.
- Estratégia de deployment e rollback.
- Configuração segura do Metrics Server.
## 14. Documentos relacionados
Esta visão geral deve ser complementada pelos seguintes documentos:
- [Spring Boot User Service](../application/spring-boot-user-service.md)
- [PostgreSQL e Flyway](../database/postgresql-flyway.md)
- [JWT, BCrypt e autorização](../security/jwt-bcrypt-authorization.md)
- [Containerização Docker](../docker/docker-containerization.md)
- [Deployment Kubernetes](../kubernetes/kubernetes-deployment.md)
- [Metrics Server](../kubernetes/metrics-server.md)
- [HPA e autoscaling](../kubernetes/hpa-autoscaling.md)
- [Estratégia de testes](../testing/testing-strategy.md)
- [Troubleshooting](../troubleshooting/troubleshooting.md)
Nota de manutenção: este documento descreve a arquitetura identificada
em 26 de novembro de 2026. Deve ser atualizado sempre que forem introduzidas
alterações relevantes ao código, aos manifestos ou à infraestrutura.
