package modelo;

public abstract class Pedido {
    protected int id;
    protected int mesa;
    protected String tipoPedido;
    protected String estado;
    protected double total;

    public Pedido(int mesa, String tipoPedido, double total) {
        this.mesa = mesa;
        this.tipoPedido = tipoPedido;
        this.estado = "Recibido";
        this.total = total;
    }

    public int getMesa() { return mesa; }
    public String getTipoPedido() { return tipoPedido; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public double getTotal() { return total; }
}