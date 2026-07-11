package post_front_jframe;

import java.math.BigDecimal;

/**
 * Item del carrito de ventas.
 */
public class CartItem {
    public Integer id;
    public String codigo;
    public String nombre;
    public BigDecimal cantidad;
    public BigDecimal precio;

    public CartItem(Integer id, String codigo, String nombre, BigDecimal cantidad, BigDecimal precio) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precio = precio;
    }
}
