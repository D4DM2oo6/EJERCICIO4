import java.util.*;

public abstract class Bebida {
    protected String nombre;
    protected String descripcion;

    public Bebida(String nombre, String descripcion) {
        this.nombre = nombre; this.descripcion = descripcion;
    }

    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }

    public boolean requiereObjetivo() { return false; }

    public abstract String usarBebida(Combatiente self,
                                      List<Combatiente> aliados,
                                      List<Combatiente> enemigos,
                                      Integer objetivoIndex,
                                      Random rnd);

    public abstract Bebida clonar();
}