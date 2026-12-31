package evolucao.branchbyabstraction.after.novo;

import evolucao.branchbyabstraction.Pedido;
import evolucao.branchbyabstraction.Precos;
import evolucao.branchbyabstraction.after.MotorDePrecos;

/**
 * O cálculo novo. Entra no mesmo branch principal que o legado, atrás da flag, desligado para todos
 * até alguém decidir ligar. Arredonda o desconto (meio para cima), o que muda alguns centavos.
 */
public final class MotorNovo implements MotorDePrecos {

    @Override
    public long total(Pedido p) {
        long bruto = Precos.unitario(p.sku()) * p.quantidade();
        return "app".equals(p.canal()) ? Math.round(bruto * 0.95) : bruto;   // arredondamento meio para cima
    }
}
