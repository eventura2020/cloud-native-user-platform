# Segurança da aplicação — BCrypt, JWT e autorização

## 1. Proteção de palavras-passe com BCrypt

### 1.1. Introdução

A proteção das palavras-passe é um dos elementos fundamentais da segurança de qualquer aplicação que implemente autenticação de utilizadores.

A aplicação Cloud Native User Platform utiliza BCrypt para proteger as palavras-passe antes de as armazenar na base de dados PostgreSQL.

O BCrypt é uma função de hashing de palavras-passe concebida para tornar computacionalmente dispendiosa a tentativa de descobrir palavras-passe através de ataques de força bruta.

O objetivo é garantir que a aplicação nunca necessita de armazenar as palavras-passe originais dos utilizadores.

### 1.2. Ficheiro de configuração

Ficheiro:

user-service/src/main/java/com/eventura/userservice/config/PasswordConfig.java

Código implementado:

```java
package com.eventura.userservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

### 1.3. Anotação @Configuration

A anotação @Configuration identifica uma classe como uma classe de configuração Spring.

Permite declarar componentes e definições de Beans que serão geridos pelo container de inversão de controlo (IoC) do Spring.

O container IoC é responsável pela criação, configuração e gestão do ciclo de vida dos objetos que fazem parte do contexto da aplicação.

Neste projeto, PasswordConfig centraliza a configuração do mecanismo utilizado para proteger e verificar palavras-passe.

### 1.4. Anotação @Bean

A anotação @Bean indica que o método produz um objeto que deve ser registado no contexto Spring.

No exemplo:

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

O método passwordEncoder() cria uma instância de BCryptPasswordEncoder e disponibiliza-a através da interface PasswordEncoder.

Isto permite que outros componentes da aplicação recebam o PasswordEncoder através de injeção de dependências, sem terem de criar diretamente uma nova instância.

### 1.5. Interface PasswordEncoder

PasswordEncoder é uma interface do Spring Security que define operações para codificar e verificar palavras-passe.

Entre os seus métodos principais encontram-se:

- encode(rawPassword): produz um hash a partir da palavra-passe original.
- matches(rawPassword, encodedPassword): verifica se uma palavra-passe apresentada corresponde ao hash armazenado.

A utilização de uma interface permite separar a lógica da aplicação da implementação concreta do algoritmo.

Por exemplo, um serviço pode depender de PasswordEncoder sem precisar de conhecer diretamente os detalhes internos do BCrypt.

### 1.6. O que é BCrypt?

BCrypt é um algoritmo de hashing de palavras-passe baseado numa construção criptográfica adaptativa.

Foi concebido para exigir trabalho computacional significativo durante o cálculo de cada hash.

Esta característica dificulta ataques que tentam testar grandes quantidades de palavras-passe até encontrar a correta.

Ao contrário de uma operação de encriptação reversível, o hashing não permite recuperar diretamente a palavra-passe original a partir do resultado.

Características principais:

| Característica | Descrição |
| --- | --- |
| Algoritmo | BCrypt |
| Tipo | Hashing unidirecional e adaptativo |
| Salt | Gerado automaticamente |
| Verificação | Método matches() |
| Recuperação da palavra-passe original | Não é possível através do hash |
| Custo computacional | Configurável |

### 1.7. Diferença entre hashing, encriptação e codificação

Estes três conceitos não devem ser confundidos.

**Hashing:** transforma os dados numa representação através de uma função concebida para não permitir a recuperação direta dos dados originais.

**Encriptação:** transforma os dados utilizando uma chave criptográfica e permite recuperar os dados originais através da operação de desencriptação, quando existe a chave adequada.

**Codificação:** transforma os dados num formato diferente para facilitar a representação ou transmissão. Base64 é um exemplo de codificação, não um mecanismo de proteção criptográfica.

Para palavras-passe, a aplicação utiliza hashing com BCrypt, e não encriptação reversível.

### 1.8. Geração de um hash com encode()

Exemplo conceptual:

```java
String hash = passwordEncoder.encode("MinhaSenha123");
```

O método encode() recebe a palavra-passe original e devolve uma representação BCrypt.

O resultado inclui informação necessária para verificar posteriormente a palavra-passe, incluindo os parâmetros do algoritmo, o salt e o valor de hash.

A palavra-passe original não deve ser armazenada na base de dados nem incluída em logs.

### 1.9. O que é Salt?

Salt é um valor aleatório utilizado durante o processo de hashing.

O BCrypt gera automaticamente um salt para cada operação de codificação e incorpora-o no resultado.

A utilização de salts faz com que duas palavras-passe iguais possam produzir hashes diferentes.

Exemplo conceptual:

```text
Palavra-passe: MinhaSenha123

Hash 1: $...
Hash 2: $...
```

Mesmo que a palavra-passe original seja igual, os resultados podem ser diferentes devido à utilização de salts distintos.

Isto dificulta a utilização de tabelas pré-calculadas para descobrir palavras-passe.

Não é necessário criar ou armazenar separadamente um salt quando se utiliza BCryptPasswordEncoder.

### 1.10. Verificação com matches()

Durante a autenticação, a aplicação precisa de verificar se a palavra-passe apresentada pelo utilizador corresponde ao hash armazenado.

Exemplo:

```java
boolean valid = passwordEncoder.matches(
    "MinhaSenha123",
    hash
);
```

O primeiro argumento corresponde à palavra-passe apresentada.

O segundo argumento corresponde ao hash anteriormente armazenado.

O BCrypt utiliza a informação incorporada no hash para efetuar a verificação.

O resultado é:

- true: a palavra-passe apresentada corresponde ao hash.
- false: a palavra-passe apresentada não corresponde ao hash.

Não devemos utilizar encode() para comparar diretamente dois hashes.

Como o BCrypt utiliza salts, duas codificações da mesma palavra-passe podem produzir resultados diferentes.

A comparação deve ser efetuada através de matches().

### 1.11. Fator de custo do BCrypt

O BCrypt possui um parâmetro denominado strength ou work factor.

Este parâmetro controla o esforço computacional necessário para produzir ou verificar um hash.

Na implementação atual:

```java
return new BCryptPasswordEncoder();
```

Não foi especificado um fator de custo manualmente.

Na implementação do Spring Security utilizada por BCryptPasswordEncoder, o valor predefinido de strength é 10.

O custo aumenta exponencialmente à medida que o strength aumenta.

Um custo mais elevado dificulta ataques de força bruta, mas também aumenta o tempo necessário para processar operações legítimas de autenticação.

Por isso, o fator de custo deve ser avaliado através de testes de desempenho no ambiente onde a aplicação será executada.

### 1.12. Integração com o processo de registo

O fluxo habitual de registo é:

```text
             REGISTO DO UTILIZADOR
                      |
                      v
                 AuthService
                      |
                      v
          PasswordEncoder.encode()
                      |
                      v
            BCryptPasswordEncoder
                      |
                      v
             Hash da palavra-passe
                      |
                      v
                UserRepository
                      |
                      v
                 PostgreSQL
```

Neste fluxo, a palavra-passe recebida deve ser codificada antes de ser persistida.

A base de dados deve armazenar o hash e nunca a palavra-passe original.

A integração concreta deste fluxo será confirmada através da análise de AuthService.java.

### 1.13. Integração com o processo de autenticação

O fluxo habitual de login é:

```text
              LOGIN DO UTILIZADOR
                      |
                      v
                 AuthService
                      |
                      v
               UserRepository
                      |
                      v
              Hash armazenado
                      |
                      v
          PasswordEncoder.matches()
                      |
               +------+------ +
               |             |
            Válida         Inválida
               |             |
               v             v
           Gerar JWT     Rejeitar login
```

O AuthService deverá recuperar o utilizador e verificar a palavra-passe apresentada através de matches().

Se a verificação for bem-sucedida, o processo de autenticação poderá prosseguir para a geração do token JWT.

A implementação concreta será confirmada durante a análise do serviço de autenticação.

### 1.14. Vantagens de BCrypt

- Utiliza hashing unidirecional.
- Gera salts automaticamente.
- Incorpora a informação necessária para a verificação no próprio hash.
- Permite configurar o custo computacional.
- Dificulta ataques de força bruta em comparação com funções de hashing rápidas e genéricas.
- Integra-se com a interface PasswordEncoder do Spring Security.

### 1.15. Limitações e considerações de segurança

A utilização de BCrypt não elimina a necessidade de outras medidas de segurança.

Devem ser consideradas as seguintes práticas:

1. Aplicar uma política adequada de comprimento e qualidade das palavras-passe.
2. Nunca armazenar palavras-passe em texto simples.
3. Nunca registar palavras-passe ou hashes em logs desnecessários.
4. Utilizar HTTPS para proteger as credenciais durante a transmissão.
5. Avaliar o fator de custo através de testes de desempenho.
6. Aplicar mecanismos de limitação de tentativas de autenticação.
7. Proteger o processo de recuperação e alteração de palavras-passe.

### 1.16. Evolução futura: Argon2id

Argon2id é outro algoritmo de hashing de palavras-passe que pode ser considerado numa futura evolução da plataforma.

Permite configurar parâmetros de memória, tempo e paralelismo.

A sua característica de utilização intensiva de memória é relevante para dificultar determinados ataques com hardware especializado.

Uma eventual migração deverá considerar compatibilidade dos hashes existentes, desempenho, dependências e estratégia de atualização.

Não existe atualmente uma alteração da implementação BCrypt para Argon2id neste projeto.

### 1.17. Estado da implementação no projeto

| Elemento | Estado |
| --- | --- |
| PasswordConfig | Implementado |
| PasswordEncoder como Bean Spring | Implementado |
| BCryptPasswordEncoder | Implementado |
| Fator de custo explícito | Não configurado; utiliza o valor predefinido |
| Salt automático | Fornecido pelo BCrypt |
| Integração concreta no AuthService | A confirmar por análise do código |
| Migração para Argon2id | Não implementada; apenas possibilidade futura |

### 1.18. Conclusão

PasswordConfig centraliza a configuração do mecanismo de proteção de palavras-passe da aplicação.

Através do Bean PasswordEncoder, disponibiliza BCryptPasswordEncoder aos componentes que necessitam de codificar ou verificar credenciais.

A utilização de BCrypt permite armazenar hashes em vez de palavras-passe originais, com salts automáticos e um custo computacional configurável.

A integração efetiva com os processos de registo e autenticação será documentada após a análise de AuthService.java.
## 2. Gestão de tokens JWT com JwtService

### 2.1. Introdução

JWT significa JSON Web Token.

É um formato compacto utilizado para transmitir informações entre diferentes componentes de uma aplicação ou entre sistemas.

No contexto da Cloud Native User Platform, JWT é utilizado como mecanismo de autenticação baseado em tokens.

Depois de autenticar um utilizador, a aplicação pode emitir um token que o cliente apresenta nos pedidos seguintes.

O servidor verifica a assinatura e a validade do token antes de estabelecer a identidade autenticada.

A utilização de JWT permite implementar autenticação stateless, na qual a aplicação não necessita de manter uma sessão HTTP tradicional para cada utilizador.

É importante distinguir autenticação de autorização:

- Autenticação: determina a identidade do utilizador.
- Autorização: determina quais os recursos e operações que esse utilizador pode utilizar.

O JWT participa no processo de autenticação. A autorização é complementada pela configuração do Spring Security e pelas authorities associadas ao utilizador.

### 2.2. Localização da classe

Ficheiro:

user-service/src/main/java/com/eventura/userservice/service/JwtService.java

Package:

com.eventura.userservice.service

A classe JwtService centraliza as operações relacionadas com tokens JWT:

- Carregamento do segredo criptográfico.
- Inicialização da chave de assinatura.
- Geração de tokens.
- Extração de informações do token.
- Validação da assinatura e das claims.
- Verificação da expiração.

### 2.3. Código implementado

```java
package com.eventura.userservice.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey secretKey;

    public JwtService() {
        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(loadSecret()));
    }

    private static String loadSecret() {
        String secret = System.getenv("JWT_SECRET");

        if (secret != null && !secret.isBlank()) {
            return secret.trim();
        }

        Path secretPath = Path.of("/run/secrets/jwt_secret");

        try {
            if (Files.isRegularFile(secretPath)) {
                secret = Files.readString(
                        secretPath, StandardCharsets.UTF_8).trim();

                if (!secret.isBlank()) {
                    return secret;
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Não foi possível ler o ficheiro secreto JWT.",
                    exception);
        }

        throw new IllegalStateException(
                "JWT_SECRET não está definida e o ficheiro secreto não está disponível.");
    }

    public String generateToken(String email) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(60, ChronoUnit.MINUTES)))
                .signWith(secretKey)
                .compact();
    }

    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractClaims(token);
            return claims.getSubject() != null
                    && !claims.getSubject().isBlank()
                    && claims.getExpiration() != null
                    && claims.getExpiration().after(new Date());
        } catch (io.jsonwebtoken.JwtException
                 | IllegalArgumentException exception) {
            return false;
        }
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
```
### 2.4. Anotação @Service
A anotação @Service identifica JwtService como um componente de serviço gerido pelo Spring.
@Service
public class JwtService {

O Spring realiza a gestão do ciclo de vida do componente e permite que outras classes obtenham uma referência através de injeção de dependências.

Por exemplo, JwtAuthenticationFilter utiliza JwtService para validar tokens apresentados nos pedidos HTTP.

A utilização desta anotação permite separar a lógica de gestão de tokens da lógica dos controllers e dos filtros HTTP.
### 2.5. Atributo SecretKey
private final SecretKey secretKey;

SecretKey representa a chave criptográfica utilizada para assinar e verificar tokens.

O modificador private impede o acesso direto ao atributo a partir de outras classes.

O modificador final impede que a referência seja substituída depois da inicialização do objeto.

A chave é inicializada no construtor da classe.

A chave não deve ser apresentada em logs, devolvida através de endpoints ou incluída no código-fonte.
### 2.6. Construtor JwtService
public JwtService() {
    this.secretKey = Keys.hmacShaKeyFor(
            Decoders.BASE64.decode(loadSecret()));
}

O construtor executa três operações:
1. Invoca loadSecret() para obter o segredo.
2. Utiliza Decoders.BASE64.decode() para descodificar o conteúdo Base64.
3. Utiliza Keys.hmacShaKeyFor() para criar a chave criptográfica HMAC.
A codificação Base64 representa dados binários através de caracteres textuais. Não constitui encriptação e não protege, por si só, o segredo.

A chave obtida é utilizada nas operações de assinatura e verificação dos tokens.

O algoritmo HMAC suportado é selecionado de acordo com o tamanho da chave.

A inicialização ocorre quando o Spring cria o componente JwtService. Se o segredo não puder ser carregado ou não tiver um tamanho adequado, a inicialização poderá falhar.
### 2.7. Método loadSecret()
private static String loadSecret() {
    String secret = System.getenv("JWT_SECRET");

    if (secret != null && !secret.isBlank()) {
        return secret.trim();
    }

    Path secretPath = Path.of("/run/secrets/jwt_secret");

    try {
        if (Files.isRegularFile(secretPath)) {
            secret = Files.readString(
                    secretPath, StandardCharsets.UTF_8).trim();

            if (!secret.isBlank()) {
                return secret;
            }
        }
    } catch (IOException exception) {
        throw new IllegalStateException(
                "Não foi possível ler o ficheiro secreto JWT.",
                exception);
    }

    throw new IllegalStateException(
            "JWT_SECRET não está definida e o ficheiro secreto não está disponível.");
}

Este método implementa o carregamento seguro do segredo utilizado na assinatura JWT.

A aplicação suporta duas fontes de configuração.
Primeira fonte: variável de ambiente
String secret = System.getenv("JWT_SECRET");

System.getenv() permite obter uma variável de ambiente do sistema operativo ou do ambiente do processo.

A aplicação procura a variável JWT_SECRET.

A condição seguinte verifica se a variável existe e se não contém apenas espaços ou está vazia:
if (secret != null && !secret.isBlank()) {
    return secret.trim();
}

O método trim() remove espaços em branco no início e no fim.

Se a variável estiver disponível, o método devolve imediatamente o seu conteúdo.
Segunda fonte: ficheiro secreto
Path secretPath = Path.of("/run/secrets/jwt_secret");

Se a variável de ambiente não estiver disponível, a aplicação procura o segredo num ficheiro.

O caminho utilizado é:

/run/secrets/jwt_secret

Este caminho corresponde ao local onde o segredo JWT é disponibilizado no container da aplicação.

A instrução:
Files.isRegularFile(secretPath)

verifica se o caminho corresponde a um ficheiro regular.

A leitura é efetuada através de:
Files.readString(secretPath, StandardCharsets.UTF_8).trim();

Files.readString() lê o conteúdo do ficheiro como texto.

StandardCharsets.UTF_8 define explicitamente a codificação utilizada.

O método trim() remove espaços em branco adicionais.

Se o ficheiro existir e contiver um valor não vazio, o segredo é devolvido.
Tratamento de erros
catch (IOException exception) {
    throw new IllegalStateException(
            "Não foi possível ler o ficheiro secreto JWT.",
            exception);
}

IOException representa uma falha relacionada com operações de entrada e saída.

O código converte a exceção numa IllegalStateException, preservando a exceção original como causa.

Se nenhuma das fontes disponibilizar um segredo válido, o método termina com outra IllegalStateException.

Este comportamento é conhecido como fail fast: a aplicação não deve continuar a inicialização sem uma chave necessária para a segurança dos tokens.
Prioridade das fontes
Prioridade    Fonte    Comportamento
1    JWT_SECRET    Utilizada quando existe e não está vazia
2    /run/secrets/jwt_secret    Utilizada quando a variável não está disponível
3    Nenhuma fonte disponível    A inicialização falha


Uma variável de ambiente existente, mas com um valor inválido em Base64, não provoca automaticamente a utilização do ficheiro como alternativa. O erro ocorrerá posteriormente durante a descodificação ou criação da chave.
### 2.8. Gestão de segredos em ambientes Docker e Kubernetes
O caminho /run/secrets/jwt_secret permite disponibilizar o segredo à aplicação através de um ficheiro montado no container.

No ambiente Kubernetes do projeto, o Deployment utiliza um Secret chamado user-service-secrets, montado em /run/secrets.

Esta abordagem evita colocar o segredo diretamente no código Java ou nos manifestos do Deployment.

O mecanismo de carregamento do segredo é independente do fornecedor de infraestrutura.

A aplicação necessita apenas de receber o valor no formato esperado e no caminho configurado.

A proteção de um Kubernetes Secret depende também das permissões RBAC, da configuração do cluster, da proteção do armazenamento e dos mecanismos de gestão de chaves.
### 2.9. Método generateToken()
public String generateToken(String email) {
    Instant now = Instant.now();

    return Jwts.builder()
            .subject(email)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(60, ChronoUnit.MINUTES)))
            .signWith(secretKey)
            .compact();
}

Este método cria um novo token JWT para o email recebido.

O parâmetro email representa a identidade que será colocada na claim subject.
Obtenção da data atual
Instant now = Instant.now();

Instant representa um instante na linha temporal, baseado no relógio UTC.

A variável now é utilizada para calcular as datas de emissão e expiração.
Subject
.subject(email)

A claim sub, denominada subject, identifica o sujeito ao qual o token se refere.

Nesta implementação, o subject corresponde ao email do utilizador.

O email permite posteriormente identificar a conta associada ao token.
Data de emissão
.issuedAt(Date.from(now))

Define a claim iat, correspondente à data de emissão do token.

Date.from() converte o Instant num objeto Date, utilizado pela biblioteca JWT.
Data de expiração
.expiration(Date.from(now.plus(60, ChronoUnit.MINUTES)))

Define a claim exp.

A expiração é calculada adicionando 60 minutos ao instante atual.

A biblioteca utiliza esta informação para rejeitar tokens expirados durante o processamento normal das claims.
Assinatura
.signWith(secretKey)

Assina o token utilizando a chave criptográfica carregada pela classe.

A assinatura permite verificar se o token foi produzido com a chave correspondente e se o conteúdo assinado não foi alterado.

A assinatura não esconde o conteúdo do payload.
Compactação
.compact()

Produz a representação compacta do JWT, normalmente constituída por três partes separadas por pontos.

O resultado é devolvido como String.
### 2.10. Método extractEmail()
public String extractEmail(String token) {
    return extractClaims(token).getSubject();
}

Este método recebe um token JWT e devolve o seu subject.

Primeiro, invoca extractClaims() para analisar o token e verificar a sua assinatura.

Depois, getSubject() obtém o valor da claim sub.

Na implementação atual, esse valor representa o email do utilizador.

Se o token for inválido, malformado ou tiver problemas de assinatura, a análise poderá lançar uma exceção da biblioteca JWT.

O método não transforma automaticamente qualquer token inválido num valor vazio. O tratamento das exceções depende do componente que o invoca.
### 2.11. Método isTokenValid()
public boolean isTokenValid(String token) {
    try {
        Claims claims = extractClaims(token);
        return claims.getSubject() != null
                && !claims.getSubject().isBlank()
                && claims.getExpiration() != null
                && claims.getExpiration().after(new Date());
    } catch (io.jsonwebtoken.JwtException
             | IllegalArgumentException exception) {
        return false;
    }
}

Este método determina se o token pode ser considerado válido segundo as verificações implementadas.

A primeira operação é:
Claims claims = extractClaims(token);

O método obtém as claims depois de analisar o token e verificar a assinatura.

Em seguida, são realizadas verificações adicionais.
Verificação do subject
claims.getSubject() != null

Confirma que existe uma identidade associada ao token.
Verificação de subject não vazio
!claims.getSubject().isBlank()

Impede que um subject vazio ou constituído apenas por espaços seja aceite.
Verificação da existência da expiração
claims.getExpiration() != null

Exige que o token tenha uma data de expiração.
Verificação da expiração
claims.getExpiration().after(new Date())

Compara a data de expiração com a data atual.

Se a expiração for posterior ao momento atual, esta condição será verdadeira.
Tratamento de exceções
catch (io.jsonwebtoken.JwtException
       | IllegalArgumentException exception) {
    return false;
}

JwtException representa erros relacionados com o processamento de tokens JWT.

IllegalArgumentException permite tratar argumentos inválidos durante as operações realizadas.

Quando estas exceções são capturadas, o método devolve false.

A biblioteca JJWT também valida automaticamente determinadas condições temporais durante o processamento das claims, incluindo a expiração quando a claim exp está presente.

A verificação explícita neste método reforça a exigência de que o token tenha uma expiração válida.
### 2.12. Método extractClaims()
private Claims extractClaims(String token) {
    return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
}

Este método é responsável pelo processamento das claims do token.
Criação do parser
Jwts.parser()

Inicia a construção de um parser JWT.
Configuração da chave de verificação
.verifyWith(secretKey)

Indica qual a chave que deve ser utilizada para verificar a assinatura do token.

A chave utilizada é a mesma chave carregada durante a inicialização do serviço.
Construção do parser
.build()

Constrói o parser com a configuração definida.
Análise do token assinado
.parseSignedClaims(token)

Analisa um JWT assinado e verifica a assinatura.

A operação também realiza as validações aplicáveis às claims registadas, incluindo a expiração.

Se o token estiver malformado, a assinatura não corresponder ou existir uma condição temporal inválida, poderá ser lançada uma exceção.
Obtenção do payload
.getPayload()

Devolve as claims contidas no payload do token.

Claims são informações associadas ao sujeito ou ao contexto do token.

Nesta implementação, são utilizadas principalmente as claims subject, issuedAt e expiration.
### 2.13. Estrutura JWT utilizada no projeto
A estrutura conceptual do token é:
HEADER.PAYLOAD.SIGNATURE

Exemplo ilustrativo de conteúdo:

Header:
{
  "alg": "HS256",
  "typ": "JWT"
}

Payload:
{
  "sub": "user@example.com",
  "iat": 1795276800,
  "exp": 1795280400
}

Os valores apresentados são ilustrativos e não representam um token real da aplicação.

O algoritmo indicado no exemplo também não deve ser interpretado como confirmação do algoritmo efetivamente utilizado pelo projeto. O algoritmo depende do tamanho da chave utilizada por Keys.hmacShaKeyFor().
### 2.14. Fluxo de geração de um token
        AuthService
             |
             | generateToken(email)
             v
          JwtService
             |
             v
          loadSecret()
             |
             v
       Carregar segredo
             |
             v
       Descodificar Base64
             |
             v
       Criar SecretKey
             |
             v
       Construir JWT
             |
             v
       Definir subject
             |
             v
       Definir issuedAt
             |
             v
       Definir expiration
             |
             v
       Assinar token
             |
             v
       compact()
             |
             v
        Token JWT

### 2.15. Fluxo de validação de um token
       Pedido HTTP
             |
             v
    Authorization: Bearer
             |
             v
   JwtAuthenticationFilter
             |
             v
      isTokenValid()
             |
             v
       extractClaims()
             |
             v
      Verificar assinatura
             |
             v
      Verificar expiração
             |
             v
      Verificar subject
             |
       +-----+-----+
       |           |
     Válido      Inválido
       |           |
       v           v
    true         false

Este diagrama representa o fluxo conceptual entre os componentes. A implementação concreta do filtro será explicada numa secção própria.
### 2.16. Segurança e boas práticas
A implementação utiliza algumas práticas importantes:
- O segredo não está diretamente codificado na classe.
- Existe suporte para variável de ambiente e ficheiro secreto.
- A chave é mantida num atributo privado e final.
- Os tokens são assinados.
- Existe uma expiração definida.
- A assinatura é verificada durante a análise do token.
- Tokens inválidos são rejeitados pelo método de validação.
- A aplicação não utiliza uma sessão HTTP tradicional para manter o estado de autenticação.
Existem também aspetos que devem ser considerados numa evolução futura:

Gestão e rotação de chaves

A implementação utiliza uma chave carregada durante a inicialização. Não existe atualmente um mecanismo explícito de rotação de chaves ou identificação de versões de chaves.

Revogação de tokens

Não existe nesta classe uma lista de revogação de tokens. Um token válido pode continuar utilizável até expirar, desde que as restantes verificações da aplicação o aceitem.

Claims adicionais

Não estão configuradas explicitamente claims como issuer e audience. A sua utilização poderá ser considerada para cenários com vários serviços ou consumidores.

Validação de identidade

A validação do JWT não substitui a verificação do estado atual da conta na base de dados.

Proteção do segredo

O segredo deve possuir entropia adequada, ser protegido contra acessos não autorizados e nunca ser exposto em logs.

Tempo de vida

O token tem uma duração de 60 minutos. Uma alteração deste valor deverá considerar o equilíbrio entre segurança e experiência do utilizador.
### 2.17. Limitações da implementação atual
Aspeto    Estado
Geração de JWT    Implementada
Assinatura HMAC    Implementada
Verificação de assinatura    Implementada
Claim subject    Implementada
Claim issuedAt    Implementada
Claim expiration    Implementada
Expiração de 60 minutos    Implementada
Carregamento por variável de ambiente    Implementado
Carregamento por ficheiro secreto    Implementado
Rotação de chaves    Não implementada
Revogação explícita de tokens    Não implementada
Claims issuer e audience    Não configuradas explicitamente
Refresh tokens    Não implementados nesta classe


### 2.18. Estado da implementação no projeto
JwtService constitui o componente central de gestão de tokens JWT da Cloud Native User Platform.

A classe implementa a criação de tokens assinados, a extração do subject e a validação da assinatura e das condições de validade.

O segredo pode ser obtido através da variável de ambiente JWT_SECRET ou através do ficheiro /run/secrets/jwt_secret.

A duração dos tokens gerados é de 60 minutos.

A integração com o filtro de autenticação e com o processo de login será explicada nas secções seguintes.
### 2.19. Conclusão
JwtService separa a lógica de gestão de tokens da restante lógica da aplicação.

A classe permite gerar tokens assinados, identificar o sujeito associado e verificar se o token continua válido.

A utilização de uma chave HMAC permite verificar a integridade e autenticidade dos tokens.

A integração com Spring Security é realizada através de outros componentes, nomeadamente JwtAuthenticationFilter e SecurityConfig.

A compreensão desta classe é fundamental para compreender a autenticação stateless implementada na Cloud Native User Platform.

---

# 3. Entidade User, persistência e autorização RBAC

## 3.1. Introdução

A autenticação e a autorização da Cloud Native User Platform dependem de vários componentes que trabalham em conjunto.

O JWT permite identificar o utilizador que apresenta um pedido HTTP. No entanto, a aplicação também precisa de consultar os dados persistidos para confirmar que esse utilizador existe e determinar quais são as suas permissões atuais.

Esta responsabilidade é partilhada por quatro componentes principais:

| Componente | Responsabilidade |
|---|---|
| User | Representa o utilizador e os seus dados persistidos. |
| UserRepository | Permite consultar e atualizar os utilizadores na base de dados. |
| JwtAuthenticationFilter | Interceta pedidos HTTP e estabelece a autenticação a partir do JWT. |
| SecurityConfig | Define as regras de segurança e autorização dos endpoints. |

O objetivo deste capítulo é explicar a integração entre estes componentes, especialmente a utilização da função do utilizador armazenada na base de dados para implementar autorização baseada em funções (RBAC).

## 3.2. Entidade User

### 3.2.1. Localização da classe

Ficheiro:

`user-service/src/main/java/com/eventura/userservice/model/User.java`

A classe User representa um utilizador da aplicação e estabelece o mapeamento entre os objetos Java e a tabela users do PostgreSQL.

A entidade contém os seguintes atributos:

| Atributo | Tipo Java | Finalidade |
|---|---|---|
| id | Long | Identificador único do utilizador. |
| name | String | Nome do utilizador. |
| email | String | Endereço de email utilizado para identificar o utilizador. |
| password | String | Armazenamento do hash da palavra-passe. |
| role | String | Função utilizada no controlo de acesso. |

### 3.2.2. Código implementado

Código analisado no projeto:

```java
package com.eventura.userservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password", length = 255)
    private String password;

    @Column(name = "role", nullable = false, length = 20)
    private String role = "ROLE_USER";

    public User() {
    }

    public User(String name, String email) {
        this.name = name;
        this.email = email;
        this.role = "ROLE_USER";
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
```

### 3.2.3. Anotação @Entity
A anotação @Entity identifica a classe como uma entidade persistente gerida pelo Jakarta Persistence (JPA).

Isto permite que o Hibernate, enquanto implementação de JPA utilizada pelo projeto, faça o mapeamento entre os objetos Java e os registos da base de dados.

Sem esta anotação, a classe não seria reconhecida como uma entidade JPA.
### 3.2.4. Anotação @Table
@Table(name = "users")

Define explicitamente o nome da tabela associada à entidade.

Neste projeto, a entidade User corresponde à tabela users do PostgreSQL.

A utilização de um nome explícito evita depender das convenções automáticas de nomenclatura do ORM.
### 3.2.5. Identificador e geração automática
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

A anotação @Id identifica a chave primária da entidade.

A anotação @GeneratedValue define a estratégia de geração do identificador.

A estratégia GenerationType.IDENTITY delega a geração do valor à base de dados, normalmente através de uma coluna com identidade ou mecanismo equivalente.

Consequentemente, a aplicação não precisa de calcular manualmente o identificador de cada utilizador.

O método getId() permite consultar o identificador, mas a entidade não disponibiliza um método setId().

Esta opção evita que o código de negócio altere diretamente o identificador de uma entidade já criada.
### 3.2.6. Validação do nome
@NotBlank
@Column(nullable = false)
private String name;

Existem duas responsabilidades distintas:
- @NotBlank: valida que o valor não é nulo, vazio ou constituído apenas por espaços em branco, quando a validação Bean Validation é executada.
- @Column(nullable = false): declara que a coluna não deve aceitar valores SQL NULL.
A validação da aplicação melhora a qualidade dos dados recebidos. A restrição da base de dados acrescenta uma proteção ao nível da persistência.
### 3.2.7. Validação e unicidade do email
@NotBlank
@Email
@Column(nullable = false, unique = true)
private String email;

O email desempenha um papel importante na arquitetura de segurança porque é utilizado como identificador do utilizador durante a autenticação.

As anotações têm funções diferentes:
Anotação    Responsabilidade
@NotBlank    Impede valores vazios ou constituídos apenas por espaços.
@Email    Verifica o formato esperado de um endereço de email.
nullable = false    Declara que a coluna não deve aceitar NULL.
unique = true    Declara que o valor deve ser único na tabela.


A restrição de unicidade é particularmente importante porque o método findByEmail() pressupõe que a pesquisa por email identifica um único utilizador.

A anotação @Email não garante, por si só, que o endereço existe ou que pertence realmente à pessoa que o forneceu. A confirmação da posse de um endereço exigiria um mecanismo adicional, como verificação por email.
### 3.2.8. Armazenamento da palavra-passe
@Column(name = "password", length = 255)
private String password;

O atributo password armazena o resultado do processo de hashing da palavra-passe.

Na implementação atual, o projeto utiliza BCryptPasswordEncoder.

A palavra-passe original não deve ser armazenada diretamente na base de dados.

O processo esperado é:
1. O utilizador fornece uma palavra-passe durante o registo.
2. A aplicação recebe o valor original.
3. O PasswordEncoder gera um hash BCrypt.
4. O hash é persistido no atributo password.
5. Durante o login, o PasswordEncoder compara a palavra-passe fornecida com o hash armazenado através de matches().
O parâmetro length = 255 define o comprimento mapeado para a coluna.

Os hashes BCrypt tradicionais possuem normalmente 60 caracteres. A dimensão declarada permite acomodar esse formato e oferece margem para outros formatos de hash, caso a estratégia de armazenamento evolua.

Importante: aumentar o comprimento da coluna não significa que a palavra-passe esteja encriptada. O mecanismo utilizado é hashing, conforme explicado no capítulo 1.
### 3.2.9. Atributo role e função predefinida
@Column(name = "role", nullable = false, length = 20)
private String role = "ROLE_USER";

O atributo role representa a função atribuída ao utilizador.

O projeto utiliza o modelo Role-Based Access Control (RBAC), no qual as permissões são associadas a funções.

As funções atualmente relevantes para a aplicação são:
Função    Significado
ROLE_USER    Utilizador normal.
ROLE_ADMIN    Administrador.


A função predefinida é ROLE_USER.

Esta decisão segue o princípio do menor privilégio: um utilizador recém-criado não deve receber permissões administrativas automaticamente.

A coluna possui ainda as seguintes propriedades:
- name = "role": define o nome da coluna.
- nullable = false: exige um valor não nulo.
- length = 20: define o comprimento mapeado.
### 3.2.10. Construtores da entidade
A entidade disponibiliza dois construtores:
public User() {
}

O construtor sem argumentos é necessário para a utilização normal da entidade pelo JPA.

O segundo construtor permite criar um utilizador com nome e email:
public User(String name, String email) {
    this.name = name;
    this.email = email;
    this.role = "ROLE_USER";
}

Este construtor atribui explicitamente ROLE_USER.

A função também possui um valor inicial na declaração do atributo:
private String role = "ROLE_USER";

Assim, a função predefinida está presente tanto na inicialização do atributo como no construtor com parâmetros.

Esta implementação não substitui a necessidade de controlar as alterações de função através da lógica de negócio e das regras de autorização.
### 3.2.11. Getters e setters
A entidade disponibiliza métodos para consultar e modificar os seus atributos.

Exemplos:
public String getEmail() {
    return email;
}

public void setEmail(String email) {
    this.email = email;
}

public String getRole() {
    return role;
}

public void setRole(String role) {
    this.role = role;
}

O método getRole() é especialmente importante para o processo de autorização porque permite ao filtro JWT recuperar a função persistida do utilizador.

O método setRole() permite alterar a função no objeto Java. A persistência dessa alteração depende do contexto JPA ou de uma operação explícita de atualização.
## 3.3. UserRepository
### 3.3.1. Localização e responsabilidade
Ficheiro:

user-service/src/main/java/com/eventura/userservice/repository/UserRepository.java

O UserRepository é a camada de acesso aos dados dos utilizadores.

A interface estende JpaRepository<User, Long>, herdando operações de persistência e consulta disponibilizadas pelo Spring Data JPA.
public interface UserRepository extends JpaRepository<User, Long> {

Os parâmetros indicam:
- User: tipo da entidade gerida pelo repositório.
- Long: tipo do identificador da entidade.
A interface não necessita de implementar manualmente as operações CRUD herdadas.
### 3.3.2. Código implementado
package com.eventura.userservice.repository;

import com.eventura.userservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    long countByRole(String role);

    @Modifying
    @Query("UPDATE User u SET u.role = :role WHERE u.id = :id")
    int updateRoleById(
            @Param("id") Long id,
            @Param("role") String role
    );
}

### 3.3.3. Método findByEmail()
Optional<User> findByEmail(String email);

O Spring Data JPA interpreta o nome do método e constrói a consulta correspondente à propriedade email da entidade User.

O método procura um utilizador através do endereço de email.

O resultado é representado por Optional<User>.

Esta estrutura permite distinguir duas situações:
- Existe um utilizador com o email fornecido.
- Não existe nenhum utilizador com esse email.
No filtro JWT, esta distinção é importante porque um token válido não deve ser suficiente para autenticar uma identidade que já não corresponde a um utilizador existente na base de dados.
### 3.3.4. Método countByRole()
long countByRole(String role);

Este método permite contar quantos utilizadores possuem determinada função.

Exemplo conceptual:
long administrators = userRepository.countByRole("ROLE_ADMIN");

O resultado representa a quantidade de utilizadores com a função ROLE_ADMIN.

Pode ser útil em operações administrativas, verificações de consistência ou estatísticas internas.

O método não altera os registos da base de dados.
### 3.3.5. Método updateRoleById()
@Modifying
@Query("UPDATE User u SET u.role = :role WHERE u.id = :id")
int updateRoleById(
        @Param("id") Long id,
        @Param("role") String role
);

Este método permite atualizar diretamente a função de um utilizador através do respetivo identificador.

A consulta utiliza JPQL, que trabalha com a entidade e os seus atributos Java, em vez de utilizar diretamente os nomes físicos das tabelas e colunas SQL.

Interpretação:
Elemento    Significado
@Query    Define a consulta JPQL.
UPDATE User u    Atualiza entidades User, identificadas pelo alias u.
SET u.role = :role    Atribui o valor recebido ao atributo role.
WHERE u.id = :id    Limita a atualização ao utilizador identificado.
@Param("role")    Associa o parâmetro Java role ao parâmetro JPQL.
@Param("id")    Associa o parâmetro Java id ao parâmetro JPQL.
@Modifying    Indica que a consulta modifica dados.
int    Devolve a quantidade de registos afetados.


Exemplo conceptual:
userRepository.updateRoleById(15L, "ROLE_ADMIN");

A operação tenta atribuir ROLE_ADMIN ao utilizador com identificador 15.

Se o utilizador existir e a atualização for executada com sucesso, o resultado normalmente será 1.

Se nenhum registo corresponder ao identificador, o resultado será 0.
Consideração transacional
As consultas de atualização através de @Modifying devem ser executadas dentro de uma transação.

O serviço que invoca este método deve assegurar a gestão transacional apropriada, por exemplo através de @Transactional.

Também é importante considerar que uma consulta JPQL de atualização em massa não sincroniza automaticamente todas as entidades que possam já estar carregadas no contexto de persistência.

Como o método não declara clearAutomatically = true nem flushAutomatically = true, a gestão do contexto de persistência deve ser considerada na camada de serviço.

Estas observações são importantes para evitar inconsistências entre os objetos Java mantidos em memória e os dados efetivamente atualizados na base de dados.
## 3.4. Integração entre UserRepository e JwtAuthenticationFilter
### 3.4.1. Responsabilidade do filtro
O JwtAuthenticationFilter é responsável por analisar os pedidos HTTP que contêm um token Bearer e estabelecer a autenticação no contexto do Spring Security.

O filtro utiliza duas dependências:
private final JwtService jwtService;
private final UserRepository userRepository;

O JwtService é responsável pela validação e interpretação do JWT.

O UserRepository permite consultar o utilizador correspondente à identidade extraída do token.
### 3.4.2. Recuperação do cabeçalho Authorization
O filtro começa por obter o cabeçalho HTTP:
String authorizationHeader = request.getHeader("Authorization");

Um pedido autenticado utiliza normalmente o seguinte formato:
Authorization: Bearer <token>

O filtro verifica se o cabeçalho existe e se começa com o prefixo Bearer.

Se o cabeçalho estiver ausente ou não utilizar esse formato, o filtro permite que o pedido continue na cadeia:
if (authorizationHeader == null
        || !authorizationHeader.startsWith("Bearer ")) {
    filterChain.doFilter(request, response);
    return;
}

Isto não significa que o pedido foi autorizado.

Significa apenas que este filtro não encontrou um token Bearer para processar. As regras definidas em SecurityConfig continuam a determinar se o endpoint pode ser acedido.
### 3.4.3. Extração do token
String token = authorizationHeader.substring(7);

O prefixo Bearer  contém sete caracteres.

O método substring(7) remove esse prefixo e obtém o conteúdo do token JWT.
### 3.4.4. Validação do JWT
if (!jwtService.isTokenValid(token)) {
    SecurityContextHolder.clearContext();
    response.sendError(
            HttpServletResponse.SC_UNAUTHORIZED,
            "Token JWT invalido ou expirado");
    return;
}

Antes de estabelecer uma autenticação, o filtro solicita ao JwtService que valide o token.

Se o token não for válido:
1. O contexto de segurança é limpo.
2. A aplicação devolve HTTP 401 Unauthorized.
3. O processamento do pedido é interrompido através de return.
A validação do token é uma etapa obrigatória antes da utilização da identidade nele representada.
### 3.4.5. Extração do email
String email = jwtService.extractEmail(token);

Depois da validação, o filtro extrai o email associado ao subject do JWT.

Este valor é utilizado como identificador para consultar a base de dados.

O JWT identifica o sujeito do pedido, mas o filtro não utiliza exclusivamente os dados do token para determinar a função atual do utilizador.
### 3.4.6. Consulta à base de dados
Optional<User> optionalUser = userRepository.findByEmail(email);

O repositório procura o utilizador através do email extraído do token.

O resultado é um Optional<User>.

Se não existir um utilizador correspondente:
if (optionalUser.isEmpty()) {
    SecurityContextHolder.clearContext();
    response.sendError(
            HttpServletResponse.SC_UNAUTHORIZED,
            "Utilizador nao encontrado");
    return;
}

O filtro limpa o contexto de segurança e devolve HTTP 401.

Esta verificação permite que a aplicação rejeite tokens cuja identidade já não corresponde a um utilizador existente na base de dados.
### 3.4.7. Recuperação do utilizador
Quando a consulta encontra um registo:
User user = optionalUser.get();

A variável user passa a representar a entidade recuperada.

A aplicação pode agora consultar os atributos persistidos, incluindo o email e a função atual.
### 3.4.8. Criação da autenticação Spring Security
UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority(user.getRole())));

Este código cria o objeto de autenticação utilizado pelo Spring Security.

Os argumentos representam:
Argumento    Valor    Significado
Principal    user.getEmail()    Identidade do utilizador autenticado.
Credentials    null    Não é necessário transportar a palavra-passe nesta autenticação JWT.
Authorities    Lista de SimpleGrantedAuthority    Permissões associadas ao utilizador.


A autoridade é criada a partir de:
new SimpleGrantedAuthority(user.getRole())

Se a entidade possuir a função ROLE_ADMIN, o Spring Security recebe essa autoridade.

Se possuir ROLE_USER, recebe a autoridade correspondente.

A função é obtida da base de dados no momento em que o pedido é processado.
### 3.4.9. Detalhes do pedido
authentication.setDetails(
        new WebAuthenticationDetailsSource()
                .buildDetails(request));

Esta instrução associa detalhes do pedido HTTP ao objeto de autenticação.

A classe WebAuthenticationDetailsSource constrói os detalhes a partir do pedido recebido.

Estes detalhes podem incluir informação como o endereço remoto e o identificador da sessão HTTP, quando aplicável.

A sua inclusão não altera a função nem as permissões do utilizador.
### 3.4.10. Atualização do SecurityContextHolder
SecurityContextHolder.getContext()
        .setAuthentication(authentication);

Depois de criar o objeto de autenticação, o filtro coloca-o no contexto de segurança.

O SecurityContextHolder disponibiliza ao Spring Security a identidade e as autoridades associadas ao pedido em processamento.

A partir deste momento, os mecanismos de autorização podem avaliar as regras configuradas para o endpoint solicitado.
### 3.4.11. Tratamento de exceções
O filtro trata as seguintes exceções:
} catch (JwtException | IllegalArgumentException exception) {
    SecurityContextHolder.clearContext();
    response.sendError(
            HttpServletResponse.SC_UNAUTHORIZED,
            "Token JWT invalido ou expirado");
    return;
}

As exceções tratadas incluem problemas relacionados com o processamento JWT e argumentos inválidos.

Quando ocorre uma destas exceções, o filtro:
1. Limpa o contexto de segurança.
2. Devolve HTTP 401.
3. Interrompe o processamento do pedido.
O tratamento não captura indiscriminadamente todas as exceções da aplicação. Por exemplo, uma falha de infraestrutura ou uma indisponibilidade da base de dados não deve ser automaticamente interpretada como um token inválido.
### 3.4.12. Continuação da cadeia de filtros
Quando o processamento termina sem rejeição:
filterChain.doFilter(request, response);

O pedido continua para os restantes filtros da cadeia Spring Security.

A autorização do endpoint será avaliada de acordo com as regras configuradas em SecurityConfig.
## 3.5. Análise da configuração SecurityConfig
### 3.5.1. Localização
Ficheiro:

user-service/src/main/java/com/eventura/userservice/config/SecurityConfig.java

Esta classe define a cadeia de segurança HTTP da aplicação.

É responsável por estabelecer:
- A criação do filtro JWT.
- A política de sessões.
- O tratamento de falhas de autenticação.
- Os endpoints públicos.
- Os endpoints administrativos.
- A exigência de autenticação para os restantes pedidos.
- A posição do filtro JWT na cadeia Spring Security.
### 3.5.2. Código implementado
package com.eventura.userservice.config;

import com.eventura.userservice.repository.UserRepository;
import com.eventura.userservice.service.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {
        return new JwtAuthenticationFilter(jwtService, userRepository);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {

        AuthenticationEntryPoint authenticationEntryPoint =
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/error", "/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

### 3.5.3. Anotação @Configuration
@Configuration
public class SecurityConfig {

Identifica a classe como uma classe de configuração Spring.

Permite declarar componentes e configurações que serão geridos pelo contexto da aplicação.
### 3.5.4. Criação do filtro JWT através de @Bean
@Bean
public JwtAuthenticationFilter jwtAuthenticationFilter(
        JwtService jwtService,
        UserRepository userRepository) {
    return new JwtAuthenticationFilter(jwtService, userRepository);
}

O método declara o filtro JWT como um bean Spring.

As dependências são fornecidas pelo mecanismo de injeção de dependências:
- JwtService;
- UserRepository.
O filtro é criado com as duas dependências necessárias para validar tokens e recuperar utilizadores.
### 3.5.5. SecurityFilterChain
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {

A SecurityFilterChain representa a configuração da segurança HTTP.

O método recebe o objeto HttpSecurity, utilizado para definir o comportamento de segurança, e o filtro JWT criado anteriormente.
### 3.5.6. AuthenticationEntryPoint e HTTP 401
AuthenticationEntryPoint authenticationEntryPoint =
        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

O AuthenticationEntryPoint define a resposta utilizada quando o Spring Security precisa de iniciar o tratamento de uma falha de autenticação.

Neste projeto, foi configurado o estado HTTP 401 Unauthorized.

Isto permite apresentar uma resposta de não autenticado quando um pedido protegido não possui uma autenticação válida.
### 3.5.7. Desativação do CSRF
.csrf(csrf -> csrf.disable())

CSRF significa Cross-Site Request Forgery.

O mecanismo de proteção CSRF é particularmente relevante em aplicações nas quais o navegador envia automaticamente credenciais, por exemplo através de cookies de sessão.

A aplicação utiliza autenticação stateless baseada em tokens Bearer enviados explicitamente no cabeçalho Authorization.

Neste modelo de API, a proteção CSRF pode ser desativada, desde que a aplicação não passe a depender de credenciais enviadas automaticamente pelo navegador, como cookies de autenticação, sem uma estratégia adequada de proteção.

A decisão deve ser revista se o modelo de autenticação evoluir.
### 3.5.8. SessionCreationPolicy.STATELESS
.sessionManagement(session -> session
        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

Define que a aplicação não deve utilizar sessões HTTP para manter o estado de autenticação entre pedidos.

Cada pedido protegido deve apresentar o respetivo token JWT.

O filtro valida o token e estabelece novamente o contexto de segurança durante o processamento do pedido.

Esta abordagem é adequada ao modelo de autenticação stateless utilizado na Cloud Native User Platform.
### 3.5.9. Endpoints públicos
.requestMatchers(
        "/api/auth/**",
        "/error",
        "/actuator/health",
        "/actuator/health/**"
).permitAll()

A aplicação permite o acesso sem autenticação aos seguintes caminhos:
Endpoint    Finalidade
/api/auth/**    Operações de autenticação, como registo e login.
/error    Tratamento de erros da aplicação.
/actuator/health    Estado de saúde da aplicação.
/actuator/health/**    Subcaminhos associados ao endpoint de health.


A exposição do health endpoint permite que mecanismos externos, como Kubernetes, consultem o estado de saúde da aplicação.

A utilização de permitAll() significa que a regra de autorização não exige um utilizador autenticado para esses caminhos.

Contudo, não significa que o filtro JWT deixe de ser executado.

Se um pedido a um endpoint público incluir um token Bearer inválido, o filtro poderá rejeitá-lo antes de a regra permitAll() ser avaliada.
### 3.5.10. Proteção dos endpoints administrativos
.requestMatchers("/api/admin/**").hasRole("ADMIN")

Esta regra protege os endpoints cujo caminho começa por /api/admin/.

O método hasRole("ADMIN") verifica a autoridade correspondente a ROLE_ADMIN.

O Spring Security acrescenta automaticamente o prefixo ROLE_ ao argumento de hasRole().

Por isso, a autoridade criada pelo filtro:
new SimpleGrantedAuthority("ROLE_ADMIN")

corresponde à regra:
.hasRole("ADMIN")

Esta correspondência é fundamental para que o controlo RBAC funcione corretamente.
### 3.5.11. Autenticação obrigatória para os restantes endpoints
.anyRequest().authenticated()

Qualquer pedido que não tenha sido abrangido pelas regras anteriores exige autenticação.

Assim, os endpoints que não são públicos nem estão sujeitos a uma regra administrativa específica não ficam automaticamente acessíveis a visitantes anónimos.
### 3.5.12. Posicionamento do filtro JWT
.addFilterBefore(
        jwtAuthenticationFilter,
        UsernamePasswordAuthenticationFilter.class);

Esta configuração adiciona o filtro JWT antes do UsernamePasswordAuthenticationFilter na cadeia de filtros Spring Security.

O objetivo é permitir que o JWT seja processado e que o contexto de autenticação seja estabelecido antes da avaliação das regras de autorização aplicáveis ao pedido.
### 3.5.13. Construção da cadeia de segurança
return http.build();

Finaliza a configuração do objeto HttpSecurity e constrói a SecurityFilterChain utilizada pela aplicação.
## 3.6. Fluxo integrado de autenticação e autorização
### 3.6.1. Visão geral
A arquitetura implementada combina três fontes de informação:
1. O JWT apresentado pelo cliente.
2. Os dados persistidos na tabela users.
3. As regras de autorização definidas no Spring Security.
O token fornece a identidade que será validada.

A base de dados permite confirmar a existência do utilizador e recuperar a sua função atual.

O Spring Security utiliza a autenticação e as autoridades estabelecidas pelo filtro para decidir se o pedido pode aceder ao recurso solicitado.
### 3.6.2. Fluxo de um pedido autenticado
Cliente
   |
   | HTTP Request
   | Authorization: Bearer <JWT>
   v
SecurityFilterChain
   |
   v
JwtAuthenticationFilter
   |
   | Extrai o token
   v
JwtService
   |
   | Valida assinatura e validade
   | Extrai o email
   v
UserRepository
   |
   | findByEmail(email)
   v
PostgreSQL
   |
   | Devolve o registo do utilizador
   v
Entidade User
   |
   | Recupera user.getRole()
   v
SimpleGrantedAuthority
   |
   v
UsernamePasswordAuthenticationToken
   |
   v
SecurityContextHolder
   |
   v
Regras de autorização
   |
   +---- Endpoint público
   |
   +---- Endpoint autenticado
   |
   +---- Endpoint administrativo
   |
   v
Controller

### 3.6.3. Exemplo: utilizador normal
Considere-se um utilizador cuja função persistida é:
ROLE_USER

Depois da validação do JWT, o filtro recupera o utilizador e cria a autoridade ROLE_USER.

Se esse utilizador tentar aceder a um endpoint protegido por:
.requestMatchers("/api/admin/**").hasRole("ADMIN")

a autoridade ROLE_USER não satisfaz a condição administrativa.

O utilizador não possui a permissão exigida.
### 3.6.4. Exemplo: administrador
Considere-se um utilizador cuja função persistida é:
ROLE_ADMIN

O filtro cria a autoridade correspondente:
new SimpleGrantedAuthority("ROLE_ADMIN")

Quando o pedido chega à regra:
.requestMatchers("/api/admin/**").hasRole("ADMIN")

a autoridade corresponde à permissão exigida.

O administrador pode aceder ao endpoint, desde que as restantes condições do pedido sejam satisfeitas.
### 3.6.5. Diferença entre autenticação e autorização
É importante distinguir estes dois conceitos.
Conceito    Pergunta respondida    Componente principal
Autenticação    Quem está a fazer o pedido?    JwtAuthenticationFilter e JwtService.
Autorização    O que pode fazer esse utilizador?    SecurityConfig e autoridades Spring Security.


Um JWT válido permite estabelecer uma identidade autenticada, mas não concede automaticamente acesso a todos os recursos.

A autorização depende das regras configuradas e das autoridades associadas ao utilizador.
## 3.7. Decisão arquitetural: recuperar a função na base de dados
Uma decisão importante da implementação é recuperar a função do utilizador diretamente da base de dados durante o processamento de cada pedido que apresenta um token Bearer válido.

O filtro executa:
Optional<User> optionalUser = userRepository.findByEmail(email);

E depois:
user.getRole()

Vantagem: utilização da função atual
Considere-se o seguinte cenário:
1. Um utilizador possui ROLE_USER.
2. Recebe um token JWT válido.
3. Um administrador altera a sua função para ROLE_ADMIN.
4. O utilizador realiza um novo pedido com o token anterior.
5. O filtro consulta novamente a base de dados.
6. A aplicação recupera a função ROLE_ADMIN.
Desta forma, a autorização utiliza a função atualmente persistida, e não uma função antiga que pudesse estar representada num token anteriormente emitido.

O cenário inverso também é possível: se um administrador perder a função administrativa na base de dados, os pedidos seguintes passam a utilizar a função atualizada.
Custo: consulta à base de dados
Esta abordagem também possui um custo.

Cada pedido que apresenta um token Bearer válido necessita de consultar o repositório para recuperar o utilizador.

Consequências possíveis:
- Aumento do número de consultas PostgreSQL.
- Maior latência por pedido.
- Dependência da disponibilidade da base de dados durante a autenticação.
- Maior carga sobre o serviço de persistência.
Em sistemas de maior escala, pode ser necessário avaliar mecanismos de cache ou outras estratégias de gestão de identidade e permissões.

Qualquer otimização deve preservar uma política clara de atualização e invalidação das permissões.
## 3.8. Considerações de segurança e limitações identificadas
### 3.8.1. Utilizador inexistente
A implementação verifica se o email extraído do token corresponde a um utilizador persistido.

Se não existir correspondência, o filtro devolve HTTP 401.

Isto evita estabelecer autenticação para uma identidade que já não possui um registo correspondente na aplicação.
### 3.8.2. Função recuperada da base de dados
A função utilizada para construir a autoridade é obtida através da entidade User.

Esta decisão permite refletir alterações de função nos pedidos seguintes sem depender exclusivamente de claims de autorização presentes num token antigo.
### 3.8.3. Ausência de estado da conta
A entidade User atualmente não possui um atributo como enabled, active ou equivalente.

O filtro também não implementa uma verificação do estado da conta.

Consequentemente, o código analisado confirma a existência do utilizador, mas não verifica se a conta foi desativada por uma operação administrativa.

Uma evolução futura poderá incluir um estado explícito da conta e uma verificação antes da criação da autenticação.
### 3.8.4. Dependência da base de dados
A autenticação JWT implementada depende de uma consulta ao UserRepository para recuperar a entidade e a função.

Se a base de dados estiver indisponível, o filtro não conseguirá concluir normalmente esta etapa.

Esta dependência deve ser considerada no desenho de disponibilidade e observabilidade do serviço.
### 3.8.5. Gestão transacional da atualização de funções
O método updateRoleById() utiliza @Modifying e executa uma consulta JPQL de atualização.

A camada de serviço deve assegurar a execução dentro de uma transação.

Também deve considerar a sincronização do contexto de persistência, uma vez que as atualizações em massa não atualizam automaticamente todas as entidades que possam estar carregadas em memória.
### 3.8.6. Validação das funções recebidas
O método setRole() aceita uma String.

O código apresentado não contém, na própria entidade, uma validação que limite os valores possíveis a ROLE_USER e ROLE_ADMIN.

A lógica de negócio responsável por alterar funções deve validar os valores permitidos e impedir que utilizadores sem autorização possam atribuir privilégios administrativos.

A atribuição de ROLE_ADMIN deve ser protegida por uma operação administrativa devidamente autorizada.
### 3.8.7. Ausência de gestão de sessão persistente
A configuração utiliza SessionCreationPolicy.STATELESS.

O contexto de autenticação é estabelecido durante o processamento do pedido e não depende de uma sessão HTTP persistente.

A aplicação também não implementa, nestes componentes, um mecanismo explícito de revogação individual de tokens.

A gestão de expiração e outras limitações do JWT encontram-se explicadas no capítulo 2.
## 3.9. Boas práticas e possíveis evoluções
As seguintes melhorias podem ser consideradas numa evolução futura:
Área    Possível melhoria    Objetivo
Estado da conta    Adicionar enabled ou active    Permitir bloquear contas sem as eliminar.
Funções    Validar os valores permitidos    Impedir atribuições de funções inválidas.
RBAC    Centralizar operações administrativas    Proteger alterações de privilégios.
Persistência    Rever a gestão transacional    Evitar inconsistências nas atualizações.
Performance    Avaliar cache de utilizadores e funções    Reduzir consultas repetidas à base de dados.
Auditoria    Registar alterações de funções    Identificar quem alterou permissões e quando.
Segurança    Implementar política de revogação de tokens    Permitir invalidar tokens antes da expiração.


Estas possibilidades representam melhorias futuras. Não devem ser interpretadas como funcionalidades já implementadas no código analisado.
## 3.10. Estado da implementação no projeto
A análise dos ficheiros User.java, UserRepository.java, JwtAuthenticationFilter.java e SecurityConfig.java confirma o seguinte estado:
Funcionalidade    Estado
Entidade User mapeada para a tabela users    Implementada
Identificador automático    Implementado
Validação do nome    Declarada
Validação do email    Declarada
Restrição de unicidade do email    Declarada
Armazenamento do hash da palavra-passe    Implementado em integração com BCrypt
Função predefinida ROLE_USER    Implementada
Pesquisa de utilizador por email    Implementada
Contagem de utilizadores por função    Implementada
Atualização de função por identificador    Implementada
Extração do token Bearer    Implementada
Validação do JWT no filtro    Implementada
Recuperação do utilizador na base de dados    Implementada
Recuperação da função atual    Implementada
Criação de SimpleGrantedAuthority    Implementada
Estabelecimento do SecurityContextHolder    Implementado
Endpoints de autenticação públicos    Configurados
Health endpoints públicos    Configurados
Proteção dos endpoints administrativos    Configurada
Política stateless    Configurada
Verificação do estado enabled da conta    Não implementada nestes componentes
Cache de utilizadores e funções    Não implementada nestes componentes
Auditoria específica de alterações de funções    Não demonstrada nestes componentes


## 3.11. Conclusão
A entidade User, o UserRepository, o JwtAuthenticationFilter e o SecurityConfig constituem partes complementares da arquitetura de segurança da Cloud Native User Platform.

A entidade representa os dados persistidos do utilizador.

O repositório permite consultar e atualizar esses dados.

O filtro JWT valida o token, recupera a identidade e consulta a base de dados para obter a função atual.

A configuração Spring Security utiliza a autenticação estabelecida e aplica as regras de autorização definidas para os diferentes endpoints.

A integração permite separar claramente a identidade do utilizador, a persistência dos seus dados e as regras de acesso aos recursos da aplicação.

Um dos aspetos mais importantes desta implementação é a utilização da função atualmente persistida na base de dados durante a criação das autoridades Spring Security.

Esta decisão permite que alterações de privilégios sejam refletidas nos pedidos seguintes, sem depender exclusivamente da informação de autorização eventualmente existente num token antigo.

Com este capítulo fica documentada a ligação entre a gestão de utilizadores, a persistência, a autenticação JWT e a autorização RBAC.
