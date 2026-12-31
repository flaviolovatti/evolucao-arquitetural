package evolucao.strangler;

import evolucao.strangler.after.Comparador;
import evolucao.strangler.after.Fachada;
import evolucao.strangler.after.Requisicao;
import evolucao.strangler.after.Resposta;
import evolucao.strangler.after.SistemaLegado;
import evolucao.strangler.after.SistemaNovo;
import evolucao.strangler.before.VirandoAChave;
import evolucao.common.Checks;
import evolucao.common.Console;

import java.util.Set;
import java.util.TreeSet;

/**
 * Strangler Fig: migrar um sistema legado rota por rota, atrás de uma fachada.
 * Cenário: o sistema de um restaurante (cardápio, reservas, pedidos). Quatro cenários: a virada de chave,
 * a comparação em sombra, o canário com volta automática e o estado final da migração.
 */
public final class StranglerFigDemo {

    public static void main(String[] args) {
        cenario1ViradaDeChave();
        cenario2Sombra();
        cenario3Canario();
        cenario4Aposentadoria();
    }

    /** 100 pedidos de reserva, de 0 a 20 mesas em ciclo. */
    private static Requisicao reserva(int i) {
        return new Requisicao("r" + i, "/reservas", "mesas=" + (i % 21));
    }

    private static void cenario1ViradaDeChave() {
        Console.title("1. Virada de chave: tudo para o sistema novo no mesmo dia");
        SistemaLegado legado = new SistemaLegado();
        VirandoAChave chave = new VirandoAChave(legado);
        chave.virar(new SistemaNovo());
        int diferentes = 0, erros = 0;
        for (int i = 0; i < 100; i++) {
            Requisicao r = reserva(i);
            try {
                if (!chave.atender(r).equals(legado.atender(r))) diferentes++;
            } catch (RuntimeException e) {
                erros++;
            }
        }
        Console.say("100 reservas no primeiro dia: %d respostas diferentes do legado, %d erros para o cliente", diferentes, erros);
        Console.say("os dois defeitos só apareceram com tráfego real, e agora aparecem para todos ao mesmo tempo.");
    }

    private static void cenario2Sombra() {
        Console.title("2. Fachada em sombra: o novo roda de verdade, mas quem responde é o legado");
        SistemaNovo novo = new SistemaNovo();
        Fachada fachada = new Fachada(new SistemaLegado(), novo);
        fachada.mover("/reservas", new Fachada.Rota.Sombra());
        fachada.mover("/cardapio", new Fachada.Rota.Sombra());
        int mudou = 0;
        SistemaLegado referencia = new SistemaLegado();
        for (int i = 0; i < 100; i++) {
            Requisicao r = reserva(i);
            if (!fachada.atender(r).equals(referencia.atender(r))) mudou++;
        }
        fachada.atender(new Requisicao("c1", "/cardapio", ""));
        Console.say("respostas que o cliente viu diferentes do legado: %d (a sombra não afeta ninguém)", mudou);
        Console.say("diferenças reais achadas: %d, diferenças só de formato ignoradas: %d", fachada.diferencas().size(), fachada.cosmeticas());
        fachada.diferencas().stream().limit(3).forEach(d -> Console.say("  · %s", d));
        Console.say("  · ... (mesas=0 e mesas=20 se repetem a cada ciclo)");
        Checks.equal(Set.of("/reservas mesas=0: o novo lançou erro (reservas: mesas deve ser positivo)", "/reservas mesas=20: legado=ok, novo diverge"),
                new TreeSet<>(fachada.diferencas()), "as diferenças reais, inclusive as não impressas, vêm só de mesas=0 e mesas=20");

        novo.corrigirLimite();
        Fachada segunda = new Fachada(new SistemaLegado(), novo);
        segunda.mover("/reservas", new Fachada.Rota.Sombra());
        for (int i = 0; i < 100; i++) segunda.atender(reserva(i));
        Console.say("depois de corrigir a 20ª mesa: %d diferenças. Sobrou o erro de mesas=0:", segunda.diferencas().size());
        segunda.diferencas().stream().limit(1).forEach(d -> Console.say("  · %s", d));
        Console.say("comparador de exemplo: %s / %s / %s",
                Comparador.comparar(new Resposta(200, "x"), new Resposta(200, "x")),
                Comparador.comparar(new Resposta(200, "p=32.50"), new Resposta(200, "p=R$ 32,50")),
                Comparador.comparar(new Resposta(200, "ok"), new Resposta(200, "lotado")));
    }

    private static void cenario3Canario() {
        Console.title("3. Canário: uma fatia do tráfego no novo, e a rota volta sozinha se ele errar");
        SistemaNovo novo = new SistemaNovo();
        novo.corrigirLimite();
        Fachada fachada = new Fachada(new SistemaLegado(), novo);
        fachada.mover("/reservas", new Fachada.Rota.Canario(30));
        int paraOCliente = 0, diferentesDoLegado = 0;
        SistemaLegado referencia = new SistemaLegado();
        for (int i = 0; i < 200; i++) {
            Resposta resposta = fachada.atender(reserva(i));
            if (resposta.status() >= 500) paraOCliente++;
            if (!resposta.equals(referencia.atender(reserva(i)))) diferentesDoLegado++;
        }
        Checks.equal(0, diferentesDoLegado, "no canário, com o limite corrigido e o erro caindo para o legado, o cliente recebe sempre a resposta do legado");
        int[] saude = fachada.saude("/reservas");
        Console.say("200 reservas com 30%% no novo: %d foram para o novo, %d deram erro lá dentro, %d erros chegaram ao cliente", saude[0], saude[1], paraOCliente);
        boolean voltou = fachada.avaliarCanario("/reservas", 0.02, 20);
        Console.say("taxa de erro do novo = %.1f%% (limite 2%%) → volta automática para o legado: %s", 100.0 * saude[1] / saude[0], voltou);
        Console.say("rota agora: %s", texto(fachada.rota("/reservas")));
    }

    private static void cenario4Aposentadoria() {
        Console.title("4. Rota por rota até o legado não ter mais o que atender");
        SistemaNovo novo = new SistemaNovo();
        novo.corrigirLimite();
        Fachada fachada = new Fachada(new SistemaLegado(), novo);
        fachada.mover("/cardapio", new Fachada.Rota.Novo());
        fachada.mover("/pedidos", new Fachada.Rota.Canario(50));
        fachada.mover("/reservas", new Fachada.Rota.Sombra());
        for (String caminho : new String[]{"/cardapio", "/pedidos", "/reservas", "/fidelidade"}) {
            Console.say("%-12s → %s", caminho, texto(fachada.rota(caminho)));
        }
        Console.say("quando todas as rotas estiverem em Novo, o legado sai do ar e a fachada vira só o roteador do sistema novo.");
    }

    private static String texto(Fachada.Rota rota) {
        return switch (rota) {
            case Fachada.Rota.Legado l -> "só o legado";
            case Fachada.Rota.Sombra s -> "sombra: o legado responde e o novo é comparado";
            case Fachada.Rota.Canario c -> "canário: " + c.percentual() + "% no novo";
            case Fachada.Rota.Novo n -> "só o novo";
        };
    }

    private StranglerFigDemo() {
    }
}
