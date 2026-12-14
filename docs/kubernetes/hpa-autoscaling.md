# Horizontal Pod Autoscaler e Escalabilidade Automática

## 1. Objetivo

O Horizontal Pod Autoscaler (HPA) é um mecanismo nativo do Kubernetes que ajusta automaticamente o número de réplicas de uma aplicação com base em métricas observadas.

No Cloud Native User Platform, o HPA permite ajustar o número de Pods do serviço `user-service` em função da utilização de CPU.

O objetivo é adaptar a capacidade da aplicação à carga, respeitando os limites mínimo e máximo definidos.

## 2. Arquitetura e funcionamento

O processo de escalabilidade envolve os seguintes componentes:

1. O Deployment gere os Pods da aplicação.
2. O Kubelet recolhe métricas de utilização dos containers.
3. O Metrics Server agrega e disponibiliza métricas através da API `metrics.k8s.io`.
4. O HPA consulta as métricas e compara a utilização observada com o objetivo configurado.
5. O HPA atualiza o número desejado de réplicas do Deployment.
6. O Deployment cria ou termina Pods para alcançar o número pretendido.

```text
Kubelet
   |
   v
Metrics Server
   |
   v
metrics.k8s.io
   |
   v
Horizontal Pod Autoscaler
   |
   v
Deployment: user-service
   |
   v
Pods: 1 a 3 réplicas
```

O Metrics Server fornece as métricas, enquanto o HPA toma as decisões de escalabilidade. O Deployment executa as alterações necessárias.

## 3. Configuração utilizada no projeto

O manifesto responsável pela configuração é `k8s/hpa.yaml`.

| Propriedade | Configuração |
|---|---|
| API | `autoscaling/v2` |
| Tipo de recurso | `HorizontalPodAutoscaler` |
| Nome | `user-service` |
| Namespace | `user-platform` |
| Deployment monitorizado | `user-service` |
| Réplicas mínimas | 1 |
| Réplicas máximas | 3 |
| Métrica | CPU |
| Objetivo | 70% de utilização média |

A configuração permite que o serviço opere com pelo menos uma réplica e aumente até três quando a utilização de CPU justificar o escalonamento.

## 4. Interpretação do objetivo de CPU

O HPA utiliza a percentagem de utilização relativamente ao CPU request definido nos containers.

No Deployment `user-service`, o CPU request é `100m` por Pod.

Assim, um objetivo de 70% representa uma utilização média de `70m` de CPU por Pod.

Este valor não significa 70% da capacidade total do processador físico ou do nó Kubernetes.

| CPU request | Objetivo | Utilização correspondente |
|---|---|---|
| 100m | 70% | 70m |
| 200m | 70% | 140m |
| 500m | 70% | 350m |

A definição de CPU requests é essencial para que o HPA calcule corretamente a utilização percentual.

## 5. Dependência do Metrics Server

O HPA necessita de métricas disponíveis para calcular a utilização de CPU.

No projeto, o Metrics Server 0.9.1 disponibiliza essas métricas através da API `metrics.k8s.io`.

Se o Metrics Server estiver indisponível, o HPA poderá apresentar métricas desconhecidas (`unknown`) e não conseguirá tomar decisões de escalabilidade baseadas nessas métricas.

Antes de validar o HPA, confirmar:

- Deployment do Metrics Server operacional.
- APIService `v1beta1.metrics.k8s.io` disponível.
- Comando `kubectl top pods -n user-platform` funcional.

## 6. Instalação e atualização

Aplicar o manifesto:

```powershell
kubectl apply -f .\k8s\hpa.yaml
```

Consultar o HPA:

```powershell
kubectl get hpa -n user-platform
```

Consultar a configuração detalhada:

```powershell
kubectl describe hpa user-service -n user-platform
```

O manifesto associa o HPA ao Deployment `user-service`. A aplicação do manifesto não garante, por si só, que ocorrerá escalabilidade: é necessário haver métricas válidas e condições de carga adequadas.

## 7. Monitorização da escalabilidade

Acompanhar o HPA:

```powershell
kubectl get hpa user-service -n user-platform --watch
```

Acompanhar o número de réplicas:

```powershell
kubectl get deployment user-service -n user-platform --watch
```

Consultar os Pods:

```powershell
kubectl get pods -n user-platform -l app=user-service
```

Consultar as métricas:

```powershell
kubectl top pods -n user-platform
```

Consultar eventos e decisões do HPA:

```powershell
kubectl describe hpa user-service -n user-platform
```

A monitorização permite observar a utilização atual, o objetivo configurado, o número de réplicas e eventuais problemas de recolha de métricas.

## 8. Comportamento de escalabilidade

O HPA avalia periodicamente as métricas e calcula o número de réplicas necessário para aproximar a utilização do objetivo definido.

O número de réplicas permanece dentro dos limites configurados:

- Mínimo: 1 réplica.
- Máximo: 3 réplicas.

Quando a carga aumenta de forma sustentada, o HPA pode aumentar o número de réplicas. Quando a utilização diminui, pode reduzir o número de réplicas, respeitando os limites e as políticas de estabilização aplicáveis.

A escalabilidade não é necessariamente instantânea. A recolha de métricas, os intervalos de avaliação e o arranque dos containers introduzem algum atraso.

## 9. Gerador de carga de teste

O projeto inclui o manifesto `k8s/tests/hpa-load-generator.yaml`, destinado a gerar pedidos HTTP durante a validação do comportamento do serviço.

O Pod utiliza BusyBox 1.36 e executa 20 ciclos concorrentes de pedidos ao endpoint:

`http://user-service:8080/actuator/health/liveness`

A configuração inclui medidas de segurança:

- Utilizador e grupo não privilegiados, UID/GID 10001.
- Automount do token da ServiceAccount desativado.
- Sistema de ficheiros raiz somente de leitura.
- Escalada de privilégios desativada.
- Todas as capabilities removidas.
- Perfil seccomp `RuntimeDefault`.
- CPU request de 50m e limite de 200m.
- Memória request de 32Mi e limite de 64Mi.

## 10. Execução do teste de carga

Antes do teste, verificar o estado inicial:

```powershell
kubectl get hpa -n user-platform
kubectl get deployment user-service -n user-platform
kubectl top pods -n user-platform
```

Criar o Pod gerador de carga:

```powershell
kubectl apply -f .\k8s\tests\hpa-load-generator.yaml
```

Acompanhar a execução:

```powershell
kubectl get pods -n user-platform
kubectl logs hpa-load-generator -n user-platform
```

Observar o comportamento do HPA:

```powershell
kubectl get hpa user-service -n user-platform --watch
```

Depois do teste, remover o Pod gerador:

```powershell
kubectl delete -f .\k8s\tests\hpa-load-generator.yaml
```

## 11. Limitações do gerador de carga

O gerador executa pedidos HTTP ao endpoint de liveness. Esse endpoint realiza uma verificação de saúde simples e poderá consumir pouca CPU.

Por esse motivo, a execução do gerador não garante que a utilização ultrapasse o objetivo de 70% nem que o HPA aumente o número de réplicas.

Para testar efetivamente a escalabilidade por CPU, poderá ser necessário utilizar uma carga computacional controlada, com duração suficiente e consumo de CPU observável.

Não se deve afirmar que ocorreu escalabilidade sem confirmar os valores do HPA, as métricas e o número de réplicas observados durante o teste.

## 12. Interpretação dos resultados

Durante a validação, devem ser comparados:

| Indicador | O que permite verificar |
|---|---|
| CPU atual | Consumo observado nos Pods. |
| CPU target | Objetivo de utilização de 70%. |
| Replicas | Número atual de réplicas. |
| Deployment desired | Número de réplicas pretendido. |
| Events | Decisões e problemas reportados pelo HPA. |

Um teste só deve ser considerado bem-sucedido quando existirem evidências observáveis de que o comportamento esperado ocorreu.

A ausência de aumento de réplicas não significa necessariamente uma falha do HPA: a carga poderá não ter sido suficiente para ultrapassar o objetivo configurado.

## 13. Problemas comuns e diagnóstico

| Problema | Possível causa | Ação de diagnóstico |
|---|---|---|
| CPU apresenta `unknown` | Metrics Server indisponível ou sem métricas | Verificar APIService e `kubectl top`. |
| HPA não aumenta réplicas | Carga insuficiente ou métricas abaixo do objetivo | Comparar CPU atual com CPU target. |
| HPA apresenta erro de configuração | Referência incorreta ao Deployment ou à métrica | Consultar `kubectl describe hpa`. |
| Deployment não cria novas réplicas | Limites de recursos ou problemas de agendamento | Consultar Pods e eventos. |
| Pods adicionais não ficam Ready | Falha de arranque ou readiness probe | Consultar logs e eventos dos Pods. |

Comandos úteis:

```powershell
kubectl describe hpa user-service -n user-platform
kubectl get hpa -n user-platform
kubectl get deployment user-service -n user-platform
kubectl get pods -n user-platform -l app=user-service
kubectl top pods -n user-platform
kubectl get events -n user-platform --sort-by=.lastTimestamp
```

## 14. Segurança e considerações operacionais

A escalabilidade aumenta o número de instâncias da aplicação, mas não substitui os controlos de segurança e de capacidade.

Devem ser considerados os seguintes aspetos:

- Manter CPU requests definidos para permitir o cálculo da utilização percentual.
- Definir limites de recursos coerentes com a capacidade do cluster.
- Monitorizar o consumo de memória e CPU.
- Garantir que a aplicação suporta múltiplas instâncias.
- Confirmar que a base de dados suporta o aumento de ligações concorrentes.
- Evitar cargas de teste excessivas no ambiente local.
- Verificar os resultados antes de considerar um teste concluído.

O HPA altera o número de réplicas, mas não aumenta automaticamente a capacidade do PostgreSQL nem os recursos físicos do cluster.

## 15. Conclusão

O Horizontal Pod Autoscaler permite ajustar automaticamente o número de Pods do `user-service` com base na utilização de CPU.

A configuração do projeto utiliza `autoscaling/v2`, com um mínimo de uma réplica, um máximo de três e um objetivo de utilização de CPU de 70%.

O Metrics Server disponibiliza as métricas necessárias, enquanto o HPA calcula a escala pretendida e o Deployment concretiza as alterações.

O gerador de carga incluído permite testar pedidos HTTP, mas não garante, isoladamente, que seja atingido o limiar de CPU necessário para provocar escalabilidade.

Esta implementação demonstra um mecanismo fundamental de elasticidade em Kubernetes e constitui uma base para experiências futuras de gestão de capacidade.
