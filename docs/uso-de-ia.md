# Registro de Uso de IA — PoeNaLista

**Período:** Sprints 0, 1 e 2 (setembro a novembro de 2026)  
**Ferramentas utilizadas pela equipe:** Gemini, Antigravity e GitHub Copilot (IDE e revisor automático de PRs).

---

## 1. Onde a IA ajudou

| Ferramenta | Uso principal no projeto | Ganho observado |
|---|---|---|
| **Antigravity** | Implementação assistida de camadas Spring Boot (entidades, serviços, controllers, templates Thymeleaf e SSE) e escrita de testes unitários | Acelerou a criação de código repetitivo e permitiu focar nas regras de negócio e na validação dos fluxos |
| **GitHub Copilot** | Autocompletar no editor e primeira leitura automática de Pull Requests (`copilot-pull-request-reviewer`) | Agilizou pequenos ajustes de código e apontou detalhes de estilo/boas práticas antes da revisão humana |
| **Gemini** | Configuração de infraestrutura (Checkstyle, `Dockerfile` multi-stage, `compose.yaml`, workflow de CI), diagnóstico de ambiente (WSL/Docker/Codespaces), comandos `gh`/`git` para coleta de métricas e estruturação da documentação | Reduziu o tempo de pesquisa em configurações de DevOps e ajudou a validar checklist e critérios de entrega |

---

## 2. Onde a IA falhou ou exigiu correção humana

A equipe adotou a regra de **nunca integrar código, configuração ou dado gerado por IA sem execução e conferência manual**. Os principais casos em que a revisão humana foi decisiva:

1. **Redirecionamento atrás de proxy no Docker/Codespaces (`PR #16`, commit `84490f3`):** o `Dockerfile` e o `compose.yaml` subiram a aplicação sem erros de log, mas ao testar manualmente a adição de itens no navegador pelo Codespaces, o Spring Boot redirecionava para `http://localhost:8080` (`ERR_CONNECTION_REFUSED`). A correção (`server.forward-headers-strategy=framework`) só foi identificada no teste ponta a ponta real.
2. **Distorção nas métricas de revisão pelo bot do Copilot:** nas consultas iniciais via `gh pr list`, as revisões automáticas do `copilot-pull-request-reviewer` apareciam segundos após a abertura do PR, mascarando o tempo real de espera por revisão humana. A equipe filtrou explicitamente o bot nos scripts de `docs/metricas-02.md` e `docs/fluxo-de-valor.md`.
3. **Configuração incompleta da proteção da `main` (T3):** na primeira criação do Ruleset da branch `main`, a regra exigia PR e 1 aprovação, mas não exigia o status check `build` do CI. A conferência manual e o teste com PR quebrado permitiram corrigir a regra antes do fechamento da sprint.
4. **Validação de dados e escopo na documentação:** rascunhos gerados por IA precisaram ser confrontados diretamente com o histórico do Git, saídas dos comandos `gh` e estado real do quadro Kanban para evitar suposições sobre datas, autores ou histórias ainda não entregues.

---

## 3. Regras práticas consolidadas pela equipe

- **Execução obrigatória antes do PR:** toda mudança gerada com apoio de IA passa por `./mvnw -B checkstyle:check verify` e teste manual do fluxo no navegador (e `docker compose up --build` para alterações de infraestrutura).
- **Revisão humana insubstituível:** a revisão automática do Copilot serve como apoio, nunca como aprovação — todo PR exige ao menos 1 aprovação humana e CI verde na `main`.
- **Métricas somente de fontes verificáveis:** nenhum número de DORA ou fluxo de valor é estimado livremente por IA; todos saem de comandos reproduzíveis sobre o repositório.