PostgreSQL e Flyway
Projeto: Cloud Native User Platform
Componente: Persistência de dados
SGBD: PostgreSQL 16
ORM: Hibernate / Spring Data JPA
Gestor de esquema: Flyway
Última atualização: 26 de novembro de 2026
## 1. Objetivo
Este documento descreve a camada de persistência da Cloud Native User Platform, incluindo a utilização de PostgreSQL, o acesso através de Spring Data JPA e a gestão evolutiva do esquema com Flyway.

A base de dados armazena os dados dos utilizadores e suporta as funcionalidades de registo, autenticação, consulta, atualização e autorização administrativa.

A utilização de migrações versionadas permite controlar a evolução do esquema e manter a estrutura da base de dados alinhada com a versão da aplicação.
## 2. Arquitetura de persistência
A comunicação entre a aplicação e a base de dados segue o fluxo:
Cliente HTTP
     |
     v
Controller
     |
     v
Service
     |
     v
UserRepository
     |
     v
Spring Data JPA
     |
     v
Hibernate
     |
     v
PostgreSQL

O acesso aos dados é realizado através de UserRepository, que estende JpaRepository<User, Long>.

O Hibernate implementa o mapeamento objeto-relacional entre a entidade Java User e a tabela PostgreSQL users.

O Flyway gere a evolução do esquema através de scripts SQL versionados.
## 3. PostgreSQL
O projeto utiliza PostgreSQL 16.

No ambiente Docker identificado durante a execução do projeto, a instância PostgreSQL é disponibilizada através do container:

userdb-postgres

A base de dados utilizada pela aplicação chama-se:

userdb

O utilizador de aplicação identificado na configuração Docker é:

user_service_app
### 3.1. Separação entre aplicação e base de dados
A aplicação e a base de dados são componentes distintos.

A aplicação comunica com PostgreSQL através de JDBC.

No ambiente Docker, o hostname utilizado é userdb-postgres, permitindo que a aplicação resolva o serviço através da rede Docker configurada.

A configuração de rede, volumes, secrets e publicação de portas é documentada no documento de containerização.
### 3.2. Princípio de menor privilégio
A configuração Docker utiliza um utilizador específico para a aplicação, em vez de depender do superutilizador PostgreSQL.

Esta separação reduz a exposição de privilégios e permite controlar as permissões concedidas ao serviço.

As operações administrativas da instância e as operações normais da aplicação devem utilizar identidades distintas.
## 4. Modelo de dados
A entidade Java User representa a tabela users.

A estrutura lógica é:
Campo    Tipo PostgreSQL    Restrições / finalidade
id    BIGSERIAL    Chave primária
name    VARCHAR(255)    Obrigatório
email    VARCHAR(255)    Obrigatório e único
password    VARCHAR(255)    Hash da palavra-passe
role    VARCHAR(20)    Obrigatório; valor inicial ROLE_USER


O identificador utiliza geração automática.

O email possui uma restrição de unicidade na base de dados, além das verificações realizadas pela camada de serviços.

O campo password armazena o resultado da codificação BCrypt. Não deve conter a palavra-passe em texto simples.

A role representa o nível de autorização associado ao utilizador.
## 5. Evolução do esquema com Flyway
As migrações estão localizadas em:

user-service/src/main/resources/db/migration/

A configuração da aplicação indica:
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

O Flyway identifica os scripts versionados e aplica as migrações pendentes na ordem definida pelas respetivas versões.

A implementação contém três migrações.
### 5.1. V1 — Criação da tabela users
Ficheiro:

V1__create_users_table.sql

Conteúdo funcional:
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);

Esta migração estabelece a estrutura inicial da tabela.

Cria:
- Identificador automático.
- Nome obrigatório.
- Email obrigatório.
- Restrição de unicidade para email.
A chave primária garante a identificação única de cada registo.

A restrição UNIQUE impede a existência de dois registos com o mesmo email na base de dados.
### 5.2. V2 — Adição da password
Ficheiro:

V2__add_password_to_users.sql

Conteúdo:
ALTER TABLE users
ADD COLUMN password VARCHAR(255);

Esta migração acrescenta o campo necessário para armazenar o hash da palavra-passe.

O tamanho permite armazenar a representação codificada utilizada pela aplicação.

A palavra-passe recebida no registo é processada através de PasswordEncoder antes de ser persistida.
### 5.3. V3 — Adição da role
Ficheiro:

V3__add_role_to_users.sql

Conteúdo:
ALTER TABLE users
ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER';

Esta migração introduz o atributo de autorização.

A coluna:
- Não aceita valores nulos.
- Possui comprimento máximo de 20 caracteres.
- Recebe ROLE_USER como valor por omissão.
O valor por omissão permite que os registos existentes recebam uma role durante a evolução do esquema.

A aplicação utiliza ROLE_USER e ROLE_ADMIN nas regras de autorização.
### 5.4. Histórico das migrações
Versão    Ficheiro    Alteração
V1    V1__create_users_table.sql    Criação da tabela users
V2    V2__add_password_to_users.sql    Adição do campo password
V3    V3__add_role_to_users.sql    Adição do campo role


O Flyway mantém o histórico das migrações na tabela:

flyway_schema_history

Esta tabela permite acompanhar as versões aplicadas e o estado da evolução do esquema.

O histórico de migrações não deve ser alterado manualmente para contornar inconsistências.

Quando o esquema precisa de evoluir, deve ser criada uma nova migração versionada, em vez de modificar scripts que já tenham sido aplicados em ambientes existentes.
## 6. Integração com Hibernate e JPA
A configuração utiliza:
spring.jpa.hibernate.ddl-auto=validate

Este modo solicita ao Hibernate que valide a compatibilidade entre o mapeamento das entidades e o esquema existente.

Não cria nem altera automaticamente tabelas ou colunas.

Esta decisão separa responsabilidades:
Componente    Responsabilidade
Flyway    Criar e evoluir o esquema
Hibernate    Validar o mapeamento objeto-relacional
Spring Data JPA    Disponibilizar operações de persistência
PostgreSQL    Armazenar e proteger os dados


Esta separação torna a evolução do esquema mais controlada e reproduzível.
## 7. Configuração da ligação
### 7.1. Ambiente local
O ficheiro application.properties contém a configuração da ligação local.

Os parâmetros incluem:
- Driver PostgreSQL fornecido pela dependência JDBC.
- URL de ligação local.
- Nome da base de dados userdb.
- Utilizador de desenvolvimento.
- Configuração JPA.
- Ativação do Flyway.
Atenção: o ficheiro atualmente contém credenciais de desenvolvimento em texto. Não devem ser reproduzidas em documentação pública nem utilizadas como credenciais de produção.

A configuração local deve ser ajustada para utilizar variáveis de ambiente ou um mecanismo externo de secrets.
### 7.2. Ambiente Docker
O ficheiro application-docker.properties utiliza:
spring.datasource.url=jdbc:postgresql://userdb-postgres:5432/userdb
spring.datasource.username=user_service_app
spring.config.import=optional:configtree:/run/secrets/

A password é disponibilizada através do mecanismo de configuração por diretório do Spring Boot.

O diretório /run/secrets/ contém ficheiros montados no container.

O nome do ficheiro corresponde à propriedade que será importada pela configuração.

A aplicação não necessita de incluir a password diretamente no ficheiro de propriedades.

A utilização de optional: significa que a importação não é obrigatória durante a resolução inicial da configuração. Isso não significa que a aplicação consiga estabelecer ligação sem credenciais válidas.
### 7.3. Open Session in View
A configuração Docker inclui:
spring.jpa.open-in-view=false

Esta opção desativa Open Session in View.

A decisão reduz a dependência de uma sessão Hibernate aberta durante a fase de apresentação da resposta HTTP.

As operações de persistência devem ser realizadas dentro das fronteiras transacionais adequadas da aplicação.
## 8. Segurança dos dados
A camada de persistência contém informação que exige proteção.

Os principais controlos identificados são:
1. Utilizador de aplicação específico na configuração Docker.
2. Password armazenada através de hash BCrypt.
3. Email protegido por restrição de unicidade.
4. Role obrigatória na tabela.
5. Separação entre configuração local e configuração Docker.
6. Importação de credenciais através de secrets no ambiente Docker.
Os ficheiros de secrets não devem ser adicionados ao controlo de versões.

Não devem ser publicados passwords, tokens JWT, chaves criptográficas ou dumps com dados sensíveis.

O hash BCrypt continua a ser informação sensível e não deve ser devolvido nos DTOs da API.
## 9. Validação operacional
Durante a execução do projeto foram identificados os seguintes elementos do ambiente PostgreSQL:
- Container: userdb-postgres.
- Base de dados: userdb.
- Utilizador da aplicação: user_service_app.
- Tabela funcional: users.
- Histórico Flyway: flyway_schema_history.
- Versão de esquema identificada: 3.
Também foi registada a existência de um utilizador administrativo de teste com role ROLE_ADMIN.

Estes elementos fazem parte do histórico de execução do projeto.

A confirmação do estado atual deve ser realizada através de consultas PostgreSQL e dos outputs de execução correspondentes, não apenas pela existência dos ficheiros SQL.
### 9.1. Consultar as tabelas
Exemplo de consulta:
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;

Permite consultar as tabelas existentes no esquema public.
### 9.2. Consultar o histórico Flyway
SELECT installed_rank, version, description, success
FROM flyway_schema_history
ORDER BY installed_rank;

Permite verificar as versões registadas e o respetivo estado de execução.
### 9.3. Consultar a estrutura da tabela
No cliente psql:
\d users

Apresenta as colunas, tipos e restrições reconhecidas pelo PostgreSQL.
## 10. Backup e recuperação

A proteção dos dados é independente da gestão das migrações Flyway. A existência de um backup não garante, por si só, a capacidade de recuperação: é necessário verificar a integridade do ficheiro e testar a restauração.

### 10.1. Backup PostgreSQL

Em 06/12/2026 foi criado um backup da base de dados `userdb`, antes da migração de configuração de segredos.

Ficheiro:

`backups/userdb-pre-secret-migration-20261206-165351.dump`

Características verificadas:

- Formato: PostgreSQL Custom.
- Tamanho: 12.958 bytes.
- SHA-256: `60E35F660CFDB77FB26988C11416BBE69656BBCE46588AA44CF9878AD0B78BE9`.
- Versão de `pg_dump`: 16.15.
- O conteúdo foi inspeccionado com `pg_restore --list`.

O backup inclui as tabelas `users` e `flyway_schema_history`, os respectivos dados, a sequência `users_id_seq` e os elementos de estrutura identificados no índice do arquivo.

### 10.2. Teste de restauração

Em 06/12/2026 foi realizado um teste de restauração numa base de dados temporária:

`userdb_restore_test_20261206`

A restauração foi executada com `pg_restore`, utilizando as opções `--exit-on-error`, `--no-owner` e `--no-acl`.

O comando terminou com código de saída 0.

Foram comparadas as contagens de registos entre a base de dados original e a base restaurada:

| Tabela | Base original | Base restaurada |
|---|---:|---:|
| users | 95 | 95 |
| flyway_schema_history | 3 | 3 |

O histórico Flyway da base restaurada confirmou a presença e o estado de sucesso das migrações V1, V2 e V3.

### 10.3. Âmbito e limitações do teste

O teste confirmou a capacidade de restaurar a estrutura e os dados do backup numa base de dados temporária.

Como foram utilizadas as opções `--no-owner` e `--no-acl`, o teste não validou a recuperação dos proprietários e das permissões originais.

Também não foram testadas a reconstrução do container ou do volume PostgreSQL, a recuperação de credenciais externas, nem a ligação da aplicação à base restaurada.

Por isso, o resultado não deve ser interpretado como uma validação integral de recuperação de desastre.

### 10.4. Procedimento de recuperação

Um procedimento de recuperação deve incluir:

1. Identificação do ficheiro de backup.
2. Verificação do tamanho e do hash SHA-256.
3. Inspecção do conteúdo com `pg_restore --list`.
4. Preparação de uma instância ou base de dados de destino.
5. Restauração com `pg_restore`.
6. Verificação das tabelas e dos dados.
7. Verificação do histórico Flyway.
8. Teste de conectividade e funcionamento da aplicação.

Os comandos concretos, resultados, erros e decisões devem ser registados no diário de execução do projecto.

O teste realizado está documentado em `docs/project-execution-log.md`, na secção 14.

## 11. Decisões técnicas
### 11.1. Flyway como gestor de esquema
A evolução do esquema é controlada por scripts SQL versionados.

Esta abordagem permite rastrear alterações e aplicar uma sequência consistente de migrações.
### 11.2. Hibernate em modo validate
A utilização de validate impede que a aplicação altere automaticamente o esquema durante o arranque.

O Flyway mantém a responsabilidade pelas alterações estruturais.
### 11.3. Utilizador de aplicação dedicado
A configuração Docker utiliza user_service_app, separando a identidade da aplicação das tarefas administrativas da base de dados.
### 11.4. Secrets externalizados
A configuração Docker importa propriedades a partir de /run/secrets/.

Esta abordagem reduz a exposição de credenciais nos ficheiros de configuração da aplicação.
### 11.5. PostgreSQL externo ao cluster Kubernetes
No laboratório, a base de dados é executada fora do namespace Kubernetes e a aplicação utiliza a conectividade disponibilizada pelo ambiente Docker Desktop.

Esta arquitetura é adequada ao cenário de demonstração, mas não representa, por si só, uma arquitetura de produção com alta disponibilidade.
## 12. Limitações e recomendações
1. As credenciais de desenvolvimento presentes na configuração local devem ser externalizadas.
2. Os backups devem ter procedimentos de restauração testados.
3. O utilizador da aplicação deve possuir apenas as permissões necessárias.
4. As migrações já aplicadas não devem ser reescritas.
5. Alterações ao modelo devem ser acompanhadas por novas migrações.
6. A conectividade entre Kubernetes e PostgreSQL depende da configuração de rede do ambiente.
7. A base de dados externa ao cluster constitui uma dependência operacional que deve ser considerada.
8. O laboratório não demonstra, por si só, replicação, failover ou alta disponibilidade PostgreSQL.
## 13. Documentação relacionada
- [Índice da documentação](../README.md)
- [Visão geral da arquitetura](../architecture/architecture-overview.md)
- [Aplicação Spring Boot](../application/spring-boot-user-service.md)
- [Containerização Docker](../docker/docker-containerization.md)
- [Deployment Kubernetes](../kubernetes/kubernetes-deployment.md)
- [JWT, BCrypt e autorização](../security/jwt-bcrypt-authorization.md)
- [Diário cronológico](../project-execution-log.md)
Estado: documentação técnica consolidada a partir dos scripts de migração e configuração analisados.
Versão de esquema identificada no histórico do projeto: 3.
Âmbito da validação: análise dos ficheiros e do histórico fornecido; não representa uma nova migração ou teste de conectividade.
