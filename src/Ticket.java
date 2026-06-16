package SistemaBancario;

public class Ticket {
    private int numero;
    private String tipo; // "GENERAL", "PREFERENCIAL", "MONEDA"

    public Ticket(int numero, String tipo) {
        this.numero = numero;
        this.tipo = tipo;
    }

    // getters and setters
    public int getNumero() {return numero;}
    public String getTipo() {return tipo;}
    public void setNumero(int numero) {this.numero = numero;}
    public void setTipo(String tipo) {this.tipo = tipo;}
}