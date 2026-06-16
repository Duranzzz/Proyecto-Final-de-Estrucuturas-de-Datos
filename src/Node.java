package SistemaBancario;

public class Node {
    private Node next;
    private Ticket ticket;

    public Node(Ticket ticket) {
        this.ticket = ticket;
        next = null;
    }

    // getters and setters
    public Ticket getTicket() {return ticket;}
    public void setTicket(Ticket ticket) {this.ticket = ticket;}
    public Node getNext() {return next;}
    public void setNext(Node next) {this.next = next;}
}
