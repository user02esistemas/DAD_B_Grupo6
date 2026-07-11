package post_front_jframe;

/**
 * Item para representar Clientes dentro de Combos Swing.
 */
public class ClienteItem {
    public Integer id;
    public String label;

    public ClienteItem(Integer id, String label) {
        this.id = id;
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
