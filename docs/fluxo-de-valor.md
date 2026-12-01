# Mapeamento do Fluxo de Valor — Sprint 2

Medição feita em **30/11/2026**. Os tempos saem do histórico do quadro ([GitHub Projects](https://github.com/users/Ordep-42/projects/10)), dos PRs e das execuções do CI. Os comandos para reproduzir cada número estão em [Fontes e comandos](#fontes-e-comandos).

- **Horas:** todos os tempos são em **horas corridas**, não em horas úteis.
- **Fuso:** as datas do GitHub vêm em UTC. Na tabela de "Datas usadas" mantemos os horários em UTC; na tabela de resultado da melhoria (T7) usamos o horário de Brasília (UTC-3).
- **"No ar":** como o app não está publicado, "no ar" significa a mudança na `main` com o CI verde. É a mesma definição de implantação usada em [metricas-02.md](metricas-02.md).

## O fluxo

As colunas do quadro são **Backlog -> Sprint Backlog -> Em progresso -> Em revisão -> Pronto**. O fluxo real tem duas etapas a mais que o quadro não mostra: o merge e a execução do CI na `main`.

```mermaid
flowchart LR
    A["Backlog / Sprint Backlog<br/>(espera)<br/>média 59,9 dias"] --> B["Em progresso<br/>(processamento)<br/>média 14,3 min"]
    B --> C["PR aberto,<br/>espera pela 1ª revisão<br/>(espera)<br/>média 138,2 min"]
    C --> D["Revisão e merge<br/>(processamento)<br/>média 0,8 min"]
    D --> E["CI na main<br/>(processamento)<br/>média 0,7 min"]
    E --> F(["No ar<br/>(main com CI verde)"])
    style C fill:#ffebee,stroke:#c62828,stroke-width:2px
```

| Etapa | Tipo | Começa quando | Termina quando | Fonte |
|---|---|---|---|---|
| Backlog / Sprint Backlog | espera | a issue é criada | o cartão vai para "Em progresso" | issue e histórico do quadro |
| Em progresso | processamento | o cartão vai para "Em progresso" | o PR é aberto | histórico do quadro e PR |
| Espera pela 1ª revisão | espera | o PR é aberto | sai a primeira revisão humana | PR |
| Revisão e merge | processamento | a primeira revisão | o merge na `main` | PR |
| CI na `main` | processamento | o merge | o CI termina verde | GitHub Actions |

## Tempos por item

Analisamos os quatro itens concluídos que têm histórico de colunas no quadro. As tarefas T2 e T4 entraram juntas no mesmo PR (#16), então contam como um único item.

### Tempo de cada etapa

| Item | Backlog / Sprint Backlog | Em progresso | **Espera pela 1ª revisão** | Revisão e merge | CI na `main` |
|---|---|---|---|---|---|
| #3 Incluir/remover itens (Sprint 1) | 30,1 dias | 19,5 min | **29,4 min** | 0,1 min | 0,4 min |
| #5 Marcar comprados | 74,7 dias | 18,4 min | **198,8 min** | 0,3 min | 0,8 min |
| #4 Tempo real | 74,7 dias | 7,5 min | **202,2 min** | 0,3 min | 0,6 min |
| T2/T4 Lint, Docker e licença | — ¹ | 11,7 min ¹ | **122,5 min** | 2,4 min | 1,0 min |
| **Média** | **59,9 dias** | **14,3 min** | **138,2 min** | **0,8 min** | **0,7 min** |

¹ Os cartões da T2 e da T4 foram criados quando o trabalho já tinha começado, e passaram de "Backlog" direto para "Em revisão". Para a etapa "Em progresso" usamos o intervalo entre o primeiro commit do PR #16 e a abertura do PR. Pelo mesmo motivo, o lead time desse item começa no primeiro commit, e não na criação da issue. **Esses valores são estimados** a partir do git, e não registrados no quadro.

### Lead time e eficiência de fluxo

- **Tempo de processamento:** soma das etapas de processamento (Em progresso + revisão e merge + CI).
- **Lead time:** da criação da issue (a ideia) até o item estar no ar.
- **Tempo de ciclo:** do início do trabalho ("Em progresso") até o item estar no ar.
- **Eficiência de fluxo:** razão entre tempo de processamento e lead time. Calculamos também sobre o tempo de ciclo.

| Item | Processamento | Lead time | Eficiência (lead time) | Tempo de ciclo | Eficiência (ciclo) | Espera por revisão / ciclo |
|---|---|---|---|---|---|---|
| #3 | 20,1 min | 30,2 dias | 0,05 % | 0,82 h | 40,6 % | 59,4 % |
| #5 | 19,5 min | 74,9 dias | 0,02 % | 3,64 h | 8,9 % | 91,1 % |
| #4 | 8,3 min | 74,9 dias | 0,01 % | 3,51 h | 4,0 % | 96,0 % |
| T2/T4 | 15,1 min | 2,3 h | 11,0 % | 2,29 h | 11,0 % | 89,0 % |
| **Média** | **15,8 min** | — | **2,8 %** | **2,57 h** | **16,1 %** | **83,9 %** |

**Como ler as duas eficiências:**

- **Sobre o lead time**, a eficiência é muito baixa (média de 2,8 %). Isso acontece porque as histórias foram escritas no início do projeto, como backlog do produto, e ficaram na fila até a sprint em que foram puxadas. É o tempo de planejamento do produto, e não um atraso dentro da execução.
- **Sobre o tempo de ciclo**, a eficiência média é de **16,1 %**. Este é o número mais útil para o processo: depois que o trabalho começa, cerca de 84 % do tempo até o item estar no ar é **espera pela revisão**.

## Gargalo

**A espera pela primeira revisão.**

- Em média, um PR esperou **138 minutos (2,3 h)** pela primeira revisão. A revisão e o merge, juntos, levaram menos de 1 minuto em média.
- Nos quatro itens, essa espera ocupou de **59 % a 96 % do tempo de ciclo** (média de 84 %).
- O mesmo padrão aparece nos 6 PRs do período em [metricas-02.md](metricas-02.md): a espera pela primeira revisão ocupa de 89 % a 99,7 % do tempo de espera da mudança, com **mediana de 2,9 h**.

No item #4, parte da espera se deve a uma dependência: o PR #13 foi aberto sobre a branch da #5 e só podia entrar depois do PR #12. Mesmo sem esse item, a média de espera dos outros três continua acima de 1,9 h.

## Melhoria proposta

| Campo | Definição |
|---|---|
| **Mudança no processo** | Todo PR é aberto **já com um revisor designado** (campo *Reviewers*), seguindo um rodízio entre os integrantes. O autor avisa no grupo da equipe. O revisor designado faz a primeira revisão **em até 1 hora** dentro do horário combinado de trabalho. |
| **Responsável** | Raylanna Lara (Scrum Master): acompanha o rodízio e mede o resultado. |
| **Prazo** | Valer a partir do próximo PR e ser avaliada nos **5 PRs integrados seguintes**. |
| **Métrica-alvo** | **Mediana da espera pela primeira revisão de até 1 h** (hoje: **2,9 h**, nos 6 PRs do período). |
| **Como medir** | O mesmo comando de "espera pela 1ª revisão" de [metricas-02.md](metricas-02.md), aplicado aos PRs integrados depois da mudança. |

A ideia é atacar a causa apontada na retrospectiva da Sprint 1: sem um revisor definido, o PR fica esperando até alguém parar o que está fazendo para revisar. Com um nome atribuído, a revisão passa a ter dono.

## Resultado inicial da melhoria (T7)

Aplicamos a priorização de revisão e a designação explícita de revisor na abertura do PR nos pull requests integrados após o ponto de corte da medição inicial (`PR #16`).

### Comparação antes e depois

| Período | PRs medidos | Mediana da espera pela 1ª revisão | Média da espera | Meta (até 1 h) |
|---|---|---|---|---|
| **Antes** (linha de base até PR #16) | 6 PRs (`#8`, `#10`, `#11`, `#12`, `#13`, `#16`) | **2,9 h** (172 min) | 4,7 h (2,3 h nos 4 itens do VSM) | Não atingida |
| **Depois** (PRs integrados em 30/11 após `#16`) | 3 PRs (`#25`, `#26`, `#28`) | **0,38 h** (**22,6 min**) | **24,7 min** | **Atingida** |

### Detalhamento dos PRs medidos no "depois"

| PR | Descrição | Aberto (BRT) | Espera pela 1ª revisão | Merge (BRT) | Observação |
|---|---|---|---|---|---|
| `#25` | Métricas DORA (T5) | 30/11 18:29 | **37,0 min** (0,62 h) | 30/11 19:06 | Revisão priorizada no grupo |
| `#26` | Mapeamento do Fluxo de Valor (T6) | 30/11 18:45 | **22,6 min** (0,38 h) | 30/11 19:08 | Revisão priorizada no grupo |
| `#28` | Uso de IA e Retrospectiva Final (T9) | 30/11 22:27 | **14,5 min** (0,24 h) | 30/11 22:43 | 1º PR aberto já com revisor designado na regra formal da T6 |

**Comando para reproduzir o "depois":**

```bash
gh pr list --state merged --base main --limit 20 \
  --json number,title,createdAt,mergedAt,reviews \
  --jq '.[] | select(.number > 16)
        | ([.reviews[] | select(.author.login != "copilot-pull-request-reviewer") | .submittedAt | fromdateiso8601] | min) as $r
        | "#\(.number) | \(.title) | aberto=\(.createdAt) | espera_min=\(if $r then ((($r - (.createdAt|fromdateiso8601))/60*10|round)/10) else "N/A" end) | merge=\(.mergedAt)"'
```

**Análise honesta do resultado:**

- A mediana caiu cerca de **87 %** (de **2,9 h** para **22,6 min**), e todos os 3 PRs ficaram abaixo da meta de 1 hora — chegando a **14,5 min** no `PR #28`, aberto já com revisor nomeado.
- **Limitação da amostra:** como a medição foi feita no fechamento da Sprint 2, a amostra tem **3 PRs** (e não os 5 planejados para a avaliação completa), todos de documentação e em um momento em que a equipe estava online em paralelo. O resultado confirma que nomear um responsável reduz drasticamente a fila, mas precisaria ser acompanhado em PRs de código distribuídos ao longo de uma semana normal para confirmar a estabilidade do ganho.

## Limitações

- **Datas do quadro dependem de quem move os cartões.** Os tempos de "Em progresso" medem quando o cartão foi movido, e não quando o trabalho começou de fato. No item #3, parte do desenvolvimento aconteceu antes de o cartão ir para "Em progresso". Nesse caso, o tempo de processamento real é maior do que o registrado, e a eficiência real também.
- **Movimentações fora da ordem.** No item #4, o cartão voltou de "Em revisão" para "Em progresso" por 2 minutos (17:53 -> 17:55, logo antes do merge). Contamos esse intervalo como parte da espera pela revisão, porque o PR já estava aberto e nenhum commit foi feito. Os cartões da T2 e da T4 passaram por "Em revisão" antes de "Em progresso" (ver nota ¹).
- **Amostra pequena.** São só quatro itens na linha de base e três na verificação inicial da melhoria. Os números servem para apontar onde está a espera, e não como uma estatística estável.
- **Retrabalho dentro da espera.** No PR #16, um commit de ajuste (`84490f3`) foi feito enquanto o PR esperava revisão. Contamos esse intervalo como espera.

## Fontes e comandos

**Histórico de colunas do quadro e eventos de cada issue** (troque `N` pelo número da issue: 3, 4, 5, 14 ou 15):

```bash
gh api graphql -F n=N -f query='query($n:Int!){ repository(owner:"Ordep-42", name:"PoeNaLista"){ issue(number:$n){
  number createdAt closedAt
  timelineItems(first:100, itemTypes:[PROJECT_V2_ITEM_STATUS_CHANGED_EVENT, CROSS_REFERENCED_EVENT, CLOSED_EVENT]){
    nodes{ __typename
      ... on ProjectV2ItemStatusChangedEvent{ createdAt previousStatus status }
      ... on CrossReferencedEvent{ createdAt source{ ... on PullRequest{ number } } }
      ... on ClosedEvent{ createdAt } } } } } }' \
  --jq '.data.repository.issue | "#\(.number) criada=\(.createdAt)",
        (.timelineItems.nodes[] | "  \(.createdAt) \(.__typename) \(.previousStatus // "") -> \(.status // "") \(.source.number // "")")'
```

**Abertura, primeira revisão humana e merge de cada PR** (PRs #11, #12, #13 e #16):

```bash
gh pr view N --json number,createdAt,mergedAt,commits,reviews --jq '
  "PR #\(.number) primeiro_commit=\([.commits[].committedDate] | min) aberto=\(.createdAt)
   primeira_revisao=\([.reviews[] | select(.author.login != "copilot-pull-request-reviewer") | .submittedAt] | min)
   merge=\(.mergedAt)"'
```

**Duração do CI na `main` depois de cada merge:**

```bash
gh run list --branch main --event push --limit 20 --json headSha,createdAt,updatedAt \
  --jq '.[] | "\(.headSha[0:7]) inicio=\(.createdAt) fim=\(.updatedAt) duracao_s=\((.updatedAt|fromdateiso8601) - (.createdAt|fromdateiso8601))"'
```

**Datas usadas (UTC):**

| Item | Issue criada | Em progresso | PR aberto | 1ª revisão | Merge | CI terminou |
|---|---|---|---|---|---|---|
| #3 | 16/09 20:21:02 | 16/10 23:32:03 | 16/10 23:51:34 (#11) | 17/10 00:20:58 | 17/10 00:21:05 | 17/10 00:21:31 |
| #5 | 16/09 20:24:40 | 30/11 14:01:44 | 30/11 14:20:11 (#12) | 30/11 17:38:58 | 30/11 17:39:16 | 30/11 17:40:02 |
| #4 | 16/09 20:23:42 | 30/11 14:25:20 | 30/11 14:32:49 (#13) | 30/11 17:54:58 | 30/11 17:55:16 | 30/11 17:55:50 |
| T2/T4 | 30/11 18:37:52 | 30/11 18:30:41 ¹ | 30/11 18:42:22 (#16) | 30/11 20:44:50 | 30/11 20:47:12 | 30/11 20:48:14 |