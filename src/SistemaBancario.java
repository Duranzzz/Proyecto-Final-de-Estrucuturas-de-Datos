package SistemaBancario;

public class SistemaBancario {
    // Colas de tipos de tickets
    private ColaLista general = new ColaLista();
    private ColaLista preferencial = new ColaLista();
    private ColaLista cambioMoneda = new ColaLista();
    private int generadorDeNumeros; // generador de numeros de ticket (1, 2, 3, ...), no vuelve atrás
    private int cantidadTotal; // cantidad total de nodos ACTUALES (1, -1, -1, 1, 1...)
    private int cantidadMaxima; // cantidad máxima de nodos en todas las colas (la suma de todos los nodos de
                                // las 3 colas)
    private int generalesAtentidos; // cantidad de generales atendidos hasta el momento, puede ser mas de 2 si ees
                                    // que no hay cambios de moneda

    public SistemaBancario() {
        generadorDeNumeros = 0;
        cantidadTotal = 0;
        cantidadMaxima = 500;
        generalesAtentidos = 0;
    }

    public Ticket registrar(String tipo) {
        if (cantidadTotal >= cantidadMaxima)
            throw new RuntimeException("Cantidad máxima del sistema sobrepasada");

        generadorDeNumeros++;
        cantidadTotal++; // se suma uno por que entrará a la cola de una u otra manera
        Ticket ticket = new Ticket(generadorDeNumeros, tipo);
        if (tipo.equals("PREFERENCIAL")) { // .equals se usa para comparar strings/objetos
            preferencial.encolar(ticket);
        } else if (tipo.equals("MONEDA")) {
            cambioMoneda.encolar(ticket);
        } else if (tipo.equals("GENERAL")) {
            general.encolar(ticket);
        } else {
            throw new RuntimeException("Tipo de ticket inválido");
        }
        return ticket;
    }

    public Ticket atender() {
        if (general.estaVacio() && cambioMoneda.estaVacio() && preferencial.estaVacio()) {
            throw new RuntimeException("Sin tickets por atender");
        }

        cantidadTotal--; // Se resta uno por que será atentido (no importa el ticket pero se asegura que
                         // alguien se irá)

        if (!preferencial.estaVacio()) {
            return preferencial.desencolar();
        }

        if (generalesAtentidos >= 2 && !cambioMoneda.estaVacio()) {
            generalesAtentidos = 0;
            return cambioMoneda.desencolar();
        }

        if (!general.estaVacio()) {
            generalesAtentidos++;
            return general.desencolar();
        }

        return cambioMoneda.desencolar();
    }

    public void mostrar() {
        Node auxGeneral = general.first;
        Node auxCambioMoneda = cambioMoneda.first;
        Node auxPreferencial = preferencial.first;

        while (auxGeneral != null || auxCambioMoneda != null || auxPreferencial != null) {
            Ticket tGeneral = (auxGeneral != null) ? auxGeneral.getTicket() : null;
            Ticket tCambioMoneda = (auxCambioMoneda != null) ? auxCambioMoneda.getTicket() : null;
            Ticket tPreferencial = (auxPreferencial != null) ? auxPreferencial.getTicket() : null;

            // Pasamos los tickets (que ahora pueden ser null) al método min
            Ticket minimo = min(tGeneral, tCambioMoneda, tPreferencial);
            System.out.print("[" + minimo.getNumero() + ", " + minimo.getTipo() + "] -> ");
            if (minimo.getTipo().equals("PREFERENCIAL")) {
                auxPreferencial = auxPreferencial.getNext();
            } else if (minimo.getTipo().equals("MONEDA")) {
                auxCambioMoneda = auxCambioMoneda.getNext();
            } else {
                auxGeneral = auxGeneral.getNext();
            }
        }
        System.out.println("null");
    }

    private Ticket min(Ticket auxGeneral, Ticket auxCambioMoneda, Ticket auxPreferencial) {
        Ticket minimo = null;

        // Asignamos el primer ticket no nulo como nuestro mínimo inicial
        if (auxGeneral != null) {
            minimo = auxGeneral;
        }

        // Comparamos con el de Cambio de Moneda (solo si no es nulo)
        if (auxCambioMoneda != null) {
            // Si minimo aún es null o si el número de este ticket es menor, lo actualizamos
            if (minimo == null || auxCambioMoneda.getNumero() < minimo.getNumero()) {
                minimo = auxCambioMoneda;
            }
        }

        // Comparamos con el Preferencial (solo si no es nulo)
        if (auxPreferencial != null) {
            // Si minimo aún es null o si el número de este ticket es menor, lo actualizamos
            if (minimo == null || auxPreferencial.getNumero() < minimo.getNumero()) {
                minimo = auxPreferencial;
            }
        }

        return minimo;
    }

    public Ticket eliminar(int numero) {
        Ticket ticketEliminado;

        // Buscamos en la primera cola
        ticketEliminado = general.remover(numero);
        if (ticketEliminado != null)
            return ticketEliminado;

        // Si no estaba en la primera, buscamos en la segunda
        ticketEliminado = preferencial.remover(numero);
        if (ticketEliminado != null)
            return ticketEliminado;

        // Si tampoco estaba en la segunda, buscamos en la tercera
        ticketEliminado = cambioMoneda.remover(numero);
        if (ticketEliminado != null)
            return ticketEliminado;

        // Si llega hasta aquí, el ticket no existe en ninguna de las tres
        return null;
    }
}
