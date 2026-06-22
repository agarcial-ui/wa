package logica;

import java.util.ArrayList;
import java.util.List;
import modelo.Pedido;

public class GestorPedidos {
    private static GestorPedidos instancia;
    private List<Pedido> listaPedidos;

    private GestorPedidos() {
        listaPedidos = new ArrayList<>();
    }

    public static synchronized GestorPedidos getInstancia() {
        if (instancia == null) {
            instancia = new GestorPedidos();
        }
        return instancia;
    }

    public void agregarPedido(Pedido p) {
        listaPedidos.add(p);
    }

    public List<Pedido> getPedidos() {
        return listaPedidos;
    }
}