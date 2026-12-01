# PoeNaLista

Gerenciador de lista de compras sincronizada em tempo real para grupos que moram juntos. Desenvolvido como MVP da disciplina DIM0510 (Processos de Software).

## Equipe
- **Pedro Galvão do Amaral Neto** - Matrícula: 20230049153 - GitHub: [@Ordep-42](https://github.com/Ordep-42) - Papel: Product Owner e Developer
- **Pedro de Andrade Cursino** - Matrícula: 20220050043 - GitHub: [@pedroac7](https://github.com/pedroac7) - Papel: Developer
- **Raylanna Lara Felix de Araujo** - Matrícula: 20230002630 - GitHub: [@Ray-Lara](https://github.com/Ray-Lara) - Papel: Scrum Master e Developer
- **Viviane Estefani da Silva Santos Lopes** - Matrícula: 20220056717 - GitHub: [@viviestefani](https://github.com/viviestefani) - Papel: Developer

## Informações da Disciplina
- **Disciplina:** DIM0510 - Processos de Software
- **Coorte:** B
- **Integração com outras disciplinas:** Não se aplica.

## Como executar o projeto

### Com Docker Compose (forma principal — recomendada)
Com apenas o **Docker** (incluindo Docker Compose) instalado, é possível subir toda a aplicação e o banco PostgreSQL em menos de 10 minutos, sem nenhum passo manual prévio:

```bash
docker compose up --build
```

O comando constrói a imagem da aplicação (`Dockerfile` multi-stage), inicia o banco **PostgreSQL 16** com volume persistente e healthcheck (`pg_isready`), aplica automaticamente as migrations Flyway (`V1` e `V2`) no perfil `prod` e expõe a aplicação em **[http://localhost:8080](http://localhost:8080)**.

> **Validação do tempo de subida (< 10 min):** testado do zero em ambiente limpo (GitHub Codespaces), o `docker compose up --build` concluiu o pull do PostgreSQL, build multi-stage Maven/Java 17, migrations Flyway e inicialização do Spring Boot em **~1 min 50 s**.

Para encerrar os containers:

```bash
docker compose down          # para os containers mantendo os dados no volume
docker compose down -v       # para os containers e apaga o volume do banco
```

### Execução local via Maven (alternativa)

#### Pré-requisitos
- **JDK 17 ou superior** (ex.: [Eclipse Temurin](https://adoptium.net/)) com `java` no `PATH` (ou `JAVA_HOME` configurado). Confira com `java -version`.
- **Não é preciso instalar o Maven**: o projeto usa o Maven Wrapper (`mvnw`), que baixa a versão certa na primeira execução (requer internet nessa primeira vez).
- **Não é preciso instalar banco de dados**: por padrão a aplicação usa H2 em memória. PostgreSQL só é necessário no perfil `prod` (ver abaixo).

#### Subindo a aplicação localmente
Na raiz do repositório:

```bash
./mvnw spring-boot:run      # Linux/macOS (Git Bash no Windows também funciona)
mvnw.cmd spring-boot:run    # Windows (PowerShell/CMD)
```

Quando aparecer no terminal a mensagem `Started PoeNaListaApplication`, acesse **[http://localhost:8080](http://localhost:8080)**. Para parar, use `Ctrl+C`.

### O que esperar na tela
Ao abrir `http://localhost:8080` você cai direto na **lista de compras** — não há login por enquanto:

- **Cabeçalho** verde com a marca *PoeNaLista*, seguido do título da lista (**Lista de Compras**) e da casa (**Minha Casa**).
- **Adicionar item**: formulário com *Nome*, *Quantidade* (padrão 1) e *Categoria* (Hortifrúti, Padaria, Frios, Laticínios, Carnes, Mercearia, Bebidas, Limpeza, Higiene, Outros). Ao clicar em **Adicionar**, o item entra na lista e aparece uma mensagem de confirmação; campos inválidos (nome vazio, quantidade menor que 1, categoria não escolhida) são apontados no próprio formulário.
- **Itens**: contador e a lista dos itens atuais, cada um com nome, categoria e os controles:
  - **−** / **+** diminuem ou aumentam a quantidade em 1 (o **−** fica desabilitado em 1);
  - campo numérico + **Atualizar** define a quantidade diretamente (mínimo 1);
  - **Remover** tira o item da lista (após confirmação);
  - etiqueta **Pendente**/**Comprado**: todo item novo entra como *Pendente*; **Marcar como comprado** muda a etiqueta e risca o nome, e **Desmarcar** volta o item para pendente (#5).
- **Tempo real** (#4): com a página aberta em dois navegadores (ou duas abas), qualquer alteração feita em um aparece no outro sem recarregar a página. O servidor avisa por Server-Sent Events (`/eventos/lista`) e a página atualiza só a seção de itens — ver `config/RealtimeUpdates.java` e `static/js/tempo-real.js`.
- Com a lista vazia, aparece o aviso *"A lista está vazia"*.

> **Lista padrão (provisória):** enquanto login (#1) e criação de casas (#2) não estão integrados, a aplicação cria automaticamente na inicialização um usuário (`morador.padrao@poenalista.local`, sem senha utilizável), uma casa *Minha Casa* e a lista *Lista de Compras* — ver `shoppinglist/DefaultShoppingListService.java`. Todos que acessam a página usam essa mesma lista.

### Banco de dados
No **Docker Compose**, a aplicação já sobe conectada a um **PostgreSQL 16** com volume persistente (`poenalista_pgdata`) usando o perfil `prod`.

Na execução local via Maven, por padrão a aplicação usa um banco **H2 em memória** (os dados somem ao reiniciar); o console do banco fica em [http://localhost:8080/h2-console](http://localhost:8080/h2-console) com a JDBC URL `jdbc:h2:mem:poenalista`, usuário `sa` e senha vazia.

Para usar **PostgreSQL** fora do Docker Compose, ative o perfil `prod` e informe a conexão por variáveis de ambiente (`DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`):

```bash
SPRING_PROFILES_ACTIVE=prod DATABASE_URL=jdbc:postgresql://localhost:5432/poenalista ./mvnw spring-boot:run
```

### Testes e Lint

```bash
./mvnw checkstyle:check    # Linux/macOS — verifica regras de estilo (Checkstyle)
mvnw.cmd checkstyle:check  # Windows

./mvnw verify              # Linux/macOS — build, testes e empacotamento
mvnw.cmd verify            # Windows
```

Os testes usam o H2 em memória e não precisam de nenhum serviço externo. Os testes de aceitação da história #3 (adicionar, alterar quantidade e remover itens) estão em `src/test/java/br/ufrn/poenalista/web/GerenciarItensDaListaTest.java`.

### Estrutura do projeto
Os pacotes são organizados por funcionalidade, para que cada história do quadro fique concentrada em um pacote:

```text
config/checkstyle/checkstyle.xml # regras de lint Java (Checkstyle)
Dockerfile                       # build multi-stage (Maven/JDK 17 -> JRE 17 Alpine)
compose.yaml                     # orquestração da aplicação + PostgreSQL 16
src/main/java/br/ufrn/poenalista/
├── PoeNaListaApplication.java   # ponto de entrada
├── user/          # User — conta e entrada no app (#1)
├── house/         # House, Resident, Invite — casas e convite de moradores (#2, #6)
├── shoppinglist/  # ShoppingList — listas de compras de uma casa
├── item/          # Item, Category — itens da lista (#3, #5)
├── config/        # configurações transversais (ex.: atualização em tempo real via SSE, #4)
└── web/           # páginas gerais (início)
src/main/resources/
├── application.properties        # perfil padrão (H2)
├── application-prod.properties   # perfil prod (PostgreSQL)
├── db/migration/                 # migrations Flyway (V1__..., V2__...)
├── templates/                    # páginas Thymeleaf (fragments/layout.html = cabeçalho comum)
└── static/                       # css/ (estilos) e js/ (tempo real)
```

Cada pacote de funcionalidade segue a convenção: entidade JPA, `Repository`, `Service` e `Controller`, com as páginas em `templates/<pacote>/`.

O banco é criado **pelas migrations Flyway**, que rodam sozinhas ao subir o app; o Hibernate só valida que as entidades batem com as tabelas. Tabelas, diagrama e regras para criar novas migrations estão em [docs/modelo-de-dados.md](docs/modelo-de-dados.md). O CI (GitHub Actions) roda build (`./mvnw -B test-compile`), lint (`./mvnw -B checkstyle:check`) e testes (`./mvnw -B verify`) em todo push e PR para `main`. A branch `main` é protegida por Ruleset exigindo Pull Request com pelo menos 1 aprovação humana, status check obrigatório (`build`) verde e sem bypass para administradores — comprovado no [PR #27 (teste de bloqueio)](https://github.com/Ordep-42/PoeNaLista/pull/27).

## Links
- [Proposta do Projeto](docs/proposta.md)
- [Modelo de Dados](docs/modelo-de-dados.md)
- [Quadro Kanban no GitHub Projects](https://github.com/users/Ordep-42/projects/10)
- [Retrospectiva da Sprint 1](docs/retrospectiva.md)
- [Métricas DORA da Sprint 2](docs/metricas-02.md)
- [Mapeamento do Fluxo de Valor e Melhoria (VSM)](docs/fluxo-de-valor.md)
- [Registro de Uso de IA](docs/uso-de-ia.md)
- [Retrospectiva Final da Sprint 2](docs/retrospectiva-02.md)
- [Evidência da proteção da branch `main` — PR #27 bloqueado pelo CI](https://github.com/Ordep-42/PoeNaLista/pull/27)
- [Vídeo de Apresentação da Sprint 0](https://drive.google.com/file/d/13UqQW9wg5qu5rqee_HHRxQ_MpwveISmf/view?usp=sharing)

## Licença
Este projeto está licenciado sob a [Licença MIT](LICENSE).

## Checklist do projeto
### Sprint 0
- [X] Repositório público + README completo
- [X] docs/proposta.md (até 3 pág.)
- [X] GitHub Projects com 5 ou mais itens, 3 ou mais estimados
- [X] Coorte declarada (A=presencial / B=online)
- [X] Integração com outra disciplina declarada (se houver)
- [X] Vídeo 5 min

### Sprint 1
- [X] Incremento funcional em main
- [X] Kanban com WIP limits configurados
- [X] Evidência de prática XP
- [X] docs/retrospectiva.md com ações

### Sprint 2 (Entrega Final)
- [X] CI verde (build + testes + lint Checkstyle) com gate e proteção na `main` ([PR #27](https://github.com/Ordep-42/PoeNaLista/pull/27))
- [X] Dockerfile + compose.yaml subindo do zero em < 10 min
- [X] MVP funcional (#3, #4, #5) + Licença MIT + README completo
- [X] Métricas DORA com método reprodutível (`docs/metricas-02.md`)
- [X] Mapeamento do Fluxo de Valor, gargalo e melhoria medida (`docs/fluxo-de-valor.md`)
- [X] Retrospectiva final e registro de uso de IA (`docs/retrospectiva-02.md` e `docs/uso-de-ia.md`)
- [ ] Vídeo final de 5 min (todos os integrantes falando)