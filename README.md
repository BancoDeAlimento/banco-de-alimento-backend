# Banco de Alimentos do Recife - Frontend

Interface web do projeto Banco de Alimentos do Recife, feita com Angular. Projeto final da Residência Porto Digital - SENAC com a Capgemini (3º período).

A API (Java + Spring Boot) fica em outro repositório: [banco-de-alimento-backend](https://github.com/BancoDeAlimento/banco-de-alimento-backend)

Site publicado: https://banco-de-alimento-frontend.vercel.app

## Sobre o projeto

**Nome do projeto:** Banco de Alimentos do Recife.

**Proposta:** o Banco de Alimentos conecta quem tem alimentos para doar com quem precisa receber. A ideia é facilitar o cadastro das doações e o controle do que está disponível, evitando desperdício.

**Objetivo desta aplicação:** oferecer a interface web em que as pessoas pedem alimento, oferecem doações e entidades se pré-cadastram. Todos os dados mostrados e enviados passam pela API do backend (Java + Spring Boot).

O frontend é o Banco de Alimentos do Recife: um serviço público ligado à Secretaria de Assistência Social e Combate à Fome. As telas foram pensadas para qualquer pessoa usar, com texto grande, botão "Ouvir" (leitura em voz alta) e aviso quando a internet cai.

## Funcionalidades

- [x] Tela de início, com as opções "Quero ajudar" e "Preciso de alimento"
- [x] Tela "Quero ajudar"
- [x] Formulário de doação ("Quero doar"), com validação dos campos e envio para a API
- [x] Cadastro de entidade, com validação dos campos (inclusive dos dígitos do CPF e do CNPJ) e envio para a API
- [x] Pedir alimento, em 7 passos (nome, idade, pessoas, local, contato, documento e CadÚnico), com envio para a API e tela "Pedido enviado" que mostra o código de atendimento devolvido pelo backend
- [x] Contador de alimentos movimentados, vindo da API
- [x] Caixa de consentimento da LGPD nos três formulários: sem marcar, o envio não sai
- [x] Mensagens de erro claras: sem internet, muitas tentativas, dados inválidos (no campo certo) e falha do servidor
- [x] Botão "Ouvir", que lê o texto da tela em voz alta
- [x] Faixa de aviso quando a internet cai
- [x] Páginas "Em breve" e "Página não encontrada"
- [x] PWA: app instalável, com manifesto e service worker
- [x] Layout de desktop: início, "Quero ajudar", "Preciso de alimento" e "Quero doar"
- [x] Layout de desktop dos passos do pedido, "Pedido enviado" e "Cadastro de entidade"

## Integrantes

| Nome completo | Área |
| --- | --- |
| Allany Dias | Frontend |
| Vinicius Nascimento | Frontend |
| Mayara Marina | Frontend |
| Victoria Soares | Backend |
| Luiz Gabriel | Backend |
| Filipe Gabriel | Backend |

## Tecnologias

| Tecnologia | Versão |
| --- | --- |
| Angular | 22.2.4 (Angular CLI 22.2.5) |
| @angular/service-worker | 22.2.4 (PWA) |
| Node.js | 24 (LTS) |
| npm | 11, vem junto com o Node.js |
| TypeScript | 6.0.3, instalado com o Angular |
| RxJS | 7.8.2 |
| Testes | Vitest 5.1.0, rodado pelo `ng test` |
| Backend | Java 21, Spring Boot 4.1.0, Maven (Maven Wrapper) e banco H2 (detalhes no repositório do backend) |
| Hospedagem | Vercel (frontend) e Render (backend) |

## Pré-requisitos

- Node.js 24 (LTS). Para conferir, rode `node -v`
- Angular CLI: `npm install -g @angular/cli`
- Git
- Um backend para o frontend conversar: o publicado no Render (não precisa instalar nada) ou o seu próprio, rodando em `http://localhost:8080` (veja a seção "Como rodar o backend localmente" abaixo)

## Como rodar

```bash
git clone https://github.com/BancoDeAlimento/banco-de-alimento-frontend.git
cd banco-de-alimento-frontend
npm install
ng serve
```

Abra http://localhost:4200 no navegador.

Por padrão o `ng serve` procura o backend em `http://localhost:8080`. Para usar o backend publicado no Render, troque temporariamente o `apiUrl` em `src/environments/environment.development.ts` por `https://banco-de-alimento-backend.onrender.com`. **Não faça commit dessa troca**: antes de commitar, rode `git restore src/environments/environment.development.ts`.

O Render pode estar "dormindo". Se a primeira chamada demorar (até cerca de 1 minuto), é ele acordando.

### Como rodar o backend localmente

Para rodar o projeto completo na sua máquina, suba o backend antes do frontend (em outro terminal). Precisa de Java 21 (`java -version`) e Git; Maven e banco de dados não precisam ser instalados.

```bash
git clone https://github.com/BancoDeAlimento/banco-de-alimento-backend.git
cd banco-de-alimento-backend
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080/api` (confira em `http://localhost:8080/api/impacto`). No perfil padrão não é preciso configurar nada: o CORS já libera `http://localhost:4200`, que é onde o `ng serve` roda. Os detalhes (endpoints, banco H2, variáveis de ambiente) estão no README do repositório do backend.

Com o backend no ar, volte ao terminal do frontend, rode `ng serve` e abra http://localhost:4200. Para conferir a integração, preencha "Quero doar" e veja, na aba Network do navegador, o `POST http://localhost:8080/api/doacoes` com resposta `201`.

### Portas usadas

| Porta | Uso |
| --- | --- |
| 4200 | `ng serve` (desenvolvimento, sem PWA) |
| 8080 | backend (Spring Boot), quando rodado localmente |
| 8081 | build de produção, para testar o PWA |

### Outros comandos

| Comando | Para que serve |
| --- | --- |
| `ng build` | gera a versão de produção na pasta `dist/` |
| `ng test --watch=false` | roda os testes uma vez |
| `ng test` | roda os testes e fica observando as mudanças |

Antes de abrir um Pull Request, rode `ng build` e `ng test --watch=false`: os dois precisam passar.

## Estrutura de pastas

```
public/
├── icons/                          ícones do PWA, favicons e apple-touch-icon
└── manifest.webmanifest            manifesto do PWA
ngsw-config.json                    cache do service worker
src/
├── app/
│   ├── paginas/                    uma pasta por grupo de telas
│   │   ├── entrada/                inicio.ts, quero-ajudar.ts
│   │   ├── doacao/                 quero-doar.ts, cadastro-entidade.ts
│   │   ├── pedir-alimento/         preciso-de-alimento.ts, passo-1 a passo-7,
│   │   │                           passo-layout.ts, pedido-enviado.ts, pedido.service.ts
│   │   └── erro/                   em-breve.ts, nao-encontrada.ts
│   ├── compartilhado/              o que as telas reaproveitam
│   │   ├── componentes/
│   │   │   ├── layout/             tela (topo, navegação, título, botão "Ouvir" e conteúdo)
│   │   │   ├── formulario/         campo-texto, grupo-opcoes
│   │   │   └── aviso, botao-falar, cartao-link, icone, sem-internet
│   │   ├── servicos/               envio, impacto, leitura-em-voz-alta
│   │   └── utilitarios/            telefone e documento (validação)
│   ├── app.config.ts               configurações do app (rotas, HttpClient e service worker)
│   ├── app.routes.ts               rotas
│   └── app.ts / app.html           componente raiz
├── environments/                   endereço da API por ambiente
├── index.html
└── styles.css                      cores, medidas e fontes globais (variáveis CSS)
```

Regras para o código:

- Tela nova: em `paginas/`, na pasta do grupo dela.
- Algo que mais de uma tela usa: em `compartilhado/`.
- Imports sempre por caminho relativo (`../../compartilhado/...`). Ao mover um arquivo, rode `ng build` para achar os imports que ficaram velhos.
- Nomes sem repetição: a pasta é o grupo e o arquivo é a peça (nada de `tela/tela.ts`).
- CSS separado do TypeScript: cada componente tem o CSS em um arquivo próprio, ao lado do `.ts`, com `styleUrl: './nome.css'`. Não use `styles` inline.
- CSS mobile first: o estilo base é o do celular e o desktop (`@media (min-width: 64rem)`) fica no fim do arquivo, seguindo o Figma.

## Telas e rotas

As rotas ficam em `src/app/app.routes.ts`, carregadas sob demanda (`loadComponent`). Todas têm título da aba no formato `Nome da tela | Banco de Alimentos do Recife`.

| Rota | Tela |
| --- | --- |
| `/` | Início |
| `/quero-ajudar` | Quero ajudar |
| `/preciso-de-alimento` | Preciso de alimento |
| `/pedir-alimento/passo-1` a `/pedir-alimento/passo-7` | Pedir alimento, em 7 passos (nome, idade, pessoas, local, contato, documento e CadÚnico) |
| `/pedido-enviado` | Pedido enviado, com o código de atendimento |
| `/quero-doar` | Quero doar |
| `/cadastro-entidade` | Cadastro de entidade |
| `/em-breve` | Em breve (telas que ainda não foram desenhadas) |
| `**` | Página não encontrada (precisa ser sempre a última rota) |

## PWA

O app é instalável e abre offline. O manifesto fica em `public/manifest.webmanifest`, os ícones em `public/icons/` e a configuração de cache em `ngsw-config.json`. O service worker é registrado em `app.config.ts` com `provideServiceWorker`.

O service worker só funciona no build de produção, não no `ng serve`. Para testar:

```bash
ng build
npx http-server -p 8081 -c-1 dist/banco-de-alimento-frontend/browser
```

Abra http://localhost:8081 (a 8080 é do backend). No Chrome, em DevTools → Aplicativo, confira o manifesto e o service worker. A instalação no celular exige HTTPS.

## Ambientes

O endereço da API fica em `src/environments/`:

| Arquivo | Quando é usado | `apiUrl` |
| --- | --- | --- |
| `environment.development.ts` | `ng serve` (desenvolvimento) | `http://localhost:8080` |
| `environment.ts` | `ng build` (produção, Vercel) | `https://banco-de-alimento-backend.onrender.com` |

Não coloque senha, token nem chave nesses arquivos: eles vão para o repositório.

## Como o frontend se comunica com o backend

O frontend chama a API usando o `HttpClient` do Angular (`provideHttpClient()` em `app.config.ts`). Os envios passam todos pelo `EnvioService` (`compartilhado/servicos/envio.service.ts`) e o contador pelo `ImpactoService`. Se a API estiver desligada, a tela mostra uma mensagem clara em vez de um número falso.

| Tela | Endpoint | Situação |
| --- | --- | --- |
| Início (contador de alimentos movimentados) | `GET /api/impacto` | integrado |
| Quero doar | `POST /api/doacoes` | integrado |
| Cadastro de entidade | `POST /api/entidades` | integrado |
| Pedir alimento (passo 7) | `POST /api/pedidos` | integrado, a tela "Pedido enviado" mostra o `codigoExibicao` |

Os nomes dos campos e os valores aceitos seguem o contrato descrito no README do backend. Exemplo, no cadastro de entidade: `nome`, `tipo` (`OSC` ou `COZINHA_SOLIDARIA`), `documento` (CNPJ ou CPF, opcional), `contato`, `bairro`, `anoInicio`, `descricaoAtividades` e `consentimentoLgpd`.

Os três formulários mandam `consentimentoLgpd` com o valor da caixa que a pessoa marcou. O backend recusa o envio se ele não for `true`. No pedido, a conversão das respostas da tela para os valores da API (por exemplo, "5+" vira `5` e "18 a 59 anos" vira `DE_18_A_59`) fica em `PedidoService.corpoDoPedido`.

### Como a tela trata as respostas

| Resposta da API | O que a pessoa vê |
| --- | --- |
| `201` | Tela de confirmação ("Oferta enviada" ou "Pré-cadastro enviado") |
| `400` com erros por campo | A mensagem do backend aparece dentro do campo certo, em vermelho |
| `400` com "Documento inválido" | A mensagem aparece no campo CNPJ ou CPF, com orientação para conferir o número ou deixar em branco |
| `400` sem campos (por exemplo, CPF com tamanho errado) | "Confira os dados", com o texto que o backend devolveu |
| `429` (limite de criações por minuto) | "Muitas tentativas seguidas", pedindo para aguardar um minuto |
| Sem internet | "Você está sem internet", com os dados mantidos na tela |
| Outros erros | "Não conseguimos enviar", com os dados mantidos e o botão "Tentar de novo" |

### CORS

O navegador só aceita a resposta se o backend liberar a origem do frontend. A variável `APP_CORS_ALLOWED_ORIGIN` do backend no Render tem as origens `https://banco-de-alimento-frontend.vercel.app` e `http://localhost:4200`, separadas por vírgula, sem espaço e sem barra no final.

## Pendências conhecidas

- O passo 6 do pedido só pergunta se a pessoa tem documento, sem pedir o número. Por isso `cpf` e `nis` não são enviados (a API aceita sem eles).
- Quem escolhe "deixem recado" no passo 5 não informa o nome do CRAS ou da entidade. O pedido vai com o texto "CRAS ou entidade mais próxima" e o tipo `RECADO_CRAS_ENTIDADE`.
- Falta a tela para acompanhar o pedido pelo código (a API já tem `GET /api/pedidos/{codigo}`).
- `href="#contato"` em "Contato e endereço" é provisório (falta a página de contato).
- "Sou produtor rural" e "Conhecer o Banco" levam para `/em-breve`.

## Como contribuir

### Branches

- A branch principal é a `main`, e ela deve estar sempre atualizada com o que foi entregue. Ela é protegida: ninguém dá push direto nela.
- Nome da branch: `bda-<número do card>-<função>`, tudo minúsculo e separado por hífen.
  - Exemplo: `bda-21-integra-envio`
- Uma branch por card do Jira. Depois do merge, a branch pode ser apagada. Não criar branch à toa.
- O Pull Request da branch do card vai para a `develop`. Da `develop` o código segue para a `main` em outro Pull Request.

### Commits

Sempre em português, no formato `tipo: o que foi feito`:

| Tipo | Quando usar | Exemplo |
| --- | --- | --- |
| `feat:` | funcionalidade nova | `feat: integra formulário de doação com a api` |
| `fix:` | correção de erro | `fix: corrige o foco do campo de telefone` |
| `docs:` | documentação | `docs: atualiza readme com a integração da api` |

Depois dos dois pontos, tudo minúsculo, com o verbo no presente ("cria", "corrige", "atualiza") e a mensagem curta.

### Atualizar o local com o remoto

Sempre puxar as atualizações do remoto **antes de começar a trabalhar** e **antes de abrir o PR**:

```bash
git fetch --all        # baixa as atualizações de todas as branches
git checkout develop
git pull               # atualiza a develop local
git checkout bda-21-integra-envio
git merge develop      # traz as novidades da develop pra sua branch
```

### Pull Request

- O título segue o mesmo padrão dos commits. Exemplo: `feat: integra formulário de doação com a api`
- A descrição segue este modelo:

```
## O que foi feito
(explique em poucas linhas)

## Card do Jira
BDA-

## Como testar
(passo a passo curto pra conferir)

## Checklist
- [ ] Atualizei minha branch com a `develop` (`git fetch --all` e `git merge develop`)
- [ ] O projeto roda sem erro (`ng build` e `ng test --watch=false`)
- [ ] Os commits seguem o padrão (`feat:`, `fix:`, `docs:`) em português
- [ ] Atualizei o README, se mudei endpoint ou tela
```

- O PR precisa de aprovação antes do merge.
