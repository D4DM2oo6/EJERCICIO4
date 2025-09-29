import java.util.*;

public class DeadshotDaiquiri extends Bebida {
    public DeadshotDaiquiri() { super("Deadshot Daiquiri", "+40% daño (crítico) por 2 turnos."); }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        self.setCrit(1.40, 2);
        return self.getNombre() + " activa Deadshot: +40% daño por 2 turnos.";
    }

    @Override
    public Bebida clonar() { return new DeadshotDaiquiri(); }
}