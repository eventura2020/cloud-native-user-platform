# Cloud Native User Platform — Documentação Técnica

## 1. Introdução

Este diretório contém a documentação técnica do projeto Cloud Native User Platform.

O objetivo é registar a arquitetura, implementação, configuração, segurança,
containerização, orquestração, testes, decisões técnicas e procedimentos de
troubleshooting.

A documentação acompanha a evolução do projeto e serve como referência para
estudo, validação técnica e demonstração de práticas DevOps e Cloud Native.

## 2. Arquitetura

| Documento | Descrição |
|---|---|
| [Visão geral da arquitetura](architecture/architecture-overview.md) | Arquitetura global, componentes, comunicação e decisões técnicas |

## 3. Aplicação

| Documento | Descrição |
|---|---|
| [Spring Boot User Service](application/spring-boot-user-service.md) | Estrutura da aplicação, camadas, endpoints e configuração |

## 4. Base de dados

| Documento | Descrição |
|---|---|
| [PostgreSQL e Flyway](database/postgresql-flyway.md) | Configuração da base de dados, persistência e migrações |

## 5. Segurança

| Documento | Descrição |
|---|---|
| [JWT, BCrypt e autorização](security/jwt-bcrypt-authorization.md) | Autenticação, autorização, roles e proteção de credenciais |
| [Filtro de autenticação JWT](security/jwt-authentication-filter.md) | Processamento de tokens Bearer e integração com Spring Security |

## 6. Docker

| Documento | Descrição |
|---|---|
| [Containerização Docker](docker/docker-containerization.md) | Dockerfile, Docker Compose, imagens, containers e hardening |

## 7. Kubernetes

| Documento | Descrição |
|---|---|
| [Deployment Kubernetes](kubernetes/kubernetes-deployment.md) | Namespace, Deployment, Service, Pods, probes e Secrets |
| [Metrics Server](kubernetes/metrics-server.md) | Instalação, configuração e recolha de métricas |
| [HPA e autoscaling](kubernetes/hpa-autoscaling.md) | Escalabilidade horizontal, métricas CPU e testes de carga |

## 8. Testes

| Documento | Descrição |
|---|---|
| [Estratégia de testes](testing/testing-strategy.md) | Testes unitários, testes de integração e validação funcional |

## 9. Troubleshooting

| Documento | Descrição |
|---|---|
| [Troubleshooting](troubleshooting/troubleshooting.md) | Problemas encontrados, diagnóstico, causas identificadas e soluções |

## 10. Princípios de documentação

A documentação deve respeitar os seguintes princípios:

1. Registar comandos efetivamente executados.
2. Preservar outputs relevantes como evidência.
3. Explicar o objetivo de cada procedimento.
4. Distinguir factos confirmados de hipóteses.
5. Documentar erros, diagnósticos e respetivas correções.
6. Registar decisões técnicas e respetivas justificações.
7. Não incluir passwords, tokens, chaves privadas ou outros secrets.
8. Atualizar os documentos quando a implementação mudar.

## 11. Estrutura do projeto

A documentação está organizada por áreas funcionais:

```text
docs/
├── README.md
├── architecture/
├── application/
├── database/
├── security/
├── docker/
├── kubernetes/
├── testing/
└── troubleshooting/
```

Os manifestos Kubernetes permanecem em k8s/, enquanto o código da aplicação
permanece em user-service/.
Projeto: Cloud Native User Platform
Contexto: Estudo DevOps, Cloud Native e preparação de PoC técnica
Última atualização: 26 de novembro de 2026

## 12. Diário cronológico de execução

| Documento | Descrição |
|---|---|
| [Diário de execução](project-execution-log.md) | Registo cronológico de comandos, resultados, erros, correções e decisões técnicas |
