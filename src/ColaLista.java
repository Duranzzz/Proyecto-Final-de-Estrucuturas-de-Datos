package SistemaBancario;

public class ColaLista {
    Node first;
    Node last;

    public ColaLista() {
        first = null;
        last = null;
    }

    public boolean estaVacio(){return first == null;}

    public void encolar(Ticket ticket){
        Node newNode = new Node(ticket);
        if (estaVacio()) {
            first = last = newNode;
        } else {
            last.setNext(newNode);
            last = newNode;
        }
    }

    public Ticket desencolar(){
        if (estaVacio()) {
            return null;
        } else {
            Ticket ticket = first.getTicket();
            first = first.getNext();
            if (first == null) last = null;
            return ticket;
        }
    }

    public Ticket obtener(int numero){
        Node aux = first;
        while(aux != null){
            if (numero == aux.getTicket().getNumero()){
                return aux.getTicket();
            }
            aux = aux.getNext();
        }
        return null;
    }

    public Ticket remover(int numero) {
        Node actual = this.first;
        Node anterior = null;

        while (actual != null) {

            // Si encontramos el número
            if (actual.getTicket().getNumero() == numero) {

                // Caso A: Es el primer elemento de la cola
                if (anterior == null) {
                    this.first = actual.getNext();
                }
                // Caso B: Está en el medio o al final
                else {
                    anterior.setNext(actual.getNext());
                }

                return actual.getTicket(); // Lo devolvemos y terminamos
            }

            // Si no es el número, avanzamos al siguiente nodo
            anterior = actual;
            actual = actual.getNext();
        }

        // Si terminamos de recorrer la cola y no lo encontramos
        return null;
    }
}
