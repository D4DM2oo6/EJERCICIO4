import java.util.*;

public class DobleShotRootBeer extends Bebida {
    public DobleShotRootBeer() { super("DobleShot Root Beer", "x2.0 ataque por 1 turno."); }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        self.setAtkMult(2.0, 1);
        return self.getNombre() + " activa DobleShot: ataque x2 por 1 turno.";
    }

    @Override
    public Bebida clonar() { return new DobleShotRootBeer(); }
}