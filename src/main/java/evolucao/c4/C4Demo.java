package evolucao.c4;

import evolucao.c4.after.contabilidade.Livro;
import evolucao.c4.after.pagamentos.ProcessadorDePagamentos;
import evolucao.c4.after.pedidos.ServicoDePedidos;
import evolucao.common.Checks;
import evolucao.common.Console;

import java.util.List;
import java.util.Set;

/**
 * Modelo C4: contexto, contêineres e relações, desenhados e verificados contra o código.
 * O diagrama mente quando ninguém confere. Aqui a conferência lê as referências reais das classes.
 */
public final class C4Demo {

    private static final List<String> PACOTES = List.of("pedidos", "pagamentos", "contabilidade");

    public static void main(String[] args) {
        cenario1Modelo();
        cenario2AntesDoCodigo();
        cenario3DepoisDoCodigo();
    }

    private static void cenario1Modelo() {
        Console.title("1. O modelo C4: contêineres e relações, como o time desenhou");
        Modelo.CONTEINERS.forEach(c -> Console.say("contêiner %-14s pacote %s", c.nome(), c.pacote()));
        Modelo.RELACOES.forEach(r -> Console.say("relação %s → %s (%s)", r.origem(), r.destino(), r.tipo()));
        Console.say("o diagrama diz o que deveria acontecer. A verificação diz o que acontece.");
    }

    private static void cenario2AntesDoCodigo() {
        Console.title("2. O código antes: o serviço de pedidos conhece a contabilidade");
        verificar("evolucao.c4.before.pedidos.ServicoDePedidos");
    }

    private static void cenario3DepoisDoCodigo() {
        Console.title("3. O código depois: pedidos publica um evento, e a contabilidade reage");
        verificar("evolucao.c4.after.pedidos.ServicoDePedidos");
        Console.say("contabilidade e pagamentos, lidos do código: %s / %s",
                Verificador.referenciados(Livro.class, "contabilidade", PACOTES),
                Verificador.referenciados(ProcessadorDePagamentos.class, "pagamentos", PACOTES));

        ServicoDePedidos pedidos = new ServicoDePedidos(new ProcessadorDePagamentos());
        Livro livro = new Livro();
        pedidos.inscrever(livro::aoConcluirPedido);
        pedidos.concluir("p1", 12_000);
        pedidos.concluir("p2", 4_550);
        Checks.equal("p1:12000;p2:4550;", livro.lancamentos(),
                "sem conhecer a contabilidade, cada pedido concluído chega ao livro uma vez, pelo evento, na ordem");
    }

    /** Lê as referências reais da classe de pedidos e confere cada relação que sai dele. */
    private static void verificar(String nomeDaClasse) {
        Class<?> classe;
        try {
            classe = Class.forName(nomeDaClasse);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
        Set<String> reais = Verificador.referenciados(classe, "pedidos", PACOTES);
        Console.say("pedidos referencia, no código: %s", reais);
        List<String> problemas = Modelo.RELACOES.stream()
                .filter(r -> r.origem().equals("Pedidos"))
                .flatMap(r -> Verificador.verificar(r, reais).stream()).toList();
        problemas.forEach(p -> Console.say("  · violação: %s", p));
        if (problemas.isEmpty()) Console.say("  · modelo e código batem");
    }

    private C4Demo() {
    }
}
