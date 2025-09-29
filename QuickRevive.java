import java.util.*;

public class QuickRevive extends Bebida {
    public QuickRevive() { super("Quick-Revive", "Regenera 20 HP por 2 turnos."); }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        self.setRegen(20, 2);
        return self.getNombre() + " activa Quick-Revive: regenera 20 por 2 turnos.";
    }

    @Override
    public Bebida clonar() { return new QuickRevive(); }
}