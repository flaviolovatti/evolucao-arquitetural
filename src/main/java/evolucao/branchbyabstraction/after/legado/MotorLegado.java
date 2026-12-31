package evolucao.branchbyabstraction.after.legado;

import evolucao.branchbyabstraction.Pedido;
import evolucao.branchbyabstraction.Precos;
import evolucao.branchbyabstraction.after.MotorDePrecos;

/** O cálculo antigo, agora atrás da costura. Não mudou uma linha da regra. */
public final class MotorLegado implements MotorDePrecos {

    @Override
    public long total(Pedido p) {
        long bruto = Precos.unitario(p.sku()) * p.quantidade();
        return "app".equals(p.canal()) ? bruto * 95 / 100 : bruto;   // o desconto é truncado
    }
}
