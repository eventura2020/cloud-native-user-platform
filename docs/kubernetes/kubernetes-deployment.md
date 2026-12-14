# Kubernetes — Deployment e Service

**Projeto:** Cloud Native User Platform
**Namespace:** `user-platform`
**Aplicação:** `user-service`
**Imagem:** `user-service:1.3`
**Data:** 26 de novembro de 2026

---

## 1. Objetivo

Este documento descreve a implantação da aplicação Spring Boot no Kubernetes através dos recursos Deployment e Service.

O Deployment gere o ciclo de vida dos Pods, mantém o número de réplicas desejado e permite atualizações controladas. O Service fornece um ponto de acesso estável à aplicação dentro do cluster.

A configuração contempla:

- Execução de contentores sem privilégios.
- Sistema de ficheiros raiz somente de leitura.
- Kubernetes Secrets para credenciais.
- Limites e reservas de CPU e memória.
- Readiness Probe e Liveness Probe.
- Comunicação com PostgreSQL externo ao cluster.

## 2. Arquitetura

```text
Cliente / aplicação interna
          |
          v
 Kubernetes Service
    user-service:8080
          |
          v
 Deployment: user-service
          |
          v
       Pod
          |
          v
 Spring Boot Application
          |
          v
 PostgreSQL
 host.docker.internal:5432

```
O Service seleciona os Pods através do label app: user-service.
3. Namespace
A aplicação utiliza o namespace user-platform, que permite separar os recursos desta solução dos restantes recursos do cluster.

Verificação:
kubectl get namespace user-platform
kubectl get all -n user-platform

4. Deployment
Ficheiro: k8s/deployment.yaml.

O recurso utiliza a API apps/v1.
4.1. Réplicas e atualização
replicas: 1
strategy:
  type: RollingUpdate
  rollingUpdate:
    maxSurge: 1
    maxUnavailable: 0

- replicas: 1: define uma réplica inicial.
- RollingUpdate: permite atualizar gradualmente a aplicação.
- maxSurge: 1: permite criar temporariamente mais um Pod durante a atualização.
- maxUnavailable: 0: evita reduzir deliberadamente a disponibilidade durante a atualização.
A disponibilidade real depende também da capacidade do cluster e da saúde da aplicação.
4.2. Imagem
image: user-service:1.3
imagePullPolicy: IfNotPresent

A imagem foi construída localmente e disponibilizada ao Kubernetes do Docker Desktop.

IfNotPresent permite utilizar a imagem local quando esta já está disponível no nó.

Esta abordagem é adequada ao laboratório local. Num cluster remoto, deve utilizar-se uma registry acessível pelos nós.
4.3. Configuração Spring Boot
- name: SPRING_PROFILES_ACTIVE
  value: docker
- name: SPRING_DATASOURCE_URL
  value: jdbc:postgresql://host.docker.internal:5432/userdb

O perfil docker ativa a configuração da aplicação preparada para o ambiente de contentores.

host.docker.internal permite, neste ambiente Docker Desktop, alcançar o PostgreSQL disponibilizado fora do cluster.

Esta dependência deve ser revista antes de transportar a aplicação para outro ambiente Kubernetes.
5. Kubernetes Secrets
O Deployment utiliza o Secret:

user-service-secrets

As chaves são:
- spring.datasource.password
- jwt_secret
O Secret é montado em /run/secrets:
volumes:
  - name: app-secrets
    secret:
      secretName: user-service-secrets

volumeMounts:
  - name: app-secrets
    mountPath: /run/secrets
    readOnly: true

A configuração Spring Boot:
spring.config.import=optional:configtree:/run/secrets/

permite importar os ficheiros montados como propriedades de configuração.

As credenciais não devem ser colocadas diretamente nos manifestos nem publicadas no repositório.

Nota de segurança: os Kubernetes Secrets são codificados em Base64 por omissão, não necessariamente cifrados. Em produção devem ser aplicadas políticas RBAC restritivas, encriptação em repouso e, quando apropriado, integração com um gestor externo de segredos.
6. Segurança do Pod
Configuração do contexto de segurança:
automountServiceAccountToken: false
securityContext:
  runAsNonRoot: true
  runAsUser: 10001
  runAsGroup: 10001
  seccompProfile:
    type: RuntimeDefault

A aplicação executa com UID e GID 10001, sem privilégios administrativos.

A montagem automática do token da ServiceAccount está desativada porque a aplicação não necessita de aceder à API Kubernetes.

O perfil seccomp utiliza a configuração padrão do runtime.
6.1. Segurança do contentor
securityContext:
  allowPrivilegeEscalation: false
  readOnlyRootFilesystem: true
  capabilities:
    drop:
      - ALL

Estes controlos:
- Impedem escalada de privilégios.
- Impedem alterações ao sistema de ficheiros raiz.
- Removem todas as Linux capabilities.
6.2. Diretório temporário
Como o sistema de ficheiros raiz é somente de leitura, é disponibilizado um volume temporário em /tmp.
volumes:
  - name: tmp
    emptyDir:
      medium: Memory
      sizeLimit: 64Mi

O volume utiliza memória e tem um limite de 64 MiB. O conteúdo desaparece quando o Pod é removido.
7. Recursos computacionais
resources:
  requests:
    cpu: 100m
    memory: 256Mi
  limits:
    cpu: 1000m
    memory: 768Mi

Recurso    Request    Limit
CPU    100m    1000m
Memória    256Mi    768Mi


Requests representam os recursos solicitados para efeitos de agendamento.

Limits definem o consumo máximo permitido. Se o contentor ultrapassar o limite de memória, poderá ser terminado pelo mecanismo OOM Killer.

O HPA utiliza a utilização de CPU relativamente ao CPU request para calcular a escalabilidade.
8. Readiness Probe
readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8080
  initialDelaySeconds: 20
  periodSeconds: 10
  timeoutSeconds: 3
  failureThreshold: 3

A Readiness Probe determina se a aplicação está preparada para receber tráfego.

Se falhar, o Pod deixa de ser considerado Ready e deixa de receber tráfego através do Service até recuperar.
9. Liveness Probe
livenessProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8080
  initialDelaySeconds: 40
  periodSeconds: 15
  timeoutSeconds: 3
  failureThreshold: 3

A Liveness Probe verifica se a aplicação continua operacional. Se falhar repetidamente, o Kubernetes reinicia o contentor.

A distinção é fundamental:
- Readiness: determina se a aplicação pode receber tráfego.
- Liveness: determina se a aplicação deve continuar em execução ou ser reiniciada.
Os endpoints são disponibilizados através do Spring Boot Actuator.
10. Service
Ficheiro: k8s/service.yaml.

O Service utiliza ClusterIP, disponibilizando a aplicação através de um endereço interno do cluster.
apiVersion: v1
kind: Service
metadata:
  name: user-service
  namespace: user-platform
spec:
  type: ClusterIP
  selector:
    app: user-service
  ports:
    - name: http
      protocol: TCP
      port: 8080
      targetPort: http

O selector associa o Service aos Pods com o label app: user-service.

A porta 8080 recebe tráfego e encaminha-o para a porta nomeada http do contentor.

Outros Pods podem aceder à aplicação através de:

http://user-service:8080

O tipo ClusterIP não disponibiliza diretamente a aplicação à Internet.
11. Aplicação dos manifestos
A partir da raiz do repositório:
kubectl apply -f .\k8s\deployment.yaml
kubectl apply -f .\k8s\service.yaml

Consultar o Deployment:
kubectl get deployment user-service -n user-platform

Consultar os Pods:
kubectl get pods -n user-platform -o wide

Consultar o Service:
kubectl get service user-service -n user-platform

Consultar os detalhes:
kubectl describe deployment user-service -n user-platform

12. Verificação de funcionamento
Consultar os recursos:
kubectl get deployment,service,pods -n user-platform

Verificar os endpoints associados ao Service:
kubectl get endpoints user-service -n user-platform

Consultar os logs:
kubectl logs deployment/user-service -n user-platform

Consultar eventos:
kubectl get events -n user-platform --sort-by=.metadata.creationTimestamp

Para testar o acesso HTTP através de encaminhamento de porta:
kubectl port-forward service/user-service 8081:8080 -n user-platform

Noutro terminal:
Invoke-WebRequest http://localhost:8081/actuator/health

O port-forward é um mecanismo de diagnóstico local, não uma exposição permanente do serviço.
13. Diagnóstico de problemas
13.1. CrashLoopBackOff
Consultar:
kubectl describe pod -l app=user-service -n user-platform
kubectl logs deployment/user-service -n user-platform --previous

Possíveis causas:
- Erro na configuração da aplicação.
- Falha de ligação ao PostgreSQL.
- Secret inexistente ou chave incorreta.
- Falha durante a inicialização do Spring Boot.
13.2. ImagePullBackOff ou ErrImagePull
Consultar:
kubectl describe pod -l app=user-service -n user-platform

Confirmar que a imagem user-service:1.3 está disponível no ambiente Kubernetes do Docker Desktop.
13.3. Falhas nas probes
Verificar:
- Se o Actuator está ativo.
- Se os endpoints readiness e liveness respondem.
- Se a configuração de segurança permite o acesso aos endpoints.
- Se a aplicação terminou a inicialização.
13.4. Service sem endpoints
Consultar:
kubectl get pods -n user-platform --show-labels
kubectl get endpoints user-service -n user-platform

Confirmar que os labels dos Pods correspondem ao selector do Service e que os Pods estão Ready.
14. Decisões e limitações
1. O Deployment começa com uma réplica; o HPA pode ajustar esse número.
2. O Service utiliza ClusterIP para comunicação interna.
3. A aplicação executa sem privilégios e com sistema de ficheiros raiz somente de leitura.
4. Os segredos são montados como ficheiros.
5. O PostgreSQL permanece fora do cluster Kubernetes neste laboratório.
6. host.docker.internal é uma dependência específica do Docker Desktop.
7. A imagem local é adequada ao laboratório; uma registry deve ser utilizada num ambiente distribuído.
8. Este conjunto de manifestos não configura Ingress, TLS externo, NetworkPolicy ou alta disponibilidade da base de dados.
15. Conclusão
O Deployment e o Service fornecem a base de execução e comunicação da aplicação no Kubernetes.

A implementação incorpora controlos de segurança, gestão de recursos, gestão de credenciais e monitorização da saúde dos Pods.

Esta base permite integrar o Horizontal Pod Autoscaler e o Metrics Server para demonstrar escalabilidade horizontal no ambiente local.

Documento atualizado em: 26 de novembro de 2026.
