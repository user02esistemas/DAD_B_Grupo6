import com.pos.web.helper.JsonHelper;
import com.pos.dto.ProductoDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public class JsonTest {
    public static void main(String[] args) {
        ProductoDTO p = new ProductoDTO();
        p.setId(1);
        p.setNombre("Test");
        p.setPrecio(new BigDecimal("10.50"));
        p.setCreatedAt(LocalDateTime.now());
        System.out.println("JSON: " + JsonHelper.toJson(p));
    }
}
