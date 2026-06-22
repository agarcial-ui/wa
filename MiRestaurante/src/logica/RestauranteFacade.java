package logica;

import datos.PedidoDAO;
import modelo.Pedido;

public class RestauranteFacade {
    private PedidoDAO dao;
    private Notificador notificador;
    private GestorPedidos gestor;

    public RestauranteFacade() {
        this.dao = new PedidoDAO();
        this.notificador = new Notificador();
        this.gestor = GestorPedidos.getInstancia();
    }

    public void registrarNuevoPedido(String tipo, int mesa, double total) {
        // 1. Usa el Factory para crear
        Pedido p = PedidoFactory.crearPedido(tipo, mesa, total);
        
        // 2. Lo guarda en el Singleton de memoria
        gestor.agregarPedido(p);
        
        // 3. Lo guarda en la Base de Datos
        dao.insertarPedido(p);
        
        // 4. Notifica
        notificador.notificar("Nuevo pedido registrado para la mesa " + mesa, null);
    }
}