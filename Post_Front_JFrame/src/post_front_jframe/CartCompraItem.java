package post_front_jframe;

import java.math.BigDecimal;

/**
 * Item del carrito de compras.
 */
public class CartCompraItem {
    public Integer id;
    public String codigo;
    public String nombre;
    public BigDecimal cantidad;
    public BigDecimal costo;

    public CartCompraItem(Integer id, String codigo, String nombre, BigDecimal cantidad, BigDecimal costo) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.costo = costo != null ? costo : BigDecimal.ZERO;
    }
}
