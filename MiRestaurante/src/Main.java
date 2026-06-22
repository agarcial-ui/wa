import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import logica.RestauranteFacade;

public class Main {
    public static void main(String[] args) throws IOException {
        // Implementación del Patrón Facade / Singleton
        RestauranteFacade sistema = new RestauranteFacade();

        // CAPA DE PERSISTENCIA: Estructuración segura de la BD
        try {
            java.sql.Connection conn = datos.ConexionSQL.conectar();
            java.sql.Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS pedidos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "tipo_pedido TEXT, "
                    + "mesa INTEGER, "
                    + "estado TEXT, " 
                    + "total REAL)");
            stmt.close();
            System.out.println("[DB] Arquitectura Relacional de 'pedidos' validada.");
        } catch (Exception e) {
            System.out.println("[DB ERROR CRÍTICO] " + e.getMessage());
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        // ENDPOINT 1: Recibe datos del Factory Method del Mesero
        server.createContext("/api/nuevoPedido", exchange -> {
            String tipoPedido = "Mesa";
            int nroMesa = 1;
            double montoTotal = 0.0;

            String query = exchange.getRequestURI().getQuery();
            if (query != null) {
                String[] pares = query.split("&");
                for (String par : pares) {
                    String[] llaveValor = par.split("=");
                    if (llaveValor.length == 2) {
                        String llave = llaveValor[0];
                        String valor = java.net.URLDecoder.decode(llaveValor[1], "UTF-8");
                        
                        if (llave.equals("tipo")) tipoPedido = valor;
                        else if (llave.equals("mesa")) nroMesa = Integer.parseInt(valor);
                        else if (llave.equals("total")) montoTotal = Double.parseDouble(valor);
                    }
                }
            }

            sistema.registrarNuevoPedido(tipoPedido, nroMesa, montoTotal);
            
            String respuesta = "Comanda procesada";
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, respuesta.length());
            try (OutputStream os = exchange.getResponseBody()) { os.write(respuesta.getBytes()); }
        });

        // ENDPOINT 2: Generación JSON para Monitor de Cocina y Caja
        server.createContext("/api/obtenerPedidos", exchange -> {
            String json = "[";
            try {
                java.sql.Connection conn = datos.ConexionSQL.conectar();
                java.sql.Statement stmt = conn.createStatement();
                java.sql.ResultSet rs = stmt.executeQuery("SELECT * FROM pedidos ORDER BY id ASC");
                
                boolean primero = true;
                while (rs.next()) {
                    if (!primero) json += ",";
                    
                    // Aseguramos que si la BD tiene nulos, el Frontend no falle
                    String estadoDB = rs.getString("estado");
                    if (estadoDB == null || estadoDB.trim().isEmpty()) {
                        estadoDB = "Recibido"; 
                    }
                    
                    json += String.format("{\"id\":%d, \"tipo\":\"%s\", \"mesa\":%d, \"estado\":\"%s\", \"total\":%.2f}", 
                        rs.getInt("id"), 
                        rs.getString("tipo_pedido"), 
                        rs.getInt("mesa"), 
                        estadoDB, 
                        rs.getDouble("total")
                    );
                    primero = false;
                }
                rs.close();
                stmt.close();
            } catch (Exception e) {
                System.out.println("[API ERROR] " + e.getMessage());
            }
            json += "]";

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            byte[] responseBytes = json.getBytes("UTF-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(responseBytes); }
        });

        // ENDPOINT 3: Controlador de Transición de Estados (HU02 / HU03)
        server.createContext("/api/actualizarEstado", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            int idPedido = -1;
            String nuevoEstado = "";

            if (query != null) {
                String[] pares = query.split("&");
                for (String par : pares) {
                    String[] llaveValor = par.split("=");
                    if (llaveValor.length == 2) {
                        if (llaveValor[0].equals("id")) idPedido = Integer.parseInt(llaveValor[1]);
                        else if (llaveValor[0].equals("estado")) nuevoEstado = java.net.URLDecoder.decode(llaveValor[1], "UTF-8");
                    }
                }
            }

            if (idPedido != -1 && !nuevoEstado.isEmpty()) {
                try {
                    java.sql.Connection conn = datos.ConexionSQL.conectar();
                    java.sql.PreparedStatement pstmt = conn.prepareStatement("UPDATE pedidos SET estado = ? WHERE id = ?");
                    pstmt.setString(1, nuevoEstado);
                    pstmt.setInt(2, idPedido);
                    pstmt.executeUpdate();
                    pstmt.close();
                } catch (Exception e) {
                    System.out.println("[SQL UPDATE ERROR] " + e.getMessage());
                }
            }

            String respuesta = "Actualizado";
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, respuesta.length());
            try (OutputStream os = exchange.getResponseBody()) { os.write(respuesta.getBytes()); }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("=== SISTEMA DE RESTAURANTE INICIADO ===");
        System.out.println("Backend escuchando en: http://localhost:8080");
    }
}