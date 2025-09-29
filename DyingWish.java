import java.util.*;

public class DyingWish extends Bebida {
    public DyingWish() { super("Dying Wish", "Si un golpe te mata, una vez quedas a 1 HP."); }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        self.activarDyingWish();
        return self.getNombre() + " activa Dying Wish: sobrevivirá una vez a 1 HP.";
    }

    @Override
    public Bebida clonar() { return new DyingWish(); }
}