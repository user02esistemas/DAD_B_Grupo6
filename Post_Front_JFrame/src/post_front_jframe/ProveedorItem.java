package post_front_jframe;

/**
 * Item para representar Proveedores dentro de Combos Swing.
 */
public class ProveedorItem {
    public Integer id;
    public String nombre;

    public ProveedorItem(Integer id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
