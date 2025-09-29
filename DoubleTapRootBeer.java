import java.util.*;

public class DoubleTapRootBeer extends Bebida {
    public DoubleTapRootBeer() { super("DoubleTap Root Beer", "+33% daño por 1 turno."); }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        self.setDmgBonus(1.33, 1);
        return self.getNombre() + " activa DoubleTap: +33% por 1 turno.";
    }

    @Override
    public Bebida clonar() { return new DoubleTapRootBeer(); }
}