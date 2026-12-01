# Retrospectiva Final (Sprint 2) — PoeNaLista

**Data:** 30/11/2026  
**Participantes:** Pedro Galvão, Pedro Cursino, Raylana Lara, Viviane Estefani  
**Base de dados:** [Métricas DORA (metricas-02.md)](metricas-02.md), [Fluxo de Valor (fluxo-de-valor.md)](fluxo-de-valor.md), [Uso de IA (uso-de-ia.md)](uso-de-ia.md) e [Retrospectiva da Sprint 1 (retrospectiva.md)](retrospectiva.md).

---

## 1. Conferência da ação de melhoria da Sprint 1

Na [retrospectiva da Sprint 1](retrospectiva.md), a equipe definiu 1 ação concreta: aplicar a regra **"Code Review First"** (pausar novo trabalho ao atingir o limite de WIP de 2 cartões em *"Em revisão"*), monitorada por Pedro Galvão, com dois critérios de sucesso:

| Critério da Sprint 1 | Status | Evidência no repositório |
|---|---|---|
| Nenhum PR aberto sem revisão por mais de 24 h | **Cumprido** | Na Sprint 2, a maior espera pela 1ª revisão humana foi de **3,37 h** (`PR #13`) e a mediana geral caiu para **2,9 h** (contra **16,86 h** no `PR #8` da Sprint 1), conforme [metricas-02.md](metricas-02.md). |
| Zerar o acúmulo de PRs nos dois dias finais da sprint | **Não cumprido** | Todos os merges de código e infraestrutura da Sprint 2 (`#12`, `#13` e `#16`) e os PRs de documentação concentraram-se no último dia (`30/11/2026`). A frequência de implantação ficou concentrada em **3 de 10 semanas** (29/09, 16/10 e 30/11). |

**Leitura da causa:** a regra do limite de WIP (`2/2` em *"Em revisão"*) ajudou a acelerar a resposta assim que os PRs foram abertos, mas **não resolveu o trabalho em lote**. A equipe continuou programando sem integrar continuamente ao longo das semanas e abriu os PRs apenas no fechamento da sprint.

---

## 2. O que mudou no processo (com números)

### Evolução da Sprint 1 para a Sprint 2
- **Pipeline e proteção da `main`:** na Sprint 1 houve **2 pushes diretos na `main`** (documentação sem PR nem revisão). Na Sprint 2, o CI passou a rodar **Checkstyle + 34 testes** (`PR #16`), o ambiente foi containerizado com `docker compose up --build` (subindo do zero em **~2 min**, bem abaixo da meta de 10 min) e a `main` recebeu proteção ativa exigindo PR, 1 aprovação humana e status check `build` verde (comprovado pelo PR de teste bloqueado na T3).
- **Qualidade nas integrações:** a **taxa de falha de mudança foi 0 %** (0 de 8 implantações quebrando a `main`) e a **taxa de retrabalho pós-merge foi 0 %**. Antes do merge, apenas **1 de 6 PRs** (`#16`) precisou de commit corretivo após aberto (`84490f3`, ajuste de cabeçalhos de proxy).
- **Visibilidade real do fluxo (VSM):** o mapeamento dos 4 itens concluídos mostrou que, embora o **tempo médio de processamento** seja de **15,8 min**, a **eficiência de fluxo sobre o tempo de ciclo é de apenas 16,1 %** (2,8 % sobre o lead time total com backlog). Depois que o trabalho começa, **83,9 % do tempo de ciclo** (média de **138,2 min / 2,3 h**) é espera pela primeira revisão humana — enquanto a revisão e o merge juntos levam menos de **1 minuto**.
- **Corte consciente de escopo:** para garantir um MVP executável, testado e com engenharia sólida dentro do prazo, as histórias `#2` e `#6` (P3) foram mantidas no Backlog, priorizando os fluxos centrais (`#3`, `#5`, `#4`), infraestrutura, métricas e documentação.

---

## 3. O que funcionou bem

- **Feedback rápido no CI e Docker reprodutível:** o build multi-stage com Flyway e PostgreSQL 16 rodou do zero sem configuração manual em ambiente limpo (Codespaces), validando o `README.md` na prática.
- **Medição baseada em fatos:** extrair DORA e VSM diretamente de `git` e `gh` expôs dois vícios que a equipe não via claramente — commitar só minutos antes de abrir o PR e deixar quase toda a espera concentrada na primeira revisão.
- **Revisões objetivas:** quando alguém assumia a revisão de um PR, o feedback e o merge aconteciam em minutos (0,1 min a 2,4 min), sem retrabalho na `main`.

---

## 4. O que ainda precisa melhorar

- **Integração contínua de verdade (lotes menores):** continuar entregando tudo no último dia elimina os ganhos do CI ao longo da sprint e aumenta o risco perto do prazo.
- **Disciplina no quadro Kanban e nos commits:** mover cartões para *"Em progresso"* só depois que o código começou (caso de `T2/T4` e `#3`) e fazer o primeiro commit apenas minutos antes de abrir o PR distorcem o lead time real de desenvolvimento.
- **Dono explícito para revisão (gargalo do VSM):** esperar que "alguém veja no grupo" manteve a mediana de espera em 2,9 h. A melhoria definida em [fluxo-de-valor.md](fluxo-de-valor.md) — designar revisor no campo *Reviewers* na abertura do PR com meta de espera $\le 1\text{ h}$ — ataca diretamente essa causa.

---

## 5. Avaliação do uso de IA

O registro detalhado está em [docs/uso-de-ia.md](uso-de-ia.md). Em resumo:
- **Onde agregou valor:** acelerou a configuração do pipeline (Checkstyle, Docker Compose, GitHub Actions), a escrita de testes e a montagem dos scripts de coleta (`gh`/`jq`), liberando tempo para validação real.
- **Onde exigiu cuidado:** configurações aparentemente válidas falharam em ambiente real (redirecionamento atrás de proxy no Codespaces), o bot revisor (`copilot-pull-request-reviewer`) distorcia o tempo de revisão nas consultas automatizadas se não fosse filtrado, e regras do GitHub precisaram de verificação prática com PR quebrado. A principal lição foi tratar a IA como acelerador sujeito sempre a teste executável e revisão humana.

---

## 6. Próxima ação priorizada (para a continuação do projeto)

- **Ação:** Manter o **rodízio de revisores designados na abertura do PR** (T6/T7) combinado com **PRs menores abertos ao longo da semana** (primeiro commit no início da tarefa, não no final).
- **Critério verificável:** manter a mediana de espera pela primeira revisão $\le 1\text{ h}$ e distribuir integrações em pelo menos 2 dias distintos por semana ativa.