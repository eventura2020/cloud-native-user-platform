# Containerização da aplicação com Docker

**Projeto:** Cloud Native User Platform
**Componente:** user-service
**Tecnologia:** Docker
**Orquestração local:** Docker Compose
**Runtime Java:** Eclipse Temurin 21 JRE
**Imagem configurada:** user-service:1.2
**Última atualização:** 26 de novembro de 2026

## 1. Objetivo

Este documento descreve a estratégia de containerização do serviço `user-service`, incluindo a construção da imagem Docker, a execução através do Docker Compose, a configuração de rede, a gestão de secrets e as medidas de hardening aplicadas ao contentor.

A containerização permite executar a aplicação num ambiente isolado e reproduzível, reduzindo a dependência das ferramentas e configurações instaladas diretamente no sistema anfitrião.

Esta etapa constitui a base para a posterior execução da aplicação em Kubernetes.

## 2. Arquitetura da containerização

A solução utiliza os seguintes componentes:

| Componente | Função |
|---|---|
| Spring Boot | Implementação da aplicação Java |
| Java 21 | Runtime da aplicação |
| Eclipse Temurin 21 JRE | Imagem-base do contentor |
| Dockerfile | Definição da imagem da aplicação |
| Docker Compose | Configuração e execução do serviço |
| PostgreSQL | Persistência de dados |
| Docker secrets | Disponibilização de credenciais ao contentor |
| Docker network | Comunicação entre os componentes |

O serviço é executado no contentor `user-service`, disponibilizando a porta interna 8080 através da porta 8081 do sistema anfitrião.

A base de dados PostgreSQL é um componente externo à definição apresentada no `compose.yaml`.

## 3. Dockerfile

Ficheiro: `user-service/Dockerfile`

Conteúdo:

```dockerfile
FROM eclipse-temurin:21-jre

WORKDIR /app

RUN useradd --system --uid 10001 --no-create-home appuser

COPY target/user-service-0.0.1-SNAPSHOT.jar app.jar

USER 10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```



3.1. Análise das instruções
FROM eclipse-temurin:21-jre

Define a imagem-base do contentor. É utilizada uma distribuição Eclipse Temurin com Java 21 JRE.

A utilização de JRE, em vez de JDK, é adequada à execução da aplicação, uma vez que o contentor necessita de executar o ficheiro JAR e não de compilar o código-fonte.

WORKDIR /app

Define /app como diretório de trabalho da aplicação.

RUN useradd --system --uid 10001 --no-create-home appuser

Cria uma conta de sistema denominada appuser, com UID 10001 e sem diretório pessoal.

Esta configuração evita a execução da aplicação como utilizador root.

COPY target/user-service-0.0.1-SNAPSHOT.jar app.jar

Copia o artefacto JAR previamente produzido pelo processo de build Maven para dentro da imagem, com o nome app.jar.

Isto significa que o processo de compilação ocorre antes da construção desta imagem.

USER 10001

Define o utilizador com UID 10001 como identidade de execução dos comandos seguintes, incluindo o processo principal do contentor.

EXPOSE 8080

Documenta a porta utilizada pela aplicação dentro do contentor.

Esta instrução, por si só, não publica a porta no sistema anfitrião.

ENTRYPOINT ["java", "-jar", "app.jar"]

Define o processo principal do contentor: execução da aplicação Spring Boot através do Java.
4. Construção da imagem Docker
O JAR deve existir antes da construção da imagem.

A partir do diretório user-service, o processo de compilação pode ser executado com o Maven Wrapper:
.\mvnw.cmd clean package

A construção da imagem é efetuada no mesmo diretório:
docker build -t user-service:1.2 .

Significado dos elementos:
- docker build: inicia a construção da imagem.
- -t user-service:1.2: atribui o nome e a versão à imagem.
- .: utiliza o diretório atual como contexto de construção.
A imagem é identificada por user-service:1.2, conforme declarado no ficheiro Compose.
5. Configuração Docker Compose
Ficheiro: compose.yaml, localizado na raiz do repositório.

Configuração:
services:
  user-service:
    image: user-service:1.2
    container_name: user-service
    read_only: true
    tmpfs:
      - /tmp:rw,noexec,nosuid,size=64m
    ports:
      - "8081:8080"
    mem_limit: 1g
    mem_reservation: 512m
    cpus: 1.0
    environment:
      SPRING_PROFILES_ACTIVE: docker
    secrets:
      - source: db_password
        target: spring.datasource.password
      - source: jwt_secret
        target: jwt_secret
    networks:
      - user-platform-network
    restart: unless-stopped

secrets:
  db_password:
    file: ./user-service/.secrets/db_password.txt
  jwt_secret:
    file: ./user-service/.secrets/jwt_secret.txt

networks:
  user-platform-network:
    external: true

6. Análise da configuração Compose
6.1. Serviço e imagem
O serviço chama-se user-service e utiliza a imagem local user-service:1.2.

O nome explícito do contentor é igualmente user-service.
6.2. Publicação de portas
ports:
  - "8081:8080"

A correspondência é:
Local    Porta
Sistema anfitrião    8081
Contentor    8080


A aplicação pode, portanto, ser acedida através da porta 8081 do anfitrião.
6.3. Perfil Spring Boot
environment:
  SPRING_PROFILES_ACTIVE: docker

Ativa o perfil docker da aplicação Spring Boot.

Este perfil permite utilizar as propriedades específicas do ambiente Docker, incluindo a configuração de ligação à base de dados e a importação de secrets.
6.4. Política de reinício
restart: unless-stopped

Solicita ao Docker que reinicie o contentor quando necessário, exceto quando este tiver sido explicitamente parado pelo utilizador.
7. Hardening do contentor
A configuração implementa várias medidas de segurança.
7.1. Utilizador não-root
O Dockerfile cria o utilizador de sistema com UID 10001 e define esse UID como utilizador de execução.

Benefício:
- Reduz o impacto potencial de uma exploração da aplicação.
- Evita a execução normal do processo com privilégios administrativos dentro do contentor.
7.2. Sistema de ficheiros somente de leitura
read_only: true

Impede a escrita no sistema de ficheiros raiz do contentor.

Esta medida reduz a possibilidade de alterações persistentes ao sistema de ficheiros durante a execução.
7.3. Diretório temporário controlado
tmpfs:
  - /tmp:rw,noexec,nosuid,size=64m

Disponibiliza um sistema de ficheiros temporário em memória para /tmp.

Parâmetros:
Parâmetro    Significado
rw    Permite escrita no diretório temporário
noexec    Impede a execução direta de ficheiros nesse sistema de ficheiros
nosuid    Ignora os bits SUID e SGID
size=64m    Limita o tamanho a 64 MiB


Esta configuração permite à aplicação utilizar espaço temporário sem tornar gravável o sistema de ficheiros raiz.
7.4. Limites de recursos
mem_limit: 1g
mem_reservation: 512m
cpus: 1.0

Os parâmetros configuram:
Recurso    Configuração
Limite de memória    1 GiB
Reserva de memória    512 MiB
CPU    1 CPU


O limite de memória estabelece o máximo configurado para o contentor. A reserva representa a memória de referência para o agendamento de recursos, conforme o comportamento do Docker.

O limite de CPU restringe a utilização do processador pelo serviço.

Estas medidas ajudam a evitar que o serviço consuma recursos sem controlo no ambiente local.
8. Gestão de secrets
O Compose define dois secrets:
Secret lógico    Ficheiro de origem    Destino no contentor
db_password    user-service/.secrets/db_password.txt    spring.datasource.password
jwt_secret    user-service/.secrets/jwt_secret.txt    jwt_secret


A configuração evita colocar os valores das credenciais diretamente no ficheiro compose.yaml.

Os ficheiros de origem devem permanecer protegidos e não devem ser publicados no repositório.
8.1. Integração com Spring Boot
A aplicação utiliza a importação de configuração:
spring.config.import=optional:configtree:/run/secrets/

O mecanismo configtree permite carregar propriedades a partir de ficheiros existentes no diretório de secrets.

O nome do ficheiro disponibilizado no contentor pode ser interpretado como uma propriedade de configuração Spring.

Assim, o ficheiro disponibilizado como spring.datasource.password fornece a propriedade da password da ligação à base de dados.

O ficheiro jwt_secret disponibiliza o segredo utilizado pelo serviço JWT, de acordo com a implementação da aplicação.
8.2. Consideração de segurança
Os secrets declarados através de ficheiros no Docker Compose local não devem ser confundidos com uma solução completa de gestão de segredos empresariais.

É necessário proteger os ficheiros de origem, restringir permissões de acesso e impedir a sua inclusão no controlo de versões.

Em ambientes de produção, deve ser avaliada uma solução apropriada de gestão de segredos, considerando também rotação, auditoria e controlo de acesso.
9. Rede Docker
A configuração declara:
networks:
  user-platform-network:
    external: true

A rede user-platform-network é externa ao projeto Compose.

Consequências:
- O Compose não cria automaticamente esta rede.
- A rede tem de existir antes da inicialização do serviço.
- O contentor é associado à rede existente.
- A comunicação com outros contentores depende da respetiva associação à mesma rede e da configuração dos serviços.
A declaração externa permite reutilizar uma rede Docker previamente criada.
10. Ciclo de execução
A sequência operacional é:
1. Compilar a aplicação Spring Boot.
2. Produzir o ficheiro JAR.
3. Construir a imagem Docker.
4. Confirmar que a rede externa existe.
5. Confirmar que os ficheiros de secrets estão disponíveis.
6. Validar a configuração Compose.
7. Iniciar o serviço.
8. Verificar o estado do contentor.
9. Consultar os logs.
10. Testar a aplicação através da porta publicada.
Comandos de referência, executados na raiz do repositório:
docker network inspect user-platform-network

docker compose config

docker compose up -d

docker compose ps

docker logs user-service

Para parar os serviços definidos no Compose:
docker compose down

Estes comandos representam o procedimento operacional. A sua presença nesta documentação não significa que tenham sido todos executados nesta sessão.
11. Verificação e observabilidade
A verificação deve contemplar:
- Existência da imagem user-service:1.2.
- Estado do contentor user-service.
- Publicação da porta 8081.
- Associação à rede externa.
- Execução com UID 10001.
- Sistema de ficheiros raiz em modo somente de leitura.
- Limites de memória e CPU.
- Disponibilidade dos secrets dentro do contentor.
- Funcionamento dos endpoints da aplicação.
- Consulta dos logs de execução.
Comandos úteis:
docker image inspect user-service:1.2

docker inspect user-service

docker stats user-service

docker exec user-service id

A verificação com docker exec deve ser interpretada tendo em conta as ferramentas disponíveis na imagem. Uma imagem JRE mínima pode não incluir todas as utilidades de diagnóstico habituais.
12. Integração com PostgreSQL
O serviço utiliza o perfil Spring docker e a configuração específica da base de dados definida em application-docker.properties.

A aplicação liga-se ao PostgreSQL através da rede Docker, utilizando o nome de anfitrião configurado para o serviço de base de dados.

A base de dados não está declarada no compose.yaml apresentado neste documento.

Por isso, a execução do user-service depende de a infraestrutura PostgreSQL e a rede necessária estarem disponíveis.
13. Limitações e melhorias futuras
A configuração atual já incorpora medidas importantes de segurança e controlo de recursos. Existem, contudo, oportunidades de evolução:
Área    Estado observado    Possível evolução
Utilizador não-root    Implementado    Manter
Root filesystem read-only    Implementado    Manter
/tmp em tmpfs    Implementado    Ajustar conforme necessidade
Limites de recursos    Implementado    Ajustar com métricas reais
Secrets    Ficheiros locais via Compose    Integrar gestor de secrets adequado ao ambiente
Imagem-base    Tag 21-jre    Avaliar fixação por digest e atualização controlada
Build    JAR produzido antes da imagem    Avaliar build multi-stage
Healthcheck Docker    Não declarado no Compose apresentado    Avaliar healthcheck nativo
Logs    Consulta através de Docker logs    Definir política de retenção e centralização
Rede    Rede externa    Documentar ciclo de vida e dependências


A ausência de um healthcheck no Compose não significa que a aplicação não disponha de endpoints de saúde. O Spring Boot Actuator está configurado no projeto e a sua utilização em Docker/Kubernetes deve ser analisada em conjunto com a configuração específica de cada ambiente.
14. Decisões técnicas
As principais decisões documentadas são:
1. Utilizar Java 21 JRE para executar a aplicação.
2. Separar a compilação Maven da construção da imagem.
3. Executar a aplicação com um utilizador não-root.
4. Tornar o sistema de ficheiros raiz somente de leitura.
5. Disponibilizar /tmp através de tmpfs.
6. Definir limites de memória e CPU.
7. Externalizar a password da base de dados e o segredo JWT através de secrets.
8. Utilizar um perfil Spring específico para Docker.
9. Reutilizar uma rede Docker externa.
10. Preparar a aplicação para a transição para Kubernetes.
15. Relação com Kubernetes
A containerização constitui a base para a execução do serviço em Kubernetes.

A imagem Docker construída é utilizada como artefacto de execução no Deployment Kubernetes.

As responsabilidades passam a estar distribuídas:
Docker Compose    Kubernetes
Serviço    Deployment e Pods
Port mapping    Service
Secrets    Kubernetes Secrets
Restart policy    Controladores Kubernetes
Limites de recursos    Requests e limits
Rede Docker    Rede de Pods e Services


A migração não consiste apenas em converter YAML. É necessário adaptar a gestão de configuração, secrets, probes, recursos e ciclo de vida ao modelo Kubernetes.
16. Conclusão
O user-service dispõe de uma imagem Docker baseada em Java 21 JRE e de uma configuração Compose com medidas de hardening relevantes.

A execução com utilizador não-root, filesystem somente de leitura, diretório temporário controlado, limites de recursos e externalização de credenciais demonstra a aplicação de princípios de segurança e operação de contentores.

Esta implementação fornece a base técnica para a evolução do projeto para Kubernetes, observabilidade e automação CI/CD.
Documento: Docker Containerization
Projeto: Cloud Native User Platform
Última atualização: 26 de novembro de 2026
