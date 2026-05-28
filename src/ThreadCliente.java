import java.io.*;
import java.net.*;
import java.util.Random;

/**
 * Thread de comunicação com cada cliente conectado.
 *
 * Responsabilidades:
 *  - Receber o objeto Pedido enviado pelo cliente
 *  - Gerar número aleatório entre 0 e 999
 *  - Atualizar o fundo compartilhado de forma sincronizada
 *  - Determinar se o cliente ganhou ou perdeu
 *  - Enviar o objeto Resposta de volta ao cliente
 */
public class ThreadCliente implements Runnable {

    private final Socket socketCliente;
    private final Cofre cofre;

    public ThreadCliente(Socket socketCliente, Cofre cofre) {
        this.socketCliente = socketCliente;
        this.cofre = cofre;
    }

    @Override
    public void run() {
        String enderecoCliente = socketCliente.getInetAddress().getHostAddress();
        System.out.println("[Servidor] Thread iniciada para cliente: " + enderecoCliente);

        try (
            ObjectOutputStream saida  = new ObjectOutputStream(socketCliente.getOutputStream());
            ObjectInputStream  entrada = new ObjectInputStream(socketCliente.getInputStream())
        ) {
            // 1. Receber pedido do cliente
            Pedido pedido = (Pedido) entrada.readObject();
            System.out.println("[Servidor] Pedido recebido: " + pedido);

            // 2. Gerar número aleatório do servidor
            int numeroServidor = new Random().nextInt(1000); // 0 a 999
            System.out.println("[Servidor] Número gerado para " + pedido.getNome() + ": " + numeroServidor);

            // 3. Atualizar fundo e calcular resultado (seção crítica sincronizada)
            Resposta resposta = cofre.processarJogada(pedido, numeroServidor);

            // 4. Enviar resposta ao cliente
            saida.writeObject(resposta);
            System.out.println("[Servidor] Resposta enviada a " + pedido.getNome());

        } catch (ClassNotFoundException e) {
            System.err.println("[Servidor] Erro: objeto desconhecido recebido - " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[Servidor] Erro de I/O na comunicação com cliente: " + e.getMessage());
        } finally {
            try {
                socketCliente.close();
                System.out.println("[Servidor] Conexão encerrada com: " + enderecoCliente);
            } catch (IOException e) {
                System.err.println("[Servidor] Erro ao fechar socket: " + e.getMessage());
            }
        }
    }
}
