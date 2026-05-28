import java.io.Serializable;

/**
 * Objeto de resposta enviado pelo servidor ao cliente.
 * Contém a mensagem resultante da tentativa do jogador.
 */
public class Resposta implements Serializable {

    private static final long serialVersionUID = 2L;

    private String mensagem;

    public Resposta(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getMensagem() {
        return mensagem;
    }

    @Override
    public String toString() {
        return "Resposta{mensagem='" + mensagem + "'}";
    }
}
