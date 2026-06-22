const IP_SERVIDOR = "192.168.100.13"; // Tu IP
const PUERTO = "8080"; 

let mesaActual = 1;

// CONTROL DE PESTAÑAS (Interfáz Gráfica)
function cambiarVista(vistaId) {
    document.querySelectorAll('.vista').forEach(vista => {
        vista.classList.remove('activa');
        vista.classList.add('oculta');
    });
    document.querySelectorAll('.btn-nav').forEach(btn => btn.classList.remove('activo'));
    
    document.getElementById('vista-' + vistaId).classList.remove('oculta');
    document.getElementById('vista-' + vistaId).classList.add('activa');
    document.getElementById('btn-' + vistaId).classList.add('activo');
}

// HU01: MESERO - Envía el pedido al Facade y usa Factory Method para el tipo
function enviarPedido(plato, precio) {
    const selectorModo = document.getElementById('selector-tipo');
    const modalidad = selectorModo ? selectorModo.value : "Mesa";

    // Enviamos los datos reales a SQLite
    fetch(`http://${IP_SERVIDOR}:${PUERTO}/api/nuevoPedido?tipo=${encodeURIComponent(modalidad + ' - ' + plato)}&mesa=${mesaActual}&total=${precio}`)
        .then(response => response.text())
        .then(data => {
            let divNotificacion = document.getElementById('notificacion-mesero');
            divNotificacion.innerHTML = `✅ ${data} enviado a Cocina`;
            setTimeout(() => divNotificacion.innerHTML = "", 3000);
            mesaActual++; 
            cargarPedidosDesdeBaseDeDatos(); // Forzar actualización inmediata
        })
        .catch(error => alert("Error crítico: Servidor Java apagado o inaccesible."));
}

// POLLING ACTIVO: Comunicación asíncrona sin recargar la página (Patrón Observer adaptado)
function cargarPedidosDesdeBaseDeDatos() {
    fetch(`http://${IP_SERVIDOR}:${PUERTO}/api/obtenerPedidos`)
        .then(response => response.json())
        .then(pedidos => {
            actualizarMonitorCocina(pedidos);
            actualizarMonitorCaja(pedidos);
        })
        .catch(error => console.log("Sondeo activo: Esperando conexión..."));
}

// HU02: COCINA - Filtra y muestra solo comandas en estado "Recibido"
function actualizarMonitorCocina(pedidos) {
    let listaCocina = document.getElementById('lista-pedidos-cocina');
    if (!listaCocina) return;

    // Filtro estricto: Ocultar los que ya están Listos o Cerrados
    let pendientes = pedidos.filter(p => p.estado !== "Listo" && p.estado !== "Cerrado");

    if (pendientes.length === 0) {
        listaCocina.innerHTML = '<p class="texto-vacio">No hay comandas pendientes de preparación.</p>';
        return;
    }

    listaCocina.innerHTML = ''; 
    pendientes.forEach(pedido => {
        let ticket = document.createElement('div');
        ticket.className = 'ticket';
        ticket.innerHTML = `
            <div>
                <strong>TICKET #${pedido.id} | MESA ${pedido.mesa}</strong> <br> 
                📋 <strong>Detalle:</strong> ${pedido.tipo} <br>
                <span style="color: #d9534f; font-weight: bold;">Estado: En Preparación</span>
            </div>
            <button onclick="cambiarEstadoPedido(${pedido.id}, 'Listo')" class="btn-accion btn-verde">Marcar como Listo ✓</button>
        `;
        listaCocina.appendChild(ticket);
    });
}

// HU03: CAJA - Filtra y muestra solo comandas en estado "Listo"
function actualizarMonitorCaja(pedidos) {
    let listaCaja = document.getElementById('lista-pedidos-caja');
    if (!listaCaja) return;

    // Filtro estricto: Mostrar SOLO los que la cocina marcó como "Listo"
    let listosParaCobrar = pedidos.filter(p => p.estado === "Listo");

    if (listosParaCobrar.length === 0) {
        listaCaja.innerHTML = '<p class="texto-vacio">No hay mesas pendientes de cobro.</p>';
        return;
    }

    listaCaja.innerHTML = ''; 
    listosParaCobrar.forEach(pedido => {
        let ticketCaja = document.createElement('div');
        ticketCaja.className = 'ticket';
        ticketCaja.style.borderLeftColor = '#4CAF50';
        ticketCaja.innerHTML = `
            <div>
                <strong>TICKET #${pedido.id} | MESA ${pedido.mesa}</strong> <br> 
                📋 <strong>Detalle:</strong> ${pedido.tipo} <br>
                💰 <strong>Monto a Facturar:</strong> S/ ${pedido.total.toFixed(2)}
            </div>
            <button onclick="cambiarEstadoPedido(${pedido.id}, 'Cerrado')" class="btn-accion btn-azul">Procesar Pago y Facturar</button>
        `;
        listaCaja.appendChild(ticketCaja);
    });
}

// ACTUALIZADOR DE ESTADOS (Conecta con el Endpoint 3 del Backend)
function cambiarEstadoPedido(id, nuevoEstado) {
    fetch(`http://${IP_SERVIDOR}:${PUERTO}/api/actualizarEstado?id=${id}&estado=${encodeURIComponent(nuevoEstado)}`)
        .then(response => response.text())
        .then(() => cargarPedidosDesdeBaseDeDatos())
        .catch(error => console.error("Error SQL al actualizar:", error));
}

// Iniciar el ciclo de sondeo cada 2 segundos
setInterval(cargarPedidosDesdeBaseDeDatos, 2000);
// Ejecutar una vez al cargar la página
cargarPedidosDesdeBaseDeDatos();