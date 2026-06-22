package logica;

import java.util.ArrayList;
import java.util.List;

public class Notificador {
    private List<Observer> suscriptores = new ArrayList<>();

    public void suscribir(Observer obs) { suscriptores.add(obs); }

    public void notificar(String mensaje, Observer remitente) {
        for (Observer obs : suscriptores) {
            // AQUÍ ESTÁ LA SOLUCIÓN: Si el que envía es la Cocina, la Cocina no recibe la alerta
            if (obs != remitente) {
                obs.actualizar(mensaje);
            }
        }
    }
}