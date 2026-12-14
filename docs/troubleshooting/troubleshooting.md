# Troubleshooting — Cloud Native User Platform

## 1. Objetivo

Este documento reúne problemas técnicos identificados durante o desenvolvimento, configuração, execução e documentação do Cloud Native User Platform.

O objetivo é preservar os sintomas, as causas identificadas, as soluções aplicadas e os comandos que permitem diagnosticar situações semelhantes.

## 2. Diagnóstico inicial

Antes de alterar configurações, recolher informação sobre o ambiente:

```powershell
docker version
docker compose version
kubectl version
kubectl config current-context
kubectl cluster-info
kubectl get nodes -o wide
kubectl get namespaces
```

Esta sequência ajuda a distinguir problemas do Docker, do contexto Kubernetes e da disponibilidade dos recursos do cluster.

## 3. Kubernetes: erro de ligação ao cluster

### Sintoma

O comando `kubectl` apresentava falha de ligação ao endpoint `https://kubernetes.docker.internal:6443`, com ligação recusada.

### Causa identificada

Foi identificada uma divergência entre os contextos de utilizador do Windows e os ficheiros kubeconfig utilizados. A sessão PowerShell apresentava `rsr004\\administrador`, enquanto os processos do backend Docker estavam associados a `BANCOSOL0\\eventura`.

O kubeconfig antigo do perfil Administrator continha um certificado de cliente expirado em 20/06/2026.

### Resolução aplicada

Após recuperação do Docker Desktop e utilização do kubeconfig correto em `C:\\Users\\eventura\\.kube\\config`, o acesso ao cluster voltou a funcionar.

O novo certificado apresentava o CN `kubernetes-admin` e validade até 08/11/2027.

### Verificação

```powershell
whoami
kubectl config view --minify
kubectl config current-context
kubectl cluster-info
kubectl get nodes
```

A recuperação confirmou o nó `desktop-control-plane` no estado `Ready`.

## 4. Kubernetes: namespace inexistente

### Sintoma

Os comandos dirigidos ao namespace `user-platform` apresentaram inicialmente `NotFound`.

### Causa

O namespace ainda não tinha sido criado no cluster recuperado.

### Resolução

```powershell
kubectl create namespace user-platform
kubectl get namespaces
kubectl get all -n user-platform
```

A existência do namespace deve ser confirmada antes de criar ou consultar recursos nele.

## 5. Kubernetes: conectividade com PostgreSQL

### Contexto

O PostgreSQL é executado num contentor Docker separado do cluster Kubernetes local.

A aplicação Kubernetes utiliza o endereço `host.docker.internal:5432` para alcançar a base de dados no ambiente Docker Desktop.

### Verificação

Foi realizado um teste de conectividade a partir de um Pod, tendo sido confirmada a comunicação com `host.docker.internal:5432`.

Comandos úteis:

```powershell
kubectl get pods -n user-platform
kubectl describe pod <nome-do-pod> -n user-platform
kubectl logs <nome-do-pod> -n user-platform
```

A conectividade de rede não garante, por si só, que as credenciais, permissões ou a configuração JDBC estejam corretas. Esses elementos devem ser diagnosticados separadamente.

## 6. Metrics Server: validação TLS do kubelet

### Sintoma

O Metrics Server apresentou dificuldades de recolha de métricas devido à validação do certificado TLS apresentado pelo kubelet no ambiente Docker Desktop.

### Causa

O certificado do kubelet no cluster local não correspondia à cadeia de confiança esperada pelo Metrics Server.

### Resolução aplicada

Foi criada uma variante específica do manifesto Docker Desktop com o argumento `--kubelet-insecure-tls`.

A versão normal do manifesto foi mantida separadamente, evitando transformar uma exceção de laboratório numa configuração universal.

**Atenção:** `--kubelet-insecure-tls` desativa a validação do certificado do kubelet. É uma exceção limitada ao laboratório local e não deve ser transportada para ambientes de produção.

### Diagnóstico

```powershell
kubectl get pods -n kube-system
kubectl get deployment metrics-server -n kube-system
kubectl logs deployment/metrics-server -n kube-system
kubectl get apiservice v1beta1.metrics.k8s.io
kubectl describe apiservice v1beta1.metrics.k8s.io
kubectl top nodes
kubectl top pods -n user-platform
```

## 7. HPA: métricas indisponíveis

### Sintoma

O HPA pode apresentar `unknown` na utilização de CPU quando não consegue obter métricas válidas.

### Causas possíveis

- Metrics Server indisponível.
- API de métricas não registada ou não saudável.
- Pods ainda sem métricas disponíveis.
- CPU requests ausentes nos contentores relevantes.

### Diagnóstico

```powershell
kubectl get hpa -n user-platform
kubectl describe hpa user-service -n user-platform
kubectl top pods -n user-platform
kubectl get apiservice v1beta1.metrics.k8s.io
kubectl describe deployment user-service -n user-platform
```

A utilização percentual de CPU depende dos CPU requests. Sem esses valores, o HPA não consegue calcular corretamente a utilização relativa ao pedido de recursos.

## 8. HPA: ausência de aumento de réplicas

### Sintoma

O HPA mantém o número de réplicas mesmo durante um teste de carga.

### Causas possíveis

- A carga não gera consumo de CPU suficiente.
- A métrica ainda não foi recolhida.
- A utilização permanece abaixo do objetivo configurado.
- O período de estabilização ou as políticas de escala limitam a alteração.

### Diagnóstico

```powershell
kubectl get hpa user-service -n user-platform -w
kubectl top pods -n user-platform
kubectl get deployment user-service -n user-platform
kubectl describe hpa user-service -n user-platform
kubectl get events -n user-platform --sort-by=.lastTimestamp
```

O gerador de carga HTTP do projeto não garante que o limiar de CPU de 70% seja atingido. A confirmação de escalabilidade exige observar métricas e alterações efetivas no número de réplicas.

## 9. PowerShell: erros de sintaxe durante a documentação

### Sintoma

Durante a criação dos documentos Markdown, ocorreram erros de parsing associados à utilização de here-strings e à inserção de blocos extensos de texto.

### Causa

Os delimitadores de abertura e fecho de here-strings (`@'` e `'@`) não foram interpretados corretamente quando o texto foi colado de forma incompleta ou fora do bloco esperado.

### Solução adotada

Foi adotada a construção de arrays PowerShell com linhas individuais entre aspas simples e posterior gravação através de `System.IO.File`.

Exemplo:

```powershell
$section = @(
    '# Título do documento',
    '',
    'Texto do documento.',
    '',
    '```powershell',
    'Get-ChildItem',
    '```'
)

[System.IO.File]::AppendAllText($file, ($section -join \"`r`n\") + \"`r`n\", $encoding)
```

Esta abordagem permitiu acrescentar secções progressivamente, reduzindo o risco de erros em documentos extensos.

## 10. Markdown: integridade dos documentos

### Sintoma

Foram identificados problemas de formatação e de equilíbrio de delimitadores de código durante a construção dos documentos.

### Prevenção e validação

A validação passou a incluir a contagem de títulos, delimitadores de código e linhas de tabelas.

```powershell
$lines = Get-Content -LiteralPath $file -Encoding UTF8
$headings = @($lines | Where-Object { $_ -match '^#{1,6} ' })
$fences = @($lines | Where-Object { $_ -match '^```' })
$tables = @($lines | Where-Object { $_ -match '^\\|' })

Write-Host \"Linhas: $($lines.Count)\"
Write-Host \"Títulos: $($headings.Count)\"
Write-Host \"Delimitadores: $($fences.Count)\"
Write-Host \"Linhas de tabelas: $($tables.Count)\"

if (($fences.Count % 2) -eq 0) {
    Write-Host \"OK: delimitadores equilibrados.\"
}
else {
    Write-Host \"ERRO: delimitadores desequilibrados.\"
}
```

Um número par de delimitadores é uma verificação estrutural útil, mas não substitui uma revisão visual dos documentos e das tabelas.

## 11. Segurança durante o diagnóstico

- Não incluir palavras-passe, tokens JWT ou segredos em relatórios partilhados.
- Não copiar o conteúdo dos Secrets Kubernetes para documentação pública.
- Não desativar controlos TLS em ambientes de produção.
- Não executar comandos destrutivos de recuperação sem confirmar previamente o contexto e a existência de backups.
- Recolher logs e eventos antes de alterar configurações.

## 12. Lições aprendidas

Os problemas encontrados demonstraram a importância de validar o contexto de execução, os certificados, a conectividade, a disponibilidade de métricas e a integridade dos ficheiros de configuração.

A preservação de backups, a separação de manifestos específicos do ambiente local e a validação incremental da documentação reduziram o risco de perda de informação e facilitaram a recuperação.

## 13. Conclusão

Este registo transforma os problemas técnicos encontrados durante o projeto em procedimentos de diagnóstico reutilizáveis. Deve ser atualizado sempre que surjam novos erros, respetivas causas, soluções e evidências de validação.
