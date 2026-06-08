import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Processo Cliente — Jogo do Cofre Digital
 *
 * Lê o nome e o número do utilizador via terminal, conecta-se ao servidor
 * via TCP, envia os dados e exibe a resposta recebida.
 *
 * Uso:
 *   java Cliente [host] [porta]
 *   Exemplo: java Cliente localhost 12345
 */
public class Cliente {

    // Configurações padrão de conexão
    private static final String HOST_PADRAO  = "localhost";
    private static final int    PORTA_PADRAO = 12345;

    public static void main(String[] args) {
        String host  = HOST_PADRAO;
        int    porta = PORTA_PADRAO;

        // Permite configurar host e porta via argumentos
        if (args.length >= 1) host  = args[0];
        if (args.length >= 2) {
            try {
                porta = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("[Cliente] Porta inválida, usando porta padrão: " + PORTA_PADRAO);
            }
        }

        Scanner scanner = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║        CLIENTE — COFRE DIGITAL       ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("Servidor: " + host + ":" + porta);
        System.out.println();

        // Conecta ao servidor ANTES de coletar os dados do jogador,
        // assim a thread já é criada no servidor enquanto o usuário ainda digita.
        System.out.println("[Cliente] Conectando ao servidor " + host + ":" + porta + "...");

        try (
            Socket socket = new Socket(host, porta);
            ObjectOutputStream saida  = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream  entrada = new ObjectInputStream(socket.getInputStream())
        ) {
            System.out.println("[Cliente] Conectado! Agora preencha os dados da jogada.\n");

            // Leitura do nome do jogador (conexão já está ativa)
            System.out.print("Digite seu nome: ");
            String nome = scanner.nextLine().trim();
            if (nome.isEmpty()) {
                System.err.println("[Cliente] Nome não pode ser vazio.");
                return;
            }

            // Leitura e validação do número apostado
            int aposta = -1;
            while (aposta < 0 || aposta > 999) {
                System.out.print("Digite um número entre 0 e 999: ");
                try {
                    aposta = Integer.parseInt(scanner.nextLine().trim());
                    if (aposta < 0 || aposta > 999) {
                        System.out.println("[Cliente] Número fora do intervalo. Tente novamente.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("[Cliente] Entrada inválida. Digite apenas números inteiros.");
                }
            }

            // Monta e envia o pedido ao servidor
            Pedido pedido = new Pedido(nome, aposta);
            System.out.println("\n[Cliente] Enviando pedido...");
            saida.writeObject(pedido);
            saida.flush();

            // Aguarda e recebe a resposta
            Resposta resposta = (Resposta) entrada.readObject();

            // Exibe o resultado para o utilizador
            System.out.println("\n══════════════════════════════════════");
            System.out.println("  RESULTADO:");
            System.out.println("  " + resposta.getMensagem());
            System.out.println("══════════════════════════════════════\n");

        } catch (ConnectException e) {
            System.err.println("[Cliente] Não foi possível conectar ao servidor. Verifique se ele está em execução.");
        } catch (ClassNotFoundException e) {
            System.err.println("[Cliente] Erro ao interpretar resposta do servidor: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[Cliente] Erro de comunicação: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}
