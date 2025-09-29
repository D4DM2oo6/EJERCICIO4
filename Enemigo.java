import java.util.*;

public abstract class Enemigo extends Combatiente {
    public Enemigo(String nombre, int vida, int ataqueBase) { super(nombre, vida, ataqueBase); }

    public abstract String tomarTurno(List<Combatiente> jugadores, Random rnd);
}