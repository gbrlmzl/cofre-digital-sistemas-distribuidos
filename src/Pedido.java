import java.io.Serializable;

/**
 * Objeto de pedido enviado pelo cliente ao servidor.
 * Contém o nome do jogador e o número apostado.
 */
public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    private int aposta;

    public Pedido(String nome, int aposta) {
        this.nome = nome;
        this.aposta = aposta;
    }

    public String getNome() {
        return nome;
    }

    public int getAposta() {
        return aposta;
    }

    @Override
    public String toString() {
        return "Pedido{nome='" + nome + "', aposta=" + aposta + "}";
    }
}
