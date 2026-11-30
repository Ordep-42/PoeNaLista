# Métricas DORA — Sprint 2

Medição feita em **30/11/2026**, com a `main` no commit `364856a` (merge do PR #16). Todos os números saem do próprio repositório (`git` e GitHub CLI `gh`). Os comandos estão abaixo de cada métrica, para que qualquer pessoa consiga repetir a medição e chegar aos mesmos valores.

- **Período:** de 29/09/2026 (primeira execução do CI) até o commit `364856a`. Antes de 29/09 o repositório só tinha documentação da Sprint 0 e ainda não havia pipeline.
- **Fuso:** as datas do GitHub vêm em UTC. Nas tabelas usamos o horário de Brasília (UTC−3).
- **Horas:** todos os tempos são em **horas corridas**, não em horas úteis.

## O que é uma implantação neste projeto

O PoeNaLista **não está publicado** em nenhum servidor. Por isso, como o guia da sprint permite, definimos:

> **Implantação** = cada push na branch `main` que dispara o workflow de CI (`.github/workflows/ci.yml`) e termina com sucesso.

Isso inclui os merges de PR e os pushes feitos direto na `main`. Cada implantação corresponde a uma execução do CI com `event = push` e `branch = main`.

## Resumo

| Métrica | Valor no período | Observação principal |
|---|---|---|
| Frequência de implantação | **8 implantações**, em 3 de 10 semanas | Entregas agrupadas nos marcos de cada sprint |
| Tempo de espera da mudança | mediana **2,9 h** (de 0,5 h a 17,0 h) | Quase todo o tempo é **espera por revisão** |
| Taxa de falha de mudança | **0 %** (0 de 8) | Sem produção, só o CI detecta falha |
| Taxa de retrabalho | **0 %** (0 de 8) | Nenhuma implantação foi correção. Antes do merge: 1 de 6 PRs |
| Tempo de recuperação | não medido | Nenhuma falha na `main` para medir |

---

## 1. Frequência de implantação

**Definição:** número de implantações (pushes na `main` com CI verde) por período.

**Comando:**

```bash
gh run list --branch main --event push --status success --limit 200 \
  --json createdAt,headSha \
  --jq '.[] | select(.createdAt >= "2026-09-29") | "\(.createdAt) \(.headSha[0:7])"' | sort
```

**Resultado:** 8 implantações.

| # | Data (BRT) | Commit | Origem |
|---|---|---|---|
| 1 | 29/09 18:07 | `e52e912` | PR #8: inicialização do projeto |
| 2 | 29/09 21:01 | `7f8a188` | PR #10: modelo de dados |
| 3 | 16/10 18:45 | `ddb1512` | push direto: ajustes no README |
| 4 | 16/10 21:21 | `c4bad0b` | PR #11: incluir/remover itens (#3) |
| 5 | 16/10 23:22 | `49748d1` | push direto: retrospectiva da Sprint 1 |
| 6 | 30/11 14:39 | `eaa4f70` | PR #12: marcar comprados (#5) |
| 7 | 30/11 14:55 | `e6c2261` | PR #13: tempo real (#4) |
| 8 | 30/11 17:47 | `364856a` | PR #16: lint, Docker e licença (T2/T4) |

**Distribuição por semana** (semanas começando na segunda-feira):

| Semana | Implantações |
|---|---|
| 28/09 – 04/10 | 2 ██ |
| 05/10 – 11/10 | 0 |
| 12/10 – 18/10 | 3 ███ |
| 19/10 – 25/10 | 0 |
| 26/10 – 01/11 | 0 |
| 02/11 – 08/11 | 0 |
| 09/11 – 15/11 | 0 |
| 16/11 – 22/11 | 0 |
| 23/11 – 29/11 | 0 |
| 30/11 | 3 ███ |

A média é de 0,8 implantação por semana. A distribuição mostra que as implantações se agrupam nos marcos do projeto: o início da implementação (29/09), o fechamento da Sprint 1 (16/10) e a entrega da Sprint 2 (30/11). Nas semanas entre esses marcos, o trabalho ficou nas branches e entrou na `main` junto com a entrega.

**Limitação:** um push direto na `main` conta como implantação mesmo quando só muda documentação (casos 3 e 5). Se contarmos só o que mudou código, são 6 implantações nos mesmos 3 dias.

---

## 2. Tempo de espera da mudança (*lead time for changes*)

**Definição:** tempo entre o **primeiro commit** de um PR e o **merge** dele na `main`. Dividimos esse tempo em duas partes: do primeiro commit até abrir o PR, e de abrir o PR até o merge. Os 2 pushes diretos ficam de fora, porque neles o commit e a implantação acontecem no mesmo minuto.

**Comando (tempo total e partes):**

```bash
gh pr list --state merged --base main --limit 30 \
  --json number,createdAt,mergedAt,commits \
  --jq '.[] | ([.commits[].committedDate | fromdateiso8601] | min) as $c
        | (.mergedAt | fromdateiso8601) as $m | (.createdAt | fromdateiso8601) as $o
        | "#\(.number) lead_h=\((($m-$c)/3600*100|round)/100) commit_ate_abrir_h=\((($o-$c)/3600*100|round)/100) aberto_ate_merge_h=\((($m-$o)/3600*100|round)/100)"'
```

**Comando (dentro de "aberto até o merge": espera pela primeira revisão humana e tempo da revisão até o merge):**

```bash
gh pr list --state merged --base main --limit 30 \
  --json number,createdAt,mergedAt,reviews \
  --jq '.[] | ([.reviews[] | select(.author.login != "copilot-pull-request-reviewer")
        | .submittedAt | fromdateiso8601] | min) as $r
        | "#\(.number) espera_revisao_h=\((($r - (.createdAt|fromdateiso8601))/3600*100|round)/100) revisao_ate_merge_min=\((((.mergedAt|fromdateiso8601) - $r)/60*10|round)/10)"'
```

**Resultado por PR:**

| PR | Sprint | Lead time | Commit → abrir PR | **Espera pela 1ª revisão** | Revisão → merge |
|---|---|---|---|---|---|
| #8 | 1 | 16,96 h | 0,08 h | **16,86 h** | 1,2 min |
| #10 | 1 | 2,50 h | 0,06 h | **2,42 h** | 0,7 min |
| #11 | 1 | 0,52 h | 0,03 h | **0,49 h** | 0,1 min |
| #12 | 2 | 3,33 h | 0,01 h | **3,31 h** | 0,3 min |
| #13 | 2 | 3,38 h | 0,00 h | **3,37 h** | 0,3 min |
| #16 | 2 | 2,28 h | 0,19 h | **2,04 h** | 2,4 min |

- **Mediana: 2,9 h.** Média: 4,8 h, puxada para cima pelo PR #8.
- **Mínimo:** 0,5 h. **Máximo:** 17,0 h.
- Em todos os PRs, **de 89 % a 99,7 % do tempo foi espera pela primeira revisão**. Depois da revisão, o merge saiu em no máximo 2,4 minutos.

**Limitação importante:** em todos os PRs o primeiro commit foi feito **minutos antes de abrir o PR** (no máximo 0,19 h antes). A equipe programa sem commitar e faz o commit só no fim. Por isso o tempo real de desenvolvimento **não aparece** nesta métrica. O número mede quanto tempo uma mudança **já pronta** leva para chegar à `main`, e não quanto tempo leva para ser feita.

---

## 3. Taxa de falha de mudança

**Definição:** fração das implantações que causaram uma falha na `main` e exigiram correção: CI vermelho na `main`, revert ou commit de correção (*hotfix*) logo depois.

**Comandos:**

```bash
# Resultado do CI em cada push na main
gh run list --branch main --event push --limit 200 --json conclusion \
  --jq 'group_by(.conclusion) | map("\(.[0].conclusion)=\(length)") | join(" ")'

# Reverts ou correções que chegaram à main no período
git log main --since=2026-09-29 --format='%h %s' | grep -iE 'revert|hotfix|fix|corrig'
```

**Resultado:** `success=8`. Nenhum revert ou hotfix na `main`. O único commit com "fix" (`84490f3`) foi feito **dentro** do PR #16, antes do merge. **Taxa = 0 de 8 = 0 %.**

**Limitação:** sem ambiente de produção e sem registro de incidentes, só conseguimos detectar falhas que o CI pega. O CI roda os testes automatizados (34 hoje) e, desde o PR #16, o Checkstyle. Um bug que os testes não cobrem passaria despercebido. Além disso, 2 das 8 implantações foram pushes diretos, sem PR e sem revisão, porque a `main` ainda não está protegida (tarefa T3).

---

## 4. Taxa de retrabalho

**Definição (DORA, 2024):** fração das implantações que não foram planejadas e só existiram para corrigir um problema já implantado.

**Resultado:** nenhuma das 8 implantações foi uma correção. Todas entregaram trabalho planejado (histórias #3, #4 e #5, tarefas T2/T4, documentação). **Taxa = 0 %.**

Como complemento, medimos o **retrabalho antes do merge**: commits adicionados depois de o PR já estar aberto.

```bash
gh pr list --state merged --base main --limit 30 --json number,createdAt,commits \
  --jq '.[] | .createdAt as $o
        | "#\(.number) commits=\(.commits|length) apos_abrir=\([.commits[] | select(.committedDate > $o)] | length)"'
```

Só o PR #16 recebeu um commit depois de aberto (`84490f3`, ajuste de configuração de proxy). Foi **1 de 6 PRs**. Todas as execuções do CI em PRs também passaram:

```bash
gh run list --event pull_request --limit 100 --json conclusion \
  --jq 'group_by(.conclusion) | map("\(.[0].conclusion)=\(length)") | join(" ")'
# success=7
```

---

## 5. Tempo de recuperação

**Não medido.** Para medir, é preciso ter havido ao menos uma falha na `main`, e não houve nenhuma no período.

---

## Interpretação

**O que os números dizem:**

1. **As integrações na `main` acompanham o ritmo das sprints.** Pela régua DORA, a frequência fica entre "uma vez por semana e uma vez por mês" (nível médio). Integrar com mais frequência, em PRs menores ao longo da sprint, é o principal ponto de melhoria que os dados apontam.
2. **Quando o trabalho chega a um PR, ele anda rápido**, com mediana de 2,9 h até a `main`. Quase todo esse tempo é **espera por revisão**: a revisão em si e o merge levam minutos. Se a equipe quiser reduzir o tempo de espera, o lugar para atacar é a espera pela primeira revisão, e não o CI nem o merge.
3. **A ação da retrospectiva 01** ("nenhum PR sem revisão por mais de 24 h") foi cumprida: o maior tempo de espera na Sprint 2 foi 3,4 h. A outra meta da mesma ação, distribuir os PRs para não acumulá-los nos dois dias finais, continua como ponto de atenção para um próximo ciclo.
4. **Nenhuma falha chegou à `main`**, e só 1 de 6 PRs precisou de ajuste depois de aberto.

**O que os números não dizem:**

- **Quanto tempo o desenvolvimento leva de verdade.** Como o primeiro commit só é feito no fim, o tempo de espera medido começa tarde. Para medir de fato, a equipe precisaria commitar desde o início do trabalho, ou usar as datas de "Em progresso" do quadro (isso entra no mapa do fluxo de valor).
- **A qualidade real do que foi entregue.** A taxa de falha de 0 % reflete o que o CI consegue detectar, numa amostra pequena (8 implantações) e sem usuários reais. Ela não prova que não há bugs.
- **Comparação com a Sprint 1.** Com tão poucas implantações por sprint (5 e 3), qualquer diferença entre as sprints está dentro do ruído.
