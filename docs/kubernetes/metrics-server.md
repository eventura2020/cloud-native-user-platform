# Kubernetes Metrics Server

## 1. Objetivo

O Metrics Server recolhe métricas de utilização de CPU e memória dos nós e Pods Kubernetes.

Publica essas informações através da API `metrics.k8s.io`, permitindo que componentes como o Horizontal Pod Autoscaler (HPA) utilizem os dados para decisões de escalabilidade.

No Cloud Native User Platform, este componente fornece as métricas necessárias para acompanhar os recursos utilizados pelo serviço `user-service`.

## 2. Arquitetura

O processo de recolha funciona da seguinte forma:

1. O Metrics Server consulta os Kubelets dos nós.
2. Os Kubelets disponibilizam métricas dos nós e Pods.
3. O Metrics Server agrega e publica os dados.
4. A API `metrics.k8s.io` disponibiliza as métricas ao Kubernetes.
5. `kubectl top` permite consultar os valores.
6. O HPA utiliza as métricas para avaliar a necessidade de escalabilidade.

O Metrics Server disponibiliza métricas atuais. Não é uma solução de armazenamento histórico nem substitui Prometheus e Grafana.

## 3. Versão e imagem

| Propriedade | Valor |
|---|---|
| Componente | Metrics Server |
| Versão | 0.9.1 |
| Imagem | `registry.k8s.io/metrics-server/metrics-server:v0.9.1` |
| Namespace | `kube-system` |
| API | `metrics.k8s.io` |
| Intervalo de recolha | 15 segundos |

A utilização de uma versão explícita torna a instalação reproduzível.

## 4. Manifestos Kubernetes

O projeto mantém dois manifestos:

| Ficheiro | Finalidade |
|---|---|
| `k8s/metrics-server.yaml` | Configuração sem desativação da validação TLS do Kubelet. |
| `k8s/metrics-server-docker-desktop.yaml` | Configuração adaptada ao ambiente local Docker Desktop. |

Os manifestos são alternativas. Não devem ser aplicados simultaneamente.

## 5. Componentes Kubernetes

| Recurso | Responsabilidade |
|---|---|
| ServiceAccount | Identidade do Metrics Server. |
| ClusterRole | Define permissões de leitura no cluster. |
| ClusterRoleBinding | Associa permissões à identidade. |
| RoleBinding | Concede permissões adicionais no namespace necessário. |
| Service | Disponibiliza o serviço dentro do cluster. |
| Deployment | Gere a execução do Pod. |
| APIService | Regista a API `metrics.k8s.io`. |

O Metrics Server necessita de permissões para consultar recursos Kubernetes e publicar as métricas recolhidas.

## 6. Argumentos de execução

A configuração utiliza os seguintes argumentos:

| Argumento | Objetivo |
|---|---|
| `--cert-dir=/tmp` | Diretório para certificados temporários. |
| `--secure-port=10250` | Porta HTTPS do Metrics Server. |
| `--kubelet-preferred-address-types=InternalIP,ExternalIP,Hostname` | Define a ordem de preferência dos endereços dos Kubelets. |
| `--kubelet-use-node-status-port` | Utiliza a porta indicada no estado do nó. |
| `--metric-resolution=15s` | Define o intervalo de recolha de métricas. |

## 7. Segurança do container

O Deployment aplica medidas de segurança:

- Utilizador não privilegiado, UID 1000.
- Sistema de ficheiros raiz somente de leitura.
- Escalada de privilégios desativada.
- Todas as Linux capabilities removidas.
- Perfil seccomp `RuntimeDefault`.
- Volume temporário para os ficheiros necessários.

Estas medidas reduzem os privilégios do processo e a superfície de ataque.

## 8. Recursos e verificações de saúde

| Parâmetro | Valor |
|---|---|
| CPU request | 100m |
| Memória request | 200Mi |
| Liveness probe | `/livez` |
| Readiness probe | `/readyz` |
| Porta segura | 10250 |

A readiness probe verifica se o serviço está preparado. A liveness probe permite ao Kubernetes detetar situações em que o processo deixou de funcionar corretamente.

Os valores de CPU e memória indicados são recursos solicitados, não uma medição do consumo efetivo.

## 9. Particularidade TLS do Docker Desktop

Durante a configuração do ambiente Kubernetes local, foi necessário considerar um problema de validação do certificado TLS apresentado pelos Kubelets.

Para permitir a recolha de métricas no ambiente Docker Desktop, o manifesto específico inclui o argumento `--kubelet-insecure-tls`.

**Implicação de segurança:** este argumento desativa a validação do certificado TLS do Kubelet pelo Metrics Server. É uma exceção exclusiva do laboratório local e não deve ser utilizada em produção.

O manifesto normal `k8s/metrics-server.yaml` não inclui este argumento.

## 10. Instalação e atualização

Para instalar a configuração específica do Docker Desktop:

```powershell
kubectl apply -f .\k8s\metrics-server-docker-desktop.yaml
```

Para utilizar a configuração normal, quando a validação TLS estiver corretamente configurada:

```powershell
kubectl apply -f .\k8s\metrics-server.yaml
```

Os dois comandos são alternativas. Deve ser aplicado apenas o manifesto adequado ao ambiente.

## 11. Verificação da instalação

Verificar o Deployment:

```powershell
kubectl get deployment metrics-server -n kube-system
```

Verificar os Pods:

```powershell
kubectl get pods -n kube-system -l k8s-app=metrics-server
```

Consultar os logs:

```powershell
kubectl logs deployment/metrics-server -n kube-system
```

Verificar a disponibilidade da API de métricas:

```powershell
kubectl get apiservice v1beta1.metrics.k8s.io
```

O estado esperado da APIService é `Available=True`. A existência do Deployment, isoladamente, não comprova que a recolha de métricas esteja operacional.

## 12. Consulta de métricas

Consultar a utilização de recursos dos nós:

```powershell
kubectl top nodes
```

Consultar os Pods em todos os namespaces:

```powershell
kubectl top pods -A
```

Consultar os Pods do projeto:

```powershell
kubectl top pods -n user-platform
```

Os comandos apresentam métricas atuais de CPU e memória. Se a API ainda não estiver disponível, `kubectl top` poderá apresentar erros.

## 13. Relação com o Horizontal Pod Autoscaler

O Metrics Server fornece as métricas utilizadas pelo HPA configurado para o Deployment `user-service`.

| Parâmetro | Valor configurado |
|---|---|
| Deployment monitorizado | `user-service` |
| Réplicas mínimas | 1 |
| Réplicas máximas | 3 |
| Métrica | CPU |
| Utilização média pretendida | 70% |

O HPA compara a utilização média observada com a percentagem do CPU request configurada.

Com um CPU request de `100m` por Pod, um objetivo de 70% corresponde a uma utilização média de `70m` por Pod.

O Metrics Server fornece as métricas. A decisão de aumentar ou reduzir o número de réplicas pertence ao HPA.

## 14. Limitações e observabilidade

O Metrics Server disponibiliza métricas atuais, mas não foi concebido para armazenar históricos de longo prazo.

| Necessidade | Solução |
|---|---|
| Métricas atuais de CPU e memória | Metrics Server |
| Consulta rápida no terminal | `kubectl top` |
| Escalabilidade automática | HPA |
| Histórico de métricas | Prometheus |
| Dashboards | Grafana |
| Alertas avançados | Prometheus Alertmanager |

A integração futura de Prometheus e Grafana poderá complementar a monitorização do projeto.

## 15. Problemas comuns e diagnóstico

| Problema | Possível causa | Verificação |
|---|---|---|
| `kubectl top` não apresenta métricas | API de métricas indisponível | Consultar APIService. |
| Metrics Server não inicia | Problema no Deployment ou na imagem | Consultar logs e eventos. |
| Erros TLS com o Kubelet | Certificado não validado | Verificar os argumentos de execução. |
| APIService indisponível | Falha de comunicação com Metrics Server | Consultar endpoints e logs. |
| HPA apresenta `unknown` | Métricas ainda indisponíveis | Verificar Metrics Server e `kubectl top`. |

Comandos úteis para diagnóstico:

```powershell
kubectl describe deployment metrics-server -n kube-system
kubectl describe apiservice v1beta1.metrics.k8s.io
kubectl get events -n kube-system --sort-by=.lastTimestamp
kubectl logs deployment/metrics-server -n kube-system
```

A análise deve começar pelo estado do Deployment, prosseguir pelos logs e terminar com a confirmação da disponibilidade da API de métricas.

## 16. Conclusão

O Metrics Server permite ao Kubernetes obter métricas atuais de CPU e memória dos nós e Pods.

No Cloud Native User Platform, constitui a base de recolha de métricas necessária para suportar o Horizontal Pod Autoscaler.

A configuração específica para Docker Desktop permite contornar a limitação local de validação TLS dos Kubelets. Esta exceção permanece restrita ao ambiente de laboratório.

A separação entre Metrics Server, HPA e ferramentas de observabilidade permite compreender as responsabilidades distintas de recolha de métricas, escalabilidade e monitorização histórica.
