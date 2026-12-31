package evolucao;

import evolucao.adr.AdrDemo;
import evolucao.branchbyabstraction.BranchByAbstractionDemo;
import evolucao.c4.C4Demo;
import evolucao.evolutionary.EvolutionaryDemo;
import evolucao.fitness.FitnessFunctionsDemo;
import evolucao.parallelrun.ParallelRunDemo;
import evolucao.progressivedelivery.ProgressiveDeliveryDemo;
import evolucao.strangler.StranglerFigDemo;
import evolucao.utilitytree.UtilityTreeDemo;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Ponto de entrada único para todos os exemplos, na ordem de estudo.
 *
 * <pre>
 *   Launcher            lista os exemplos
 *   Launcher 3          roda o exemplo pelo número
 *   Launcher adr        roda o exemplo pelo id
 * </pre>
 *
 * Os exemplos estão em três níveis, e cada nível usa o que o anterior construiu:
 * 1 decidir e documentar, 2 proteger a arquitetura, 3 trocar sem parar.
 * Cada exemplo traz as alternativas lado a lado num pacote só, e cada demo tem o seu próprio {@code main}
 * e pode ser rodada direto pela IDE.
 * Para adicionar um exemplo novo: crie o pacote com a classe {@code XxxDemo} e registre uma linha em {@link #EXAMPLES}.
 */
public final class Launcher {

    @FunctionalInterface
    interface Demo {
        void run(String[] args) throws Exception;
    }

    record Example(String number, String id, String title, String doc, Demo demo) {
    }

    static final List<Example> EXAMPLES = List.of(
            // Nível 1 · Decidir e documentar
            new Example("01", "adr", "Architecture Decision Records com governança checada", "nivel-1/01-adr.html", AdrDemo::main),
            new Example("02", "c4", "Modelo C4 verificado contra o código", "nivel-1/02-c4.html", C4Demo::main),
            new Example("03", "utility-tree", "Utility tree e ATAM: cenários, pesos e pontos de sensibilidade", "nivel-1/03-utility-tree.html", UtilityTreeDemo::main),
            // Nível 2 · Proteger a arquitetura
            new Example("04", "fitness-functions", "Fitness functions", "nivel-2/04-fitness-functions.html", FitnessFunctionsDemo::main),
            new Example("05", "evolutionary", "Arquitetura evolutiva: métricas de acoplamento por release", "nivel-2/05-evolutionary.html", EvolutionaryDemo::main),
            // Nível 3 · Trocar sem parar
            new Example("06", "strangler-fig", "Strangler Fig", "nivel-3/06-strangler-fig.html", StranglerFigDemo::main),
            new Example("07", "branch-by-abstraction", "Branch by Abstraction: trocar um cálculo sem branch longo", "nivel-3/07-branch-by-abstraction.html", BranchByAbstractionDemo::main),
            new Example("08", "parallel-run", "Parallel run: o motor novo calcula ao lado do legado até o corte", "nivel-3/08-parallel-run.html", ParallelRunDemo::main),
            new Example("09", "progressive-delivery", "Canary, feature flags e deploy progressivo", "nivel-3/09-progressive-delivery.html", ProgressiveDeliveryDemo::main)
    );

    private Launcher() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            printList();
            return;
        }
        Optional<Example> found = find(args[0]);
        if (found.isEmpty()) {
            System.out.println("Exemplo não encontrado: " + args[0]);
            printList();
            System.exit(1);
        }
        Example e = found.get();
        System.out.printf("▶ %s %s  (página: docs/%s)%n", e.number(), e.title(), e.doc());
        e.demo().run(Arrays.copyOfRange(args, 1, args.length));
    }

    static Optional<Example> find(String key) {
        String k = key.toLowerCase();
        return EXAMPLES.stream()
                .filter(e -> e.number().equals(k) || e.id().equals(k) || String.valueOf(Integer.parseInt(e.number())).equals(k))
                .findFirst();
    }

    private static void printList() {
        System.out.println("Uso: Launcher <número|id>\n");
        for (Example e : EXAMPLES) {
            System.out.printf("  %s  %-20s %s%n", e.number(), e.id(), e.title());
        }
    }
}
