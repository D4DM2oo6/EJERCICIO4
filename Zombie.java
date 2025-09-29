import java.util.*;

public class Zombie extends Enemigo {
    protected double probMutar = 0.10;

    public Zombie(String nombre) { super(nombre, 250, 20); }

    @Override
    public String tomarTurno(List<Combatiente> jugadores, Random rnd) {
        String pre = inicioDeTurno(jugadores, rnd);
        if (!pre.isEmpty()) return pre; // si pierde turno por inmovilizado/regen/ethereal ya se imprime arriba

        if (rnd.nextBoolean()) {
            List<Combatiente> vivos = new ArrayList<>();
            for (Combatiente c : jugadores) if (c.estaVivo()) vivos.add(c);
            if (vivos.isEmpty()) return nombre + " no tiene a quién atacar.";
            Combatiente obj = vivos.get(rnd.nextInt(vivos.size()));
            return atacar(obj, jugadores, rnd);
        } else {
            if (rnd.nextDouble() < probMutar) {
                return nombre + " siente una transformación... [MUTAR]";
            } else {
                List<Combatiente> vivos = new ArrayList<>();
                for (Combatiente c : jugadores) if (c.estaVivo()) vivos.add(c);
                if (vivos.isEmpty()) return nombre + " no tiene a quién atacar.";
                Combatiente obj = vivos.get(rnd.nextInt(vivos.size()));
                return nombre + " falla en mutar y ataca. " + atacar(obj, jugadores, rnd);
            }
        }
    }
}