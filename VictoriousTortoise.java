import java.util.*;

public class VictoriousTortoise extends Bebida {
    public VictoriousTortoise() { super("VictoriousTortoise", "Blindaje +40 (absorbe daño hasta agotarse)."); }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        self.addArmor(40);
        return self.getNombre() + " activa VictoriousTortoise: blindaje +40.";
    }

    @Override
    public Bebida clonar() { return new VictoriousTortoise(); }
}