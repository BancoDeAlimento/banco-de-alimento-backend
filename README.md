# Banco de Alimentos do Recife - Backend

API REST do projeto **Banco de Alimentos do Recife**, feita com Java e Spring Boot. Projeto final da Residência Porto Digital - SENAC com a Capgemini (3º período).

O frontend (Angular) fica em outro repositório: [banco-de-alimento-frontend](https://github.com/BancoDeAlimento/banco-de-alimento-frontend)

API publicada (Render): https://banco-de-alimento-backend.onrender.com/api (teste em [/api/impacto](https://banco-de-alimento-backend.onrender.com/api/impacto))

Site publicado (frontend): https://banco-de-alimento-frontend.vercel.app

## Sobre o projeto

**Nome do projeto:** Banco de Alimentos do Recife.

**Proposta:** o Banco de Alimentos conecta quem tem alimentos para doar com quem precisa receber. A ideia é facilitar o cadastro das doações e o controle do que está disponível, evitando desperdício.

**Objetivo desta aplicação:** disponibilizar a API REST que o frontend Angular consome. Ela recebe pedidos de alimento, doações e pré-cadastros de entidades, devolve o código de acompanhamento do pedido e o indicador de impacto, e oferece rotas internas para a equipe fazer a triagem.

### Funcionalidades

- [x] Cadastro e consulta de solicitações de alimentos por código
- [x] Cadastro público de doações
- [x] Pré-cadastro de entidades
- [x] Indicador de impacto configurável para demonstração
- [x] Rotas internas de triagem e administração (protegidas por autenticação e perfil)
- [x] Consentimento da LGPD obrigatório e CPF/NIS guardados cifrados
- [x] Limite de requisições por IP e erros no formato `application/problem+json`
- [x] Auditoria das ações da equipe
- [ ] Controle de estoque e distribuição de alimentos (etapa futura)

## Integrantes

| Nome completo | Área |
|---|---|
| Allany Dias | Frontend |
| Vinicius Nascimento | Frontend |
| Mayara Marina | Frontend |
| Victoria Soares | Backend |
| Luiz Gabriel | Backend |
| Filipe Gabriel | Backend |


## Tecnologias

| Tecnologia | Versão |
|---|---|
| Java (JDK) | 21 |
| Spring Boot | 4.1.0 |
| Maven | via Maven Wrapper (`mvnw`) |
| Spring Web | incluído no Spring Boot |
| Spring Data JPA | incluído no Spring Boot |
| Bean Validation | incluído no Spring Boot |
| H2 Database | incluído no Spring Boot (versão gerenciada pelo Spring Boot 4.1.0) |
| Spring Security Crypto | incluído no Spring Boot (apenas BCrypt para senhas da equipe; não ativa o Spring Security) |
| JUnit / Spring Boot Test | incluído no Spring Boot (testes automatizados) |
| Docker | imagens `eclipse-temurin:21` (build e execução), usado no deploy |
| Hospedagem | Render (backend) |

## Pré-requisitos

- Java 21 instalado. Para conferir, rode `java -version`
- Git

Não precisa instalar Maven nem banco de dados. O Maven Wrapper vem no projeto e o H2 roda dentro da aplicação.

## Como rodar

1. Clone o repositório:

   ```bash
   git clone https://github.com/BancoDeAlimento/banco-de-alimento-backend.git
   cd banco-de-alimento-backend
   ```

2. Rode a aplicação:

   ```bash
   # Linux e Mac
   ./mvnw spring-boot:run

   # Windows
   mvnw.cmd spring-boot:run
   ```

3. A API sobe em `http://localhost:8080` (as rotas ficam sob `/api`). Para conferir, abra `http://localhost:8080/api/impacto` no navegador: deve aparecer `{"totalKg":143817}`.

No perfil padrão (`dev`) não é preciso configurar nada: banco H2 em arquivo, chave de criptografia de desenvolvimento e CORS liberado para `http://localhost:4200`. Para rodar os testes: `./mvnw clean verify` (Linux/macOS) ou `mvnw.cmd clean verify` (Windows).

## Como rodar o projeto completo (backend + frontend)

Para ver a aplicação funcionando de ponta a ponta na sua máquina, suba primeiro o backend e depois o frontend, em dois terminais.

**Pré-requisitos extras para o frontend:** Node.js 24 (LTS) e Angular CLI (`npm install -g @angular/cli`).

1. **Terminal 1 — backend** (neste repositório):

   ```bash
   ./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
   ```

   Aguarde a mensagem de que a aplicação iniciou. A API fica em `http://localhost:8080/api`.

2. **Terminal 2 — frontend** (repositório [banco-de-alimento-frontend](https://github.com/BancoDeAlimento/banco-de-alimento-frontend)):

   ```bash
   git clone https://github.com/BancoDeAlimento/banco-de-alimento-frontend.git
   cd banco-de-alimento-frontend
   npm install
   ng serve
   ```

3. Abra `http://localhost:4200`. O frontend de desenvolvimento já aponta para `http://localhost:8080` (arquivo `src/environments/environment.development.ts`), então não é preciso mudar nada.
4. Teste a integração: preencha "Quero doar" ou "Preciso de alimento" e confira, na aba Network do navegador, a requisição para `http://localhost:8080/api/...` e a resposta `201`.

## Banco de dados

Utilizamos o **H2** no ambiente de desenvolvimento. O perfil `dev` está configurado em `src/main/resources/application-dev.properties` para persistir dados no diretório local `./data/`, que não deve ser versionado. Os dados **não são apagados automaticamente** ao encerrar a aplicação. Para os testes, aplica-se a configuração de banco específica do ambiente de teste.

> **Atualizou o código e deu erro ao subir ou ao ler dados antigos?** O contrato mudou (faixas de idade, doações, entidades) e o banco local pode ter o formato anterior. Em desenvolvimento, apague a pasta `data/` com a aplicação parada; ela é recriada na próxima execução.

## Endpoints

Todas as rotas ficam sob o prefixo **`/api`** (`server.servlet.context-path`). URL base local: `http://localhost:8080/api`.

### Públicos

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/pedidos` | Cria solicitação de alimentos e devolve o código de acompanhamento |
| GET | `/api/pedidos/{codigo}` | Consulta o andamento de uma solicitação pelo código |
| POST | `/api/doacoes` | Registra uma doação |
| POST | `/api/entidades` | Faz o pré-cadastro de uma OSC ou cozinha solidária |
| GET | `/api/impacto` | Retorna o indicador de impacto configurado para o MVP |

### Internos (exigem autenticação Basic e perfil adequado)

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/equipe/pedidos` | Lista e filtra solicitações |
| GET | `/api/equipe/pedidos/{id}` | Detalha solicitação |
| PATCH | `/api/equipe/pedidos/{id}` | Atualiza atendimento |
| POST | `/api/equipe/pedidos/{id}/cadunico/verificar` | Registra verificação administrativa |
| POST | `/api/equipe/usuarios` | Cadastra usuário da equipe |
| GET | `/api/equipe/usuarios` | Lista usuários da equipe |
| PATCH | `/api/equipe/usuarios/{id}/ativo` | Ativa ou desativa usuário |
| GET | `/api/equipe/auditoria` | Consulta auditoria |

Usuário inicial da equipe: criado na primeira execução com `app.bootstrap.admin-email` e `app.bootstrap.admin-senha` (variáveis `APP_BOOTSTRAP_ADMINEMAIL` e `APP_BOOTSTRAP_ADMINSENHA`). Se nenhuma senha for informada, uma senha aleatória é gerada e aparece **uma única vez** no log de inicialização.

## Contrato dos endpoints públicos

Corpo em JSON (`Content-Type: application/json`). Os valores de enum devem ser exatamente os listados (maiúsculas, com sublinhado); qualquer outro valor resulta em 400.

**Consentimento LGPD:** os três formulários precisam enviar `"consentimentoLgpd": true`. Sem isso a API responde 400 com erro no campo `consentimentoLgpd`.

### `POST /api/pedidos`

| Campo | Tipo | Obrigatório | Observação |
|---|---|---|---|
| `nomeOuApelido` | texto, até 120 | sim | Como a pessoa quer ser chamada |
| `bairroOuReferencia` | texto, até 200 | sim | Bairro, região ou ponto de referência |
| `numPessoas` | inteiro de 1 a 30 | sim | Quantas pessoas dependem do pedido. Para "5 ou mais", enviar 5 |
| `faixaIdade` | enum | não | `ATE_11`, `DE_12_A_17`, `DE_18_A_59`, `A_PARTIR_60` |
| `contato` | texto, até 120 | não | **Enviar junto com `tipoContato`, ou omitir os dois** |
| `tipoContato` | enum | não | `TELEFONE`, `WHATSAPP`, `RECADO_CRAS_ENTIDADE` (neste caso `contato` guarda o nome do CRAS/entidade) |
| `cpf`, `nis` | texto, até 20 | não | Nunca bloqueiam o pedido. São guardados cifrados e não aparecem em nenhuma resposta |
| `cadunico` | enum | não | `SIM`, `NAO`, `NAO_SEI` |
| `preenchidoPor` | texto, até 120 | não | Atendimento assistido: nome do CRAS, Centro POP ou entidade |
| `consentimentoLgpd` | booleano | sim | Deve ser `true` |

Exemplo:

```json
{
  "nomeOuApelido": "Zé",
  "bairroOuReferencia": "Perto do mercado do Ibura",
  "numPessoas": 4,
  "faixaIdade": "DE_18_A_59",
  "contato": "81 99999-0000",
  "tipoContato": "TELEFONE",
  "cadunico": "NAO_SEI",
  "consentimentoLgpd": true
}
```

Resposta `201`:

```json
{
  "codigo": "K7M29QXA",
  "codigoExibicao": "K7M2-9QXA",
  "status": "RECEBIDO",
  "mensagem": "..."
}
```

Mostre `codigoExibicao` para a pessoa. O código tem 8 caracteres, sem caracteres ambíguos (0, O, 1, I, L). A consulta aceita o código em minúsculas e com ou sem hífen.

### `GET /api/pedidos/{codigo}`

Resposta `200`, sem nenhum dado pessoal:

```json
{
  "codigo": "K7M29QXA",
  "status": "RECEBIDO",
  "pontoRetirada": null,
  "atualizadoEm": "2026-11-20T14:30:00Z"
}
```

`status`: `RECEBIDO`, `EM_ANALISE`, `AGUARDANDO_RETIRADA`, `RETIRADO` ou `CANCELADO`. Código inexistente responde `404` genérico, sem confirmar se algo existe.

### `POST /api/doacoes`

| Campo | Tipo | Obrigatório | Observação |
|---|---|---|---|
| `nomeDoador` | texto, até 120 | sim | |
| `tipoDoador` | enum | sim | `PESSOA_FISICA`, `EMPRESA`, `FEIRA` |
| `contato` | texto, até 120 | sim | Telefone para combinar a entrega ou coleta |
| `descricaoAlimentos` | texto, até 500 | sim | |
| `quantidadeAproximada` | texto, até 100 | não | Texto livre, por exemplo `"30 kg"` ou `"10 caixas"` |
| `formaEntrega` | enum | sim | `LEVA_AO_BANCO` ou `PRECISA_COLETA` |
| `bairroOuLocal` | texto, até 200 | não | Recomendado quando `PRECISA_COLETA` |
| `observacoes` | texto, até 500 | não | |
| `consentimentoLgpd` | booleano | sim | Deve ser `true` |

Resposta `201`: `{ "id": 1, "mensagem": "..." }`. A resposta não devolve dados do doador.

### `POST /api/entidades`

| Campo | Tipo | Obrigatório | Observação |
|---|---|---|---|
| `nome` | texto, até 150 | sim | |
| `tipo` | enum | sim | `OSC` ou `COZINHA_SOLIDARIA` |
| `documento` | texto, até 30 | não | CNPJ ou CPF, com ou sem pontuação. Aceita o CNPJ alfanumérico (com letras). Se vier, os dígitos verificadores são conferidos |
| `contato` | texto, até 120 | sim | |
| `bairro` | texto, até 120 | sim | |
| `anoInicio` | inteiro de 1900 a 2100 | não | Não pode ser no futuro |
| `descricaoAtividades` | texto, até 500 | não | |
| `consentimentoLgpd` | booleano | sim | Deve ser `true` |

Resposta `201`: `{ "id": 1, "mensagem": "..." }`. O cadastro nasce com status `PENDENTE`. Documento repetido **não recusa** o cadastro: ele é marcado para revisão da equipe, e a resposta é idêntica para não revelar quem já está cadastrado.

### Erros

A API retorna erros no formato `application/problem+json`.

| Status | Quando | Observação |
|---|---|---|
| 400 | Campo inválido ou ausente, JSON malformado, enum desconhecido, documento inválido | Erros de validação trazem o mapa `erros` (campo → mensagem) |
| 401 | Rota interna sem credenciais válidas | |
| 403 | Rota interna com perfil sem permissão, ou origem CORS não permitida | |
| 404 | Código de pedido inexistente | Mesma resposta para qualquer código |
| 429 | Limite de requisições por IP excedido | Cabeçalho `Retry-After: 60`. Mostrar "aguarde um minuto" |

Exemplo de 400 com validação:

```json
{
  "status": 400,
  "detail": "Há campos inválidos na requisição.",
  "erros": {
    "nomeOuApelido": "Informe seu nome ou apelido.",
    "consentimentoLgpd": "Informe a concordância sobre o uso dos dados."
  }
}
```

Limites por IP e por minuto (configuráveis): 10 criações (`POST`), 30 consultas e 120 requisições da equipe.

### Indicador de impacto

`GET /api/impacto` devolve `{ "totalKg": 143817 }` a partir de `app.impacto.total-kg`, configurado para demonstração. O valor **não deve ser apresentado como estatística oficial** sem validação da equipe responsável.

## Como o frontend se comunica com o backend

Resumo do fluxo: a pessoa preenche a tela no Angular → o frontend envia uma requisição HTTP com corpo JSON para a API (`HttpClient`) → o backend valida, grava no banco e responde em JSON → o frontend mostra o resultado (código do pedido, confirmação ou mensagem de erro).

Endpoints que o frontend usa hoje:

| Tela do frontend | Endpoint | O que a tela mostra da resposta |
|---|---|---|
| Início (contador de alimentos movimentados) | `GET /api/impacto` | `totalKg` |
| Pedir alimento (passo 7) | `POST /api/pedidos` | tela "Pedido enviado" com o `codigoExibicao` |
| Quero doar | `POST /api/doacoes` | confirmação da oferta |
| Cadastro de entidade | `POST /api/entidades` | confirmação do pré-cadastro |

`GET /api/pedidos/{codigo}` já existe na API, mas o frontend ainda não tem a tela de acompanhamento. Os endpoints `/api/equipe/**` são internos e não são usados pelo frontend atual.

O frontend em Angular roda em `http://localhost:4200` e chama a API em `http://localhost:8080/api` usando requisições HTTP (`HttpClient`). Os dados mostrados na tela vêm das respostas JSON dos endpoints acima.

O backend permite CORS para os endpoints públicos de pedidos, doações, entidades e impacto somente a partir da origem `http://localhost:4200` por padrão. É possível alterá-la com a variável `APP_CORS_ALLOWED_ORIGIN`, que aceita várias origens separadas por vírgula (sem barra no final). Os endpoints administrativos não estão incluídos nessa liberação. CORS não substitui autenticação nem autorização.

Para testar a integração real, execute o Angular em `http://localhost:4200` e verifique as requisições na aba Network do navegador. Para testar somente o preflight de `POST /doacoes`, use:

```bash
curl -i -X OPTIONS http://localhost:8080/api/doacoes -H "Origin: http://localhost:4200" -H "Access-Control-Request-Method: POST" -H "Access-Control-Request-Headers: content-type"
```

Execute `./mvnw clean verify` no Linux/macOS ou `mvnw.cmd clean verify` no Windows para executar a suíte de testes antes do Pull Request.

## Deploy no Render (demonstração)

O projeto traz um `Dockerfile`. No Render: **New → Web Service**, conecte o repositório, branch `main`, ambiente **Docker**, plano **Free**. Em *Health Check Path* use `/api/impacto`.

Variáveis de ambiente:

| Variável | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `APP_SEGURANCA_CHAVECRIPTOGRAFIA` | Chave Base64 de 32 bytes (veja abaixo). **Obrigatória** |
| `APP_CORS_ALLOWED_ORIGIN` | URL do frontend publicado, com `https://` e sem barra no final. Aceita várias, separadas por vírgula |
| `APP_BOOTSTRAP_ADMINEMAIL` e `APP_BOOTSTRAP_ADMINSENHA` | Administrador inicial (opcional; sem senha, uma aleatória aparece uma vez no log) |
| `APP_DADOS_DEMONSTRACAO` | `true` para criar pedidos, doações e entidades de exemplo ao iniciar (opcional) |

Gerar a chave no PowerShell:

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

Pontos de atenção:

- O perfil `prod` usa **H2 em memória**: os dados somem a cada reinício ou novo deploy. Serve para demonstração. Para guardar dados de verdade seria preciso trocar por um banco externo (por exemplo PostgreSQL).
- No plano gratuito o serviço é suspenso após cerca de 15 minutos sem tráfego, e a primeira requisição depois disso demora cerca de um minuto. Acesse a URL antes de uma apresentação.
- A autenticação das rotas da equipe é HTTP Basic: use somente por HTTPS (o Render já fornece).
- Depois de publicar, confira `https://SEU-SERVICO.onrender.com/api/impacto` e teste um `POST /api/pedidos` pelo Postman.
- O limite de requisições é por IP. O perfil `prod` ativa `server.forward-headers-strategy=native` para enxergar o IP real atrás do proxy; vale testar de duas redes diferentes depois do deploy.

## Como contribuir

### Branches

- A branch principal é a `main`, e ela deve estar sempre atualizada com o que foi entregue. Ela é protegida: ninguém dá push direto nela.
- Nome da branch: `bda-<número do card>-<função>`, tudo minúsculo e separado por hífen.
  - Exemplo: `bda-5-cadastro-doacao`
- Uma branch por card do Jira. Depois do merge, a branch pode ser apagada. Não criar branch à toa.
- **O Pull Request da branch do card vai sempre para a `develop`, nunca direto para a `main`.** Da `develop` o código segue para a `main` em outro Pull Request.

### Commits

Sempre em português, no formato `tipo: o que foi feito`:

| Tipo | Quando usar | Exemplo |
|---|---|---|
| `feat:` | funcionalidade nova | `feat: cria endpoint de cadastro de doação` |
| `fix:` | correção de erro | `fix: corrige validação da data de validade` |
| `docs:` | documentação | `docs: atualiza tabela de endpoints` |

Depois dos dois pontos, tudo minúsculo, com o verbo no presente ("cria", "corrige", "atualiza") e a mensagem curta.

### Atualizar o local com o remoto

Sempre puxar as atualizações do remoto **antes de começar a trabalhar** e **antes de abrir o PR**:

```bash
git fetch --all        # baixa as atualizações de todas as branches
git checkout develop
git pull               # atualiza a develop local
git checkout bda-5-cadastro-doacao
git merge develop      # traz as novidades da develop pra sua branch
```

### Pull Request

- O título segue o mesmo padrão dos commits. Exemplo: `feat: cria endpoint de cadastro de doação`
- A descrição segue este modelo:

```
## O que foi feito
(explique em poucas linhas)

## Card do Jira
BDA-

## Como testar
(passo a passo curto pra conferir)

## Checklist
- [ ] O PR está apontando para a `develop` (não para a `main`)
- [ ] Atualizei minha branch com a `develop` (`git fetch --all` e `git merge develop`)
- [ ] O projeto roda sem erro
- [ ] Os commits seguem o padrão (`feat:`, `fix:`, `docs:`) em português
- [ ] Atualizei o README, se mudei endpoint ou tela
```

- O PR precisa de aprovação antes do merge.
