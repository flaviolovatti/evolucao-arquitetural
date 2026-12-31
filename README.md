# Caderno de Evolução Arquitetural

Este é um dos cadernos de estudo da [Trilha dos cadernos](https://flaviolovatti.github.io/), que diz por onde começar e onde um continua o outro.

Como uma arquitetura muda sem se perder, em Java puro e sem dependências: decisões registradas e checadas como teste, regras que a esteira cobra a cada commit e as técnicas para trocar uma peça em produção aos poucos. Cada exemplo tem:

- uma **demo executável** (`XxxDemo.java`) que roda as alternativas lado a lado e **falha** se qualquer afirmação dela deixar de valer;
- uma **página em `docs/`** com simulador interativo, diagramas, limites da técnica, técnicas vizinhas e perguntas de entrevista.

As páginas trazem cópias dos trechos marcados com `// <region>` nos arquivos Java, e o `scripts/check_docs.py` confere que as cópias continuam iguais ao código. Não há JUnit: a própria demo é o teste.

## Os três níveis

Estude na ordem: cada nível usa o que o anterior construiu. O [índice](https://flaviolovatti.github.io/evolucao-arquitetural/) mostra o que você domina ao fim de cada nível e guarda, no seu navegador, quais exemplos você já estudou.

1. **Decidir e documentar**: antes de mudar, saber o que foi decidido e por quê, como o sistema está montado de verdade e quais qualidades pesam na escolha.
2. **Proteger a arquitetura**: a regra que mora num documento envelhece. Escrita como código, ela roda a cada commit e mostra se a arquitetura está indo para o lado certo.
3. **Trocar sem parar**: trocar uma peça em produção aos poucos: rota a rota, chamador a chamador, comparando com o legado e liberando para uma fatia de usuários de cada vez.

Antes deste caderno, ajudam a [Clean Architecture](https://flaviolovatti.github.io/arquitetura-de-aplicacao/nivel-3/08-clean-architecture.html) e o [Monolito modular](https://flaviolovatti.github.io/arquitetura-de-aplicacao/nivel-4/10-modular-monolith.html), a forma do código que este caderno protege, e o [DDD estratégico: contextos e ACL](https://flaviolovatti.github.io/software-architecture-learning/architecture/03-bounded-contexts.html), as fronteiras que a migração costuma seguir. Depois dele, vêm a rede de testes que deixa trocar a peça sem mudar o que ela promete ([Characterization tests](https://flaviolovatti.github.io/software-architecture-learning/testing/24-characterization.html), [Consumer-driven contract testing](https://flaviolovatti.github.io/software-architecture-learning/testing/10-contract-testing.html)) e o [Chaos engineering](https://flaviolovatti.github.io/system-design-learning/resilience/92-chaos-engineering.html), que prova em produção que a volta funciona.

## Como rodar

Requer JDK 25 ou mais recente. Não é preciso instalar o Maven: o wrapper (`./mvnw`) baixa a versão certa na primeira execução.

```bash
./mvnw -q compile exec:java                         # lista os exemplos
./mvnw -q compile exec:java -Dexec.args=3           # roda pelo número
./mvnw -q compile exec:java -Dexec.args=adr         # ou pelo id
```

Ou gere o jar uma vez e rode direto:

```bash
./mvnw -q package
java -jar target/evolucao-arquitetural-1.0-SNAPSHOT.jar strangler-fig
```

Na IDE, abra a pasta como projeto Maven (pelo `pom.xml`) e rode o `main` de qualquer `XxxDemo`. A saída das demos é em UTF-8; se os acentos saírem quebrados no terminal, rode com `-Dstdout.encoding=UTF-8`.

## Conferindo as páginas

As páginas são HTML estático, e os trechos de código e as saídas que elas mostram são cópias. Um script confere que elas continuam em dia com o código e entre si (Launcher, navegação, índice, README, links, regiões de código e saídas das demos):

```bash
python3 scripts/check_docs.py              # conferências estáticas
python3 scripts/check_docs.py --run        # também compila e compara as saídas mostradas com as das demos
python3 scripts/check_docs.py --siblings   # também os links para os outros cadernos, clonados ao lado
scripts/run_all.sh                         # roda todas as demos e falha se alguma der erro
```

O GitHub Actions (`.github/workflows/check.yml`) roda, a cada push, o `run_all.sh` e o `check_docs.py --run`. O `--siblings` precisa dos outros cadernos clonados ao lado e fica para rodar localmente.

## Exemplos

| # | Exemplo | Nível | Cenário | Código | Página |
|---|---|---|---|---|---|
| 01 | Architecture Decision Records com governança checada | 1 · Decidir e documentar | Decisões registradas e validadas a cada mudança, como um teste | `adr` | [página](docs/nivel-1/01-adr.html) |
| 02 | Modelo C4 verificado contra o código | 1 · Decidir e documentar | O diagrama de contêineres conferido contra as referências reais das classes | `c4` | [página](docs/nivel-1/02-c4.html) |
| 03 | Utility tree e ATAM: cenários, pesos e pontos de sensibilidade | 1 · Decidir e documentar | "Precisa ser rápido" virando cenários com peso e dificuldade | `utilitytree` | [página](docs/nivel-1/03-utility-tree.html) |
| 04 | Fitness functions | 2 · Proteger | O mesmo pull request, reprovado pela esteira com o motivo | `fitness` | [página](docs/nivel-2/04-fitness-functions.html) |
| 05 | Arquitetura evolutiva: métricas de acoplamento por release | 2 · Proteger | Atalhos de camada contados por release, e a deriva barrada cedo | `evolutionary` | [página](docs/nivel-2/05-evolutionary.html) |
| 06 | Strangler Fig | 3 · Trocar sem parar | Rotas movidas do legado para o sistema novo atrás de uma fachada | `strangler` | [página](docs/nivel-3/06-strangler-fig.html) |
| 07 | Branch by Abstraction: trocar um cálculo sem branch longo | 3 · Trocar sem parar | Um cálculo trocado chamador a chamador, sem branch longo | `branchbyabstraction` | [página](docs/nivel-3/07-branch-by-abstraction.html) |
| 08 | Parallel run: o motor novo calcula ao lado do legado até o corte | 3 · Trocar sem parar | O motor novo ao lado do legado até rodadas sem divergência | `parallelrun` | [página](docs/nivel-3/08-parallel-run.html) |
| 09 | Canary, feature flags e deploy progressivo | 3 · Trocar sem parar | Uma versão nova liberada para uma fatia de cada vez, com volta | `progressivedelivery` | [página](docs/nivel-3/09-progressive-delivery.html) |

O código de cada exemplo fica em `src/main/java/evolucao/<pacote>`.

## Origem

Os nove exemplos vieram de dois cadernos, na reorganização por tema: oito do [software-architecture-learning](https://github.com/flaviolovatti/software-architecture-learning) (antes 27, 28, 29, 06, 31, 05, 22 e 23) e um do [system-design-learning](https://github.com/flaviolovatti/system-design-learning) (antes 57).
