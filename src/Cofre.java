/**
 * Classe que representa o estado compartilhado do cofre digital.
 *
 * O fundo é uma variável compartilhada entre todas as threads.
 * O acesso é sincronizado para garantir consistência em ambiente multithreaded.
 *
 * Regras do fundo:
 *  - Começa em R$ 0
 *  - Cresce R$ 2 por cada jogador (independente de ganhar ou perder)
 *  - Quando alguém acerta, recebe 60% do fundo acumulado e o fundo zera
 */
public class Cofre {

    // Fundo acumulado compartilhado entre todas as threads
    private double fundo = 0.0;

    /**
     * Processa a jogada de um cliente de forma sincronizada.
     *
     * @param pedido         Pedido enviado pelo cliente
     * @param numeroServidor Número aleatório gerado pelo servidor
     * @return Resposta a ser enviada ao cliente
     */
    public synchronized Resposta processarJogada(Pedido pedido, int numeroServidor) {
        // Incrementa o fundo (R$ 2 por jogada, acontece sempre)
        fundo += 2.0;

        String nome   = pedido.getNome();
        int aposta    = pedido.getAposta();
        String mensagem;

        if (aposta == numeroServidor) {
            // Cliente acertou: recebe 60% do fundo
            double premio = fundo * 0.60;
            mensagem = String.format(
                "Cofre aberto, %s! Ganhou R$ %.2f (número sorteado era %d).",
                nome, premio, numeroServidor
            );
            System.out.printf("[Cofre] %s ACERTOU! Prêmio: R$ %.2f | Fundo era: R$ %.2f%n",
                nome, premio, fundo);

            // Zera o fundo após o prêmio ser pago
            fundo = 0.0;
        } else {
            // Cliente errou
            mensagem = String.format(
                "Código errado, %s. O cofre tem R$ %.2f acumulados. (Você apostou %d, o número era %d)",
                nome, fundo, aposta, numeroServidor
            );
            System.out.printf("[Cofre] %s errou. Apostou: %d | Número era: %d | Fundo: R$ %.2f%n",
                nome, aposta, numeroServidor, fundo);
        }

        return new Resposta(mensagem);
    }

    /**
     * Retorna o valor atual do fundo (para fins de monitoramento).
     */
    public synchronized double getFundo() {
        return fundo;
    }
}
