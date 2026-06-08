import java.io.*;
import java.net.*;

/**
 * Processo Servidor — Jogo do Cofre Digital
 *
 * Fica à escuta na porta definida (padrão: 12345).
 * Para cada cliente que se conecta, lança uma nova thread (ThreadCliente).
 * Compartilha um único objeto Cofre entre todas as threads para manter
 * o fundo acumulado sincronizado.
 *
 * Uso:
 *   java Servidor [porta]
 *   Exemplo: java Servidor 12345
 */
public class Servidor {

    // Porta padrão de escuta
    private static final int PORTA_PADRAO = 12345;

    public static void main(String[] args) {
        int porta = PORTA_PADRAO;

        // Permite configurar a porta via argumento de linha de comando
        if (args.length > 0) {
            try {
                porta = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("[Servidor] Porta inválida, usando porta padrão: " + PORTA_PADRAO);
            }
        }

        // Objeto compartilhado entre todas as threads (estado do cofre)
        Cofre cofre = new Cofre();

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║       SERVIDOR — COFRE DIGITAL       ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("[Servidor] Aguardando conexões na porta " + porta + "...");
        System.out.println("[Servidor] Pressione Ctrl+C para encerrar.\n");

        // ServerSocket permanece aberto enquanto o servidor estiver rodando
        try (ServerSocket serverSocket = new ServerSocket(porta)) {
            while (true) {
                // Bloqueia até um cliente se conectar
                Socket socketCliente = serverSocket.accept();

                // Número da thread com base nas threads ativas no momento da conexão
                int numeroThread = Thread.activeCount();
                System.out.println("[Servidor] Cliente conectado: "
                    + socketCliente.getInetAddress().getHostAddress()
                    + " | Thread #" + numeroThread + " criada ("
                    + numeroThread + " thread(s) ativa(s))");

                // Cria e inicia uma nova thread para atender esse cliente
                Thread thread = new Thread(new ThreadCliente(socketCliente, cofre));
                thread.setDaemon(true); // Thread encerra junto com o servidor
                thread.start();
            }
        } catch (IOException e) {
            System.err.println("[Servidor] Erro fatal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
