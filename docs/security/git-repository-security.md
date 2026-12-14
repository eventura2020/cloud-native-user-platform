# Segurança do Repositório Git

## 1. Objetivo

Este documento regista as medidas de segurança aplicadas ao repositório Cloud Native User Platform antes da implementação do pipeline CI/CD.

O objetivo é impedir que credenciais, segredos, backups de bases de dados, cópias de segurança de configurações e artefactos locais sejam publicados inadvertidamente no GitHub.

A proteção do repositório é uma condição prévia para a publicação do código e para a utilização posterior de GitHub Actions, GHCR e outros serviços de CI/CD.

## 2. Contexto inicial

Durante a preparação da integração contínua foi realizada uma inspeção do estado do Git, da estrutura do projeto e das regras de exclusão existentes.

O repositório encontrava-se na branch main, sincronizado com origin/main no momento da inspeção. O ficheiro .gitignore principal apresentava alterações locais e os diretórios user-service, k8s e docs, assim como o ficheiro compose.yaml, ainda não estavam rastreados pelo Git.

Foi identificada a necessidade de proteger ficheiros locais antes de qualquer operação de staging, commit ou push.

## 3. Identificação de dados sensíveis

A inspeção identificou os seguintes ficheiros:

| Caminho | Classificação | Tratamento |
|---|---|---|
| user-service/.secrets/db_password.txt | Credencial da base de dados | Nunca publicar |
| user-service/.secrets/jwt_secret.txt | Segredo de assinatura JWT | Nunca publicar |
| backups/userdb-before-k8s-recovery.dump | Backup PostgreSQL | Manter localmente |

Os ficheiros SQL localizados em user-service/src/main/resources/db/migration são migrações Flyway oficiais. Não são backups nem credenciais e devem permanecer no repositório.

As classes Java PasswordConfig.java e InvalidCredentialsException.java também foram identificadas pela pesquisa nominal. A presença das palavras password ou credentials nos nomes não constitui, por si só, evidência de que contenham segredos.

## 4. Estratégia de proteção com .gitignore

Foram analisados dois ficheiros de regras:

- .gitignore na raiz do repositório.
- user-service/.gitignore no módulo Maven.

O ficheiro interno user-service/.gitignore já continha regras para .env, ficheiros de ambiente e a pasta .secrets/. A regra .secrets/ foi validada com git check-ignore.

O .gitignore principal foi reforçado, preservando as regras anteriores.

### 4.1. Proteção de segredos

Regra acrescentada ao ficheiro principal:

```gitignore
**/.secrets/
```

Esta regra protege diretórios .secrets em diferentes níveis da estrutura do repositório.

As regras existentes para .env, .env.* e a exceção !.env.example foram preservadas.

### 4.2. Proteção de backups de bases de dados

Regras acrescentadas:

```gitignore
/backups/
*.dump
```

A primeira regra exclui o diretório de backups localizado na raiz do repositório. A segunda exclui ficheiros com extensão .dump em qualquer localização abrangida pelo padrão.

### 4.3. Proteção de cópias de segurança

Regras acrescentadas:

```gitignore
*.backup
*.backup-*
*.bak
*.before-consolidation-*
```

Estas regras protegem cópias de segurança criadas durante as atividades de desenvolvimento e manutenção documental.

Os documentos Markdown oficiais, os manifestos Kubernetes oficiais e os ficheiros de configuração oficiais continuam elegíveis para publicação.

## 5. Classificação dos ficheiros do projeto

| Categoria | Decisão |
|---|---|
| Código-fonte Java | Manter |
| Testes automatizados | Manter |
| Migrações Flyway SQL | Manter |
| pom.xml oficial | Manter |
| Dockerfile oficial | Manter |
| Documentação Markdown oficial | Manter |
| Manifestos Kubernetes oficiais | Manter |
| Docker Compose oficial | Manter, após revisão de configuração |
| Diretórios .secrets | Excluir |
| Backups PostgreSQL | Excluir |
| Ficheiros .backup e .bak | Excluir |
| Artefactos Maven target | Excluir |

A classificação não substitui a revisão do conteúdo dos ficheiros oficiais. Antes da publicação, os ficheiros de configuração, especialmente application.properties, application-docker.properties e compose.yaml, devem ser inspecionados para identificar credenciais ou valores locais que não devam ser publicados.

## 6. Comandos utilizados

### 6.1. Inspeção do ficheiro principal

```powershell
Get-Content -LiteralPath $gitignore -Encoding UTF8
```

Objetivo: consultar as regras existentes antes de introduzir alterações.

### 6.2. Inspeção do estado do repositório

```powershell
git status --short --untracked-files=all
```

Objetivo: identificar ficheiros modificados e não rastreados, incluindo ficheiros individuais.

### 6.3. Inspeção das regras internas

```powershell
Get-Content -LiteralPath $moduleGitignore -Encoding UTF8
```

Objetivo: confirmar as regras específicas do módulo user-service.

### 6.4. Validação efetiva das exclusões

```powershell
git check-ignore -v -- user-service/.secrets/db_password.txt
git check-ignore -v -- user-service/.secrets/jwt_secret.txt
git check-ignore -v -- backups/userdb-before-k8s-recovery.dump
git check-ignore -v -- compose.yaml.backup
git check-ignore -v -- user-service/pom.xml.backup
git check-ignore -v -- k8s/deployment.yaml.bak
```

O parâmetro -v apresenta a origem da regra, o número da linha e o padrão responsável pela exclusão.

## 7. Resultado da validação

Foi realizada uma verificação de nove caminhos representativos:

| Ficheiro | Regra identificada | Resultado |
|---|---|---|
| user-service/.secrets/db_password.txt | user-service/.gitignore:41 | Protegido |
| user-service/.secrets/jwt_secret.txt | user-service/.gitignore:41 | Protegido |
| backups/userdb-before-k8s-recovery.dump | .gitignore:44 | Protegido |
| compose.yaml.backup | .gitignore:51 | Protegido |
| user-service/pom.xml.backup | .gitignore:51 | Protegido |
| k8s/deployment.yaml.bak | .gitignore:53 | Protegido |
| docs/README.md.backup-20261126 | .gitignore:52 | Protegido |
| docs/project-execution-log.md.backup-before-final-audit-20261126 | .gitignore:52 | Protegido |
| user-service/application-docker.properties.backup | .gitignore:51 | Protegido |

**Resultado: 9 de 9 caminhos protegidos.**

A validação confirmou que as regras são reconhecidas pelo Git e que os segredos do módulo são protegidos pela regra interna .secrets/.

## 8. Limitações e considerações de segurança

O .gitignore impede que ficheiros não rastreados sejam normalmente apresentados para staging, mas não remove ficheiros que já estejam rastreados pelo Git.

Por esse motivo, antes da primeira publicação será necessário rever o conteúdo dos ficheiros candidatos, verificar o estado do staging e confirmar que nenhum segredo foi anteriormente introduzido no histórico Git.

O comando git check-ignore confirma a aplicação das regras aos caminhos indicados. Não analisa o conteúdo dos ficheiros nem constitui uma auditoria de segredos.

A publicação do repositório só deverá ocorrer depois da revisão de application.properties, application-docker.properties, compose.yaml, manifestos Kubernetes e restantes configurações.

## 9. Decisão técnica

Foi decidido manter a separação de responsabilidades entre os dois ficheiros .gitignore:

- O ficheiro principal protege segredos, backups e ficheiros locais em todo o repositório.
- O ficheiro interno de user-service mantém as regras específicas do módulo Maven e dos segredos Docker.

As regras existentes foram preservadas e as novas regras foram acrescentadas sem eliminar configurações anteriores.

## 10. Estado da atividade

| Atividade | Estado |
|---|---|
| Inspeção do .gitignore principal | Concluída |
| Inspeção do .gitignore do módulo | Concluída |
| Identificação de ficheiros sensíveis pelo nome | Concluída |
| Reforço das regras de exclusão | Concluído |
| Validação de nove caminhos com git check-ignore | Aprovada |
| Revisão do conteúdo das configurações oficiais | Pendente |
| Revisão final dos ficheiros candidatos a staging | Pendente |
| Primeiro commit e publicação no GitHub | Pendente |

Esta etapa prepara a segurança do repositório. Não representa ainda a publicação do código nem a implementação do pipeline CI/CD.

## 11. Auditoria de credenciais e configurações

### 11.1. Pesquisa de certificados e chaves

Foi realizada uma pesquisa no repositório, excluindo .git, target, node_modules, .secrets e backups, para identificar ficheiros com extensões associadas a certificados, chaves privadas e keystores.

Não foram encontrados ficheiros com as extensões pesquisadas. Este resultado não garante a inexistência de material sensível noutras extensões ou formatos.

### 11.2. Pesquisa de padrões de credenciais

Foi realizada uma pesquisa de padrões associados a passwords, secrets, tokens, API keys, chaves privadas e identificadores de credenciais cloud.

Foram encontrados vários resultados em ficheiros de configuração, código Java e documentação. A revisão demonstrou que a maioria correspondia a nomes de propriedades, variáveis de ambiente, campos DTO, exemplos ou referências documentais, não tendo sido confirmadas como credenciais literais.

Foi identificada uma password literal na propriedade spring.datasource.password do ficheiro user-service/src/main/resources/application.properties.

### 11.3. Remoção da credencial da configuração

A propriedade spring.datasource.password foi removida de application.properties. As restantes configurações do ficheiro foram preservadas.

Antes da alteração foi criada a cópia application.properties.backup-before-secret-removal-20261129.

SHA-256 do ficheiro original e do backup: 2CB579F646DBEF9924A7C6745AA54DB05C41F9EBE285DE1920F4FBB566EEF934.

SHA-256 do ficheiro após a alteração: 2B3ADD685AD982AAB1E10DA7E5DC23C61492DA4C9F9199A7FAB21A0DBF37ACA3.

O valor foi disponibilizado à execução local através da variável SPRING_DATASOURCE_PASSWORD, sem ser apresentado no terminal.

A auditoria posterior confirmou zero ocorrências da propriedade de password literal no ficheiro.

Importante: esta operação removeu a credencial do ficheiro, mas não realizou a rotação da password na base de dados. Se a credencial continuar válida, a sua rotação deverá ser considerada.

### 11.4. Validação das variáveis de ambiente

O segredo JWT foi carregado a partir de user-service/.secrets/jwt_secret.txt para a variável JWT_SECRET da sessão PowerShell.

A validação confirmou que SPRING_DATASOURCE_PASSWORD e JWT_SECRET estavam definidas, sem apresentar os respetivos valores.

### 11.5. Validação Maven

Foi executado o comando .\\mvnw.cmd clean verify a partir do diretório user-service.

Resultado: BUILD SUCCESS.

Foram executados 18 testes, com zero falhas, zero erros e zero testes ignorados.

A compilação Java 21, a validação das três migrações Flyway, a criação do JAR e o repackage do Spring Boot terminaram com sucesso.

### 11.6. Estado da auditoria

| Verificação | Resultado |
|---|---|
| Pesquisa de ficheiros de certificados e chaves | Sem ficheiros correspondentes às extensões pesquisadas |
| Pesquisa de padrões suspeitos | Resultados revistos; uma password literal confirmada |
| Remoção da password literal de application.properties | Concluída |
| Verificação de ausência de password literal | Aprovada |
| Disponibilidade das variáveis de ambiente | Confirmada |
| Testes Maven | 18/18 sem falhas ou erros |
| Rotação da password da base de dados | Pendente de avaliação |

A validação Maven confirma a execução local dos testes e a construção do artefacto. Não representa ainda uma execução de CI no GitHub Actions.
