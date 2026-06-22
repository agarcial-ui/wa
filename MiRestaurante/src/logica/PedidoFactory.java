package logica;

import modelo.Pedido;
import modelo.PedidoMesa;
import modelo.PedidoDelivery;

public class PedidoFactory {
    public static Pedido crearPedido(String tipo, int mesa, double total) {
        if (tipo.equalsIgnoreCase("Mesa")) {
            return new PedidoMesa(mesa, total);
        } else if (tipo.equalsIgnoreCase("Delivery")) {
            return new PedidoDelivery(total);
        }
        return null;
    }
}