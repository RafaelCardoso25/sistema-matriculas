# 🏷 Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web para informatizar as matrículas de uma universidade: a secretaria gera o currículo de cada semestre e controla os períodos de matrícula, os alunos se matriculam em até 4 disciplinas obrigatórias e 2 optativas, os professores consultam suas turmas e o sistema de cobranças é notificado a cada inscrição.

<table>
  <tr>
    <td>

Projeto desenvolvido no **Laboratório de Desenvolvimento de Software** (Engenharia de Software — PUC Minas). O processo segue as etapas da disciplina: modelo de análise (casos de uso + histórias de usuário), projeto estrutural (diagrama de classes + projeto Spring Boot), autenticação, protótipo funcional e correção dos diagramas.

    </td>
    <td><img src="frontend/public/favicon.svg" alt="Logo do Projeto" width="120" /></td>
  </tr>
</table>

---

## 🚧 Status do Projeto

![Versão](https://img.shields.io/badge/versão-1.0.0-blue)
![Java](https://img.shields.io/badge/Java-25-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.9-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.10-C71A36?logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-7-646CFF?logo=vite&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-47A248?logo=mongodb&logoColor=white)

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Modelos UML](#modelos-uml)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
  - [Instalação de Dependências](#-instalação-de-dependências)
  - [Banco de Dados (MongoDB Atlas)](#-inicialização-do-banco-de-dados-mongodb-atlas)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
- **Demo Online:** _a definir_
- **Documentação:** [Modelos UML](docs/diagramas/) · [Endpoints da API](#1-demonstração-da-api-exemplo-com-curl)

---

## 📝 Sobre o Projeto

A universidade precisa informatizar seu processo de matrículas. A **secretaria** gera o currículo de cada semestre e mantém as informações de cursos, disciplinas, professores e alunos. Cada **curso** tem nome, número de créditos e é constituído por diversas disciplinas.

Durante o **período de matrículas**, o **aluno** acessa o sistema para se matricular em até **4 disciplinas como 1ª opção (obrigatórias)** e **2 alternativas (optativas)**, ou para cancelar matrículas feitas anteriormente. Cada disciplina aceita no máximo **60 alunos**: ao atingir esse número, as inscrições são encerradas. Ao fim do período, a disciplina só fica **ativa** (ocorre no semestre seguinte) se tiver **pelo menos 3 alunos**; caso contrário, é **cancelada**.

Após cada inscrição, o **sistema de cobranças** é notificado para cobrar o aluno pelas disciplinas do semestre. **Professores** consultam os alunos matriculados em cada disciplina. Todos os usuários entram com **login e senha**.

- **Contexto:** acadêmico (Laboratório de Desenvolvimento de Software).
- **Problema resolvido:** substitui o processo manual de matrículas, aplicando as regras de limite de vagas, mínimo de alunos e integração com cobranças.

---

## 🧾 Histórias de Usuário

### Autenticação
| ID | História | Critérios de aceitação |
|---|---|---|
| **US01** | Como **usuário** (aluno, professor ou secretaria), quero **entrar com login e senha** para acessar apenas as funções do meu perfil. | Senha validada com hash BCrypt; credenciais inválidas retornam "Login ou senha inválidos"; cada perfil só acessa suas rotas (403 nas demais); a sessão expira em 8 h. |

### Aluno
| ID | História | Critérios de aceitação |
|---|---|---|
| **US02** | Como **aluno**, quero **ver as disciplinas ofertadas** no currículo do meu curso para o semestre, com vagas e situação. | Lista só aparece com período aberto; mostra código, professor, créditos, valor, vagas restantes (de 60) e status. |
| **US03** | Como **aluno**, quero **me matricular em até 4 disciplinas obrigatórias** (1ª opção). | A 5ª obrigatória é recusada; não posso repetir disciplina; só disciplinas do currículo do meu curso. |
| **US04** | Como **aluno**, quero **me matricular em até 2 disciplinas optativas** (alternativas). | A 3ª optativa é recusada. |
| **US05** | Como **aluno**, quero **cancelar uma matrícula** feita anteriormente, durante o período. | Matrícula passa a CANCELADA; a vaga é liberada e, se a disciplina estava lotada, as inscrições reabrem; fora do período o cancelamento é recusado. |
| **US06** | Como **aluno**, quero **consultar minhas matrículas** e o valor do semestre. | Exibe semestre, tipo, situação da matrícula e da disciplina; total calculado pelas disciplinas ativas. |

### Professor
| ID | História | Critérios de aceitação |
|---|---|---|
| **US07** | Como **professor**, quero **ver os alunos matriculados em cada disciplina** que leciono. | Lista só as minhas disciplinas; para outra disciplina, resposta 404. |

### Secretaria
| ID | História | Critérios de aceitação |
|---|---|---|
| **US08** | Como **secretaria**, quero **manter cursos** (nome e créditos). | CRUD; curso com disciplinas não pode ser excluído. |
| **US09** | Como **secretaria**, quero **manter disciplinas** (código, nome, créditos, valor, curso e professor). | Código único; a disciplina é adicionada ao curso; disciplina com alunos não pode ser excluída. |
| **US10** | Como **secretaria**, quero **manter professores e alunos**, com login e senha. | Login único; senha mínima de 6 caracteres gravada com BCrypt; na edição, senha vazia mantém a atual. |
| **US11** | Como **secretaria**, quero **gerar o currículo do semestre** escolhendo as disciplinas ofertadas por curso. | Só disciplinas do curso; regerar substitui o currículo do mesmo semestre/curso. |
| **US12** | Como **secretaria**, quero **abrir o período de matrículas** de um semestre. | Exige currículo do semestre; só um período aberto por vez; disciplinas ofertadas voltam a ABERTA. |
| **US13** | Como **secretaria**, quero **encerrar o período** para definir quais disciplinas ocorrerão. | Disciplinas com ≥ 3 alunos → ATIVA; com < 3 → CANCELADA e suas matrículas canceladas; cobranças notificadas. |
| **US14** | Como **secretaria**, quero **consultar as notificações enviadas ao sistema de cobranças**. | Lista evento, aluno, semestre, quantidade de disciplinas e valor total. |

### Sistema de Cobranças (ator externo)
| ID | História | Critérios de aceitação |
|---|---|---|
| **US15** | Como **sistema de cobranças**, quero **ser notificado após cada inscrição, cancelamento e encerramento de período**, para cobrar o aluno pelas disciplinas do semestre. | Cada notificação traz aluno, semestre, disciplinas ativas e valor total. |

---

## ✨ Funcionalidades Principais
- 🔐 **Autenticação** com login e senha (BCrypt) e token JWT, com perfis ALUNO, PROFESSOR e SECRETARIA.
- 📝 **Matrícula** com limite de 4 obrigatórias + 2 optativas por semestre.
- 🚫 **Limite de 60 alunos** por disciplina, com incremento atômico no MongoDB (sem ultrapassar o limite em acessos simultâneos).
- ✅ **Encerramento do período**: ativa disciplinas com 3+ alunos e cancela as demais.
- 💳 **Integração com o sistema de cobranças** a cada inscrição, cancelamento e encerramento.
- 👩‍🏫 **Área do professor**: alunos matriculados por disciplina.
- 🗂 **Área da secretaria**: cursos, disciplinas, professores, alunos, currículos, períodos e cobranças.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end
- **Biblioteca:** React 19
- **Linguagem:** JavaScript (ES2022+)
- **Roteamento:** React Router 7
- **Estado:** Context API (`AuthContext`)
- **Estilização:** CSS próprio, com tema claro/escuro
- **Build Tool:** Vite 7

### 🖥 Back-end
- **Linguagem:** Java 25 (JDK 25)
- **Framework:** Spring Boot 4.0.9 (Web MVC, Validation)
- **Banco de Dados:** MongoDB Atlas
- **Persistência:** Spring Data MongoDB (`MongoRepository` + `MongoTemplate`)
- **Autenticação:** Spring Security + OAuth2 Resource Server (JWT HS256) + BCrypt
- **Build:** Apache Maven (Maven Wrapper)

### ⚙ Infraestrutura & DevOps
- **Banco em nuvem:** MongoDB Atlas
- **Testes:** JUnit 5, Mockito, AssertJ

---

## 🏗 Arquitetura

Aplicação **cliente-servidor em camadas**:

- **Front-end (SPA React):** páginas por perfil (`Login`, `AlunoPage`, `ProfessorPage`, `SecretariaPage`), `AuthContext` com o token e o usuário logado, e `api.js`, que envia o `Authorization: Bearer <token>` em toda requisição.
- **Back-end (Spring Boot, MVC em camadas):**
  - `security` — `SecurityFilterChain` stateless; `/api/auth/login` é público e as demais rotas exigem JWT. Autorização por perfil: `/api/aluno/**`, `/api/professor/**` e `/api/secretaria/**`.
  - `controller` — endpoints REST; recebem e devolvem DTOs (`record`s).
  - `service` — regras de negócio (`MatriculaService`, `PeriodoMatriculaService`, …).
  - `repository` — interfaces Spring Data MongoDB.
  - `model` — entidades/documentos do domínio.
- **Banco (MongoDB Atlas):** coleções `usuarios`, `cursos`, `disciplinas`, `curriculos`, `periodos`, `matriculas` e `notificacoes_cobranca`.

**Padrões utilizados:** Repository, Service Layer, DTO, *Ports & Adapters* para o sistema de cobranças (interface `SistemaCobrancas` + `SistemaCobrancasAdapter`), herança de usuários em coleção única (`Usuario` → `Aluno`/`Professor`/`Secretaria`, discriminado por `perfil`).

**Decisões e trade-offs:**
- **Contador de inscritos na disciplina** (`totalInscritos`) atualizado com `findAndModify` condicional (`status = ABERTA` e `totalInscritos < 60`). Assim o limite de 60 vale mesmo em acessos simultâneos, sem exigir transações (que dependem de replica set).
- **Sistema de cobranças externo** simulado por um adapter que grava a notificação em `notificacoes_cobranca` e no log. Para integrar com um sistema real, basta trocar o adapter (HTTP, fila etc.).
- **Referências por id** entre documentos (ex.: `Matricula.disciplinaId`) em vez de documentos embutidos, porque matrículas e disciplinas mudam de forma independente.

### Modelos UML

Os fontes PlantUML ficam em [`docs/diagramas/`](docs/diagramas/), versionados por pasta (`v1`, `v2`, …) para registrar a evolução dos modelos.

| Diagrama | Fonte |
| :---: | :---: |
| Casos de Uso | [`casos-de-uso.puml`](docs/diagramas/v1/casos-de-uso.puml) |
| Classes | [`classes.puml`](docs/diagramas/v1/classes.puml) |
| Arquitetura / Componentes | [`arquitetura.puml`](docs/diagramas/v1/arquitetura.puml) |

Para regerar as imagens: `java -jar plantuml.jar -tpng -charset UTF-8 docs/diagramas/v1/*.puml`.

#### Diagrama de Casos de Uso

![Diagrama de Casos de Uso](docs/diagramas/v1/casos-de-uso.png)

#### Diagrama de Classes

![Diagrama de Classes](docs/diagramas/v1/classes.png)

#### Diagrama de Arquitetura / Componentes

![Diagrama de Arquitetura](docs/diagramas/v1/arquitetura.png)

#### Diagrama de Classes do domínio (Mermaid)

```mermaid
classDiagram
    direction LR
    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senha
        -String email
        -Perfil perfil
    }
    class Aluno {
        -String matricula
        -String cursoId
    }
    class Professor {
        -String titulacao
    }
    class Secretaria {
        -String setor
    }
    class Curso {
        -String nome
        -int creditos
        -List~String~ disciplinaIds
    }
    class Disciplina {
        +int MIN_ALUNOS = 3$
        +int MAX_ALUNOS = 60$
        -String codigo
        -String nome
        -int creditos
        -BigDecimal valor
        -int totalInscritos
        -StatusDisciplina status
        +possuiVagas() boolean
        +atingiuMinimo() boolean
    }
    class Curriculo {
        -String semestre
        -String cursoId
        -List~String~ disciplinaIds
        +contem(id) boolean
    }
    class PeriodoMatricula {
        -String semestre
        -LocalDate dataInicio
        -LocalDate dataFim
        -StatusPeriodo status
        +estaAberto(hoje) boolean
    }
    class Matricula {
        -String semestre
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime dataMatricula
        +cancelar()
        +estaAtiva() boolean
    }
    class NotificacaoCobranca {
        -String semestre
        -List~String~ disciplinaIds
        -BigDecimal valorTotal
        -EventoCobranca evento
        -LocalDateTime dataEnvio
    }
    class SistemaCobrancas {
        <<interface>>
        +notificar(NotificacaoCobranca)
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Curso "1" o-- "*" Disciplina : constituído por
    Professor "1" -- "*" Disciplina : leciona
    Aluno "*" --> "1" Curso : cursa
    Curriculo "*" --> "1" Curso
    Curriculo "1" o-- "*" Disciplina : oferta
    Aluno "1" -- "0..6" Matricula : por semestre
    Matricula "0..60" --> "1" Disciplina
    NotificacaoCobranca "*" --> "1" Aluno
    SistemaCobrancas ..> NotificacaoCobranca
```

---

## 🔧 Instalação e Execução

### Pré-requisitos
- **Java JDK 25**
- **Node.js** 20.19+ (ou 22.12+) e **npm**
- Conta no **MongoDB Atlas** com um cluster criado (ou um MongoDB local para desenvolvimento)
- Maven não precisa estar instalado: o projeto inclui o **Maven Wrapper** (`mvnw`).

---

### 🔑 Variáveis de Ambiente

#### 1 Back-end (Spring Boot)

Modelo em [`backend/.env.example`](backend/.env.example). Defina como variáveis de ambiente do sistema/terminal:

| Variável | Descrição | Exemplo |
| --- | --- | --- |
| `MONGODB_URI` | Connection string do MongoDB Atlas | `mongodb+srv://usuario:senha@cluster0.xxxxx.mongodb.net/matriculas` |
| `MONGODB_DATABASE` | Nome do banco | `matriculas` |
| `JWT_SECRET` | Chave de assinatura do JWT (mín. 32 caracteres) | `uma-chave-bem-longa-e-aleatoria-...` |
| `CORS_ORIGINS` | Origens liberadas para o front-end | `http://localhost:5173` |
| `APP_SEED` | Cria dados de demonstração se o banco estiver vazio | `true` |
| `PORT` | Porta HTTP (opcional) | `8080` |

Sem `MONGODB_URI`, o back-end usa `mongodb://localhost:27017/matriculas`.

#### 2 Front-end (React + Vite)

| Variável | Descrição | Exemplo |
| --- | --- | --- |
| `VITE_API_URL` | URL base do back-end. Vazio = usa o proxy do Vite (`/api` → `localhost:8080`) | `https://api.exemplo.com` |

---

### 📦 Instalação de Dependências

```bash
git clone <URL_DO_REPOSITÓRIO>
cd sistema-matriculas
```

#### Front-end (React)
```bash
cd frontend
npm install
cd ..
```

#### Back-end (Spring Boot)
```bash
cd backend
./mvnw clean install      # Windows: mvnw.cmd clean install
cd ..
```

---

### 💾 Inicialização do Banco de Dados (MongoDB Atlas)
1. No Atlas, crie um cluster (o gratuito M0 atende) e um **Database User**.
2. Em **Network Access**, libere o seu IP.
3. Em **Connect → Drivers**, copie a connection string e defina-a em `MONGODB_URI`.
4. Não há migrations: as coleções e os índices (login único, código único, currículo único por semestre/curso) são criados na inicialização.
5. Com `APP_SEED=true` e o banco vazio, são criados dados de demonstração e um período de matrículas aberto.

**Usuários de demonstração:**

| Perfil | Login | Senha |
| --- | --- | --- |
| Secretaria | `secretaria` | `secretaria123` |
| Professor | `ana`, `carlos` | `prof123` |
| Aluno | `beatriz`, `daniel`, `eduarda`, `felipe` | `aluno123` |

---

### ⚡ Como Executar a Aplicação

#### Terminal 1: Back-end (Spring Boot)
```bash
cd backend
export MONGODB_URI="mongodb+srv://..."   # PowerShell: $env:MONGODB_URI="mongodb+srv://..."
./mvnw spring-boot:run
```
Disponível em **http://localhost:8080**.

#### Terminal 2: Front-end (React + Vite)
```bash
cd frontend
npm run dev
```
Disponível em **http://localhost:5173**.

---

## 🚀 Deploy
1. **Build:**
   - Front-end: `cd frontend && npm run build` (gera `frontend/dist`).
   - Back-end: `cd backend && ./mvnw clean package` (gera `backend/target/sistema-matriculas-1.0.0.jar`).
2. **Ambiente de produção:** defina `MONGODB_URI`, `JWT_SECRET` (forte), `CORS_ORIGINS` (domínio do front) e `APP_SEED=false` no provedor; no front-end, `VITE_API_URL` com a URL pública da API.
3. **Execução:**
   ```bash
   java -jar backend/target/sistema-matriculas-1.0.0.jar
   ```
   O `frontend/dist` pode ser servido por qualquer hospedagem estática (Vercel, Netlify etc.).

---

## 📂 Estrutura de Pastas

```
.
├── README.md
├── docs/
│   ├── diagramas/v1/                # 📐 .puml + .png (casos de uso, classes, arquitetura)
│   └── screenshots/                 # 🖼 capturas das telas
├── backend/                         # ☕ Spring Boot
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   ├── .env.example
│   └── src/
│       ├── main/java/br/pucminas/matriculas/
│       │   ├── MatriculasApplication.java
│       │   ├── config/              # ⚙ Clock, carga de dados de demonstração
│       │   ├── controller/          # 🌐 Auth, AlunoArea, ProfessorArea, Secretaria
│       │   ├── dto/                 # 📦 records de entrada/saída
│       │   ├── exception/           # ⚠ erros de negócio + handler global
│       │   ├── model/               # 🧩 entidades do domínio (documentos MongoDB)
│       │   ├── repository/          # 🗄 Spring Data MongoDB
│       │   ├── security/            # 🔐 SecurityConfig, JWT, UserDetailsService
│       │   └── service/             # 🧠 regras de negócio + SistemaCobrancas
│       ├── main/resources/application.properties
│       └── test/java/...            # 🧪 testes de unidade
└── frontend/                        # ⚛ React + Vite
    ├── index.html
    ├── vite.config.js               # proxy /api → :8080
    ├── public/favicon.svg
    └── src/
        ├── main.jsx, App.jsx        # rotas protegidas por perfil
        ├── AuthContext.jsx          # login/logout e usuário logado
        ├── api.js                   # cliente HTTP com Bearer token
        ├── components/              # Layout, Crud, Feedback
        ├── pages/                   # Login, AlunoPage, ProfessorPage, SecretariaPage
        └── index.css
```

---

## 🎥 Demonstração

### 🌐 Aplicação Web

| Login | Aluno — matrículas (4 obrigatórias + 2 optativas) |
| :---: | :---: |
| <img src="docs/screenshots/01-login.png" alt="Tela de login" width="420" /> | <img src="docs/screenshots/02-aluno.png" alt="Área do aluno" width="420" /> |
| **Professor — alunos por disciplina** | **Secretaria — períodos de matrícula** |
| <img src="docs/screenshots/03-professor.png" alt="Área do professor" width="420" /> | <img src="docs/screenshots/04-secretaria-periodos.png" alt="Secretaria: períodos" width="420" /> |
| **Secretaria — disciplinas** | **Secretaria — notificações ao sistema de cobranças** |
| <img src="docs/screenshots/05-secretaria-disciplinas.png" alt="Secretaria: disciplinas" width="420" /> | <img src="docs/screenshots/06-secretaria-cobrancas.png" alt="Secretaria: cobranças" width="420" /> |

### 💻 Exemplo de Saída no Terminal

#### 1. Demonstração da API (Exemplo com cURL)

```bash
# login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"beatriz","senha":"aluno123"}'

# matrícula
curl -X POST http://localhost:8080/api/aluno/matriculas \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"disciplinaId":"<id>","tipo":"OBRIGATORIA"}'
```

**Saída esperada ao tentar a 5ª obrigatória (HTTP 422):**
```json
{ "mensagem": "Limite de 4 disciplinas obrigatórias atingido." }
```

**Endpoints:**

| Método | Rota | Perfil |
| --- | --- | --- |
| POST | `/api/auth/login` | público |
| GET | `/api/auth/me` | autenticado |
| GET | `/api/aluno/periodo` · `/api/aluno/disciplinas-ofertadas` · `/api/aluno/matriculas` | ALUNO |
| POST / DELETE | `/api/aluno/matriculas` · `/api/aluno/matriculas/{id}` | ALUNO |
| GET | `/api/professor/disciplinas` · `/api/professor/disciplinas/{id}/alunos` | PROFESSOR |
| GET/POST/PUT/DELETE | `/api/secretaria/{cursos,disciplinas,professores,alunos}` | SECRETARIA |
| GET/POST | `/api/secretaria/curriculos` | SECRETARIA |
| GET/POST | `/api/secretaria/periodos` · `POST /api/secretaria/periodos/{id}/encerrar` | SECRETARIA |
| GET | `/api/secretaria/disciplinas/{id}/alunos` · `/api/secretaria/cobrancas` | SECRETARIA |

#### 2. Log da notificação ao sistema de cobranças
```text
INFO  SistemaCobrancasAdapter : [COBRANCA] evento=MATRICULA aluno=6b12... semestre=2027/1 disciplinas=1 total=R$ 820.00
```

---

## 🧪 Testes

### Testes Unitários
```bash
cd backend
./mvnw test
```
Cobrem as regras de matrícula (`MatriculaServiceTest`): período fechado, limite de 4 obrigatórias e de 2 optativas, disciplina lotada (60), 60º aluno encerra as inscrições, disciplina fora do currículo, matrícula duplicada e notificação de cobrança. `DisciplinaRegrasTest` cobre o mínimo de 3 alunos, o máximo de 60 e a janela do período.

---

## 🔗 Documentações utilizadas
- 📖 **Spring Boot:** [Reference Documentation](https://docs.spring.io/spring-boot/)
- 📖 **Spring Data MongoDB:** [Reference](https://docs.spring.io/spring-data/mongodb/reference/)
- 📖 **Spring Security — OAuth2 Resource Server (JWT):** [Docs](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- 📖 **MongoDB Atlas:** [Documentação](https://www.mongodb.com/docs/atlas/)
- 📖 **React:** [react.dev](https://react.dev/)
- 📖 **Vite:** [vite.dev](https://vite.dev/)
- 📖 **PlantUML:** [plantuml.com](https://plantuml.com/)

---

## 👥 Autores

| 👤 Nome | 🖼 Foto | :octocat: GitHub |
| --- | :---: | :---: |
| Rafael Cardoso | <img src="https://github.com/RafaelCardoso25.png" width="70" height="70" alt="Rafael Cardoso" /> | [@RafaelCardoso25](https://github.com/RafaelCardoso25) |

---

## 🤝 Contribuição
1. Faça um fork do projeto.
2. Crie uma branch: `git checkout -b feature/minha-feature`.
3. Faça commits seguindo o [Conventional Commits](https://www.conventionalcommits.org/): `git commit -m 'feat: adiciona X'`.
4. Envie a branch: `git push origin feature/minha-feature`.
5. Abra um Pull Request.

---

## 🙏 Agradecimentos
- [Engenharia de Software — PUC Minas](https://www.pucminas.br/)
- Prof. Dr. João Paulo Aramuni, pelo template de README e pelo material da disciplina.

---

## 📄 Licença
Distribuído sob a licença MIT. Veja [LICENSE](LICENSE).
