# Jogo do Cofre Digital — Documento de Arquitetura

**Disciplina:** Sistemas Distribuídos  
**Tecnologia:** Java (Sockets TCP, Multithreading)  
**Data:** Maio de 2026

---

## 1. Visão Geral

O sistema implementa um jogo cliente/servidor denominado **Cofre Digital**. Clientes conectam-se a um servidor central via TCP e tentam adivinhar um número entre 0 e 999. O servidor mantém um **fundo acumulado compartilhado** entre todas as tentativas, e o cliente que acertar o número sorteado pelo servidor recebe 60% do valor acumulado.

---

## 2. Arquitetura do Sistema

### 2.1 Modelo de Comunicação

O sistema segue o modelo **Cliente-Servidor** clássico com comunicação **TCP (Transmission Control Protocol)**, garantindo entrega confiável e ordenada dos dados.

```
┌──────────────┐    TCP (porta 12345)    ┌──────────────────────────┐
│   Cliente A  │ ───── Pedido ────────►  │                          │
│              │ ◄──── Resposta ───────  │       SERVIDOR           │
└──────────────┘                         │   (ServerSocket)         │
                                         │                          │
┌──────────────┐    TCP (porta 12345)    │  ┌─────────────────────┐ │
│   Cliente B  │ ───── Pedido ────────►  │  │   Thread A          │ │
│              │ ◄──── Resposta ───────  │  │   Thread B    ────► │ │  ┌────────────┐
└──────────────┘                         │  │   Thread C          │ │  │   Cofre    │
                                         │  └──────────┬──────────┘ │  │  (fundo)   │
┌──────────────┐    TCP (porta 12345)    │             │ sincronizado│  └────────────┘
│   Cliente C  │ ───── Pedido ────────►  │             └────────────►│
│              │ ◄──── Resposta ───────  │                          │
└──────────────┘                         └──────────────────────────┘
```

### 2.2 Componentes do Sistema

| Arquivo           | Papel                                 | Tipo          |
|-------------------|---------------------------------------|---------------|
| `Pedido.java`     | Objeto de mensagem Cliente → Servidor | Serializable  |
| `Resposta.java`   | Objeto de mensagem Servidor → Cliente | Serializable  |
| `Cofre.java`      | Estado compartilhado (fundo)          | Monitor Java  |
| `ThreadCliente.java` | Thread de comunicação por cliente  | Runnable      |
| `Servidor.java`   | Processo servidor (main)              | ServerSocket  |
| `Cliente.java`    | Processo cliente (main)               | Socket TCP    |

---

## 3. Fluxo de Execução

### 3.1 Fluxo do Servidor

```
Servidor.main()
    │
    ├── Cria objeto Cofre (fundo = R$ 0)
    │
    ├── Abre ServerSocket na porta 12345
    │
    └── Loop infinito:
            │
            ├── serverSocket.accept()  ← bloqueia até cliente conectar
            │
            ├── Cria ThreadCliente(socket, cofre)
            │
            └── thread.start()  ← nova thread em execução paralela
```

### 3.2 Fluxo da Thread por Cliente (ThreadCliente)

```
ThreadCliente.run()
    │
    ├── Abre ObjectInputStream  (receber objetos)
    ├── Abre ObjectOutputStream (enviar objetos)
    │
    ├── entrada.readObject()  →  Pedido { nome, aposta }
    │
    ├── Gera numeroServidor = Random(0..999)
    │
    ├── cofre.processarJogada(pedido, numeroServidor)   ← SINCRONIZADO
    │       │
    │       ├── fundo += 2.0   (sempre)
    │       │
    │       ├── SE aposta == numeroServidor:
    │       │       premio = fundo * 0.60
    │       │       mensagem = "Cofre aberto, X! Ganhou R$ Y"
    │       │       fundo = 0.0   (zera após prêmio)
    │       │
    │       └── SENÃO:
    │               mensagem = "Código errado, X. O cofre tem R$ Y acumulados."
    │
    ├── saida.writeObject(Resposta { mensagem })
    │
    └── Fecha socket
```

### 3.3 Fluxo do Cliente

```
Cliente.main()
    │
    ├── Lê nome do usuário (stdin)
    ├── Lê número apostado (stdin) — valida intervalo [0, 999]
    │
    ├── Cria Pedido { nome, aposta }
    │
    ├── new Socket(host, porta)  ← conecta ao servidor
    │
    ├── saida.writeObject(pedido)   → envia ao servidor
    │
    ├── entrada.readObject()        ← aguarda resposta
    │
    ├── Exibe Resposta.getMensagem() no terminal
    │
    └── Fecha socket e encerra
```

---

## 4. Serialização de Objetos

A comunicação entre cliente e servidor utiliza **Java Object Serialization** (`ObjectInputStream` / `ObjectOutputStream`), que serializa objetos Java para bytes e os transmite pelo socket TCP.

Ambas as classes de mensagem implementam a interface `Serializable`:

```java
public class Pedido implements Serializable {
    String nome;   // Nome do jogador
    int aposta;    // Número apostado (0–999)
}

public class Resposta implements Serializable {
    String mensagem;   // Resultado da jogada
}
```

> **Nota:** O campo `serialVersionUID` é definido explicitamente em ambas as classes para garantir compatibilidade de versão durante a deserialização.

---

## 5. Sincronização e Concorrência

### 5.1 O Problema

Múltiplas threads acessam e modificam simultaneamente a variável `fundo` dentro do objeto `Cofre`. Sem sincronização, podem ocorrer **race conditions** — por exemplo, duas threads lendo o mesmo valor do fundo antes de qualquer uma incrementar, resultando em valores incorretos.

### 5.2 A Solução: Monitor Java (`synchronized`)

O método `processarJogada` da classe `Cofre` é declarado como `synchronized`:

```java
public synchronized Resposta processarJogada(Pedido pedido, int numeroServidor) {
    fundo += 2.0;      // Incremento atômico (dentro do monitor)
    // ... lógica de decisão ...
    if (acertou) {
        premio = fundo * 0.60;
        fundo = 0.0;   // Zera atomicamente (dentro do monitor)
    }
}
```

O modificador `synchronized` garante que **apenas uma thread por vez** executa esse bloco. As demais ficam bloqueadas na fila do monitor do objeto `Cofre` até que a thread atual libere o lock.

### 5.3 Garantias de Consistência

| Propriedade        | Garantia                                          |
|--------------------|--------------------------------------------------|
| **Atomicidade**    | Incremento + verificação + zeragem são atômicos  |
| **Visibilidade**   | Toda thread vê o valor mais recente de `fundo`   |
| **Exclusão mútua** | Apenas 1 thread processa uma jogada por vez      |

---

## 6. Estrutura de Arquivos

```
Atividade Sistemas Distribuidos/
│
├── src/
│   ├── Pedido.java          # Objeto de pedido (Cliente → Servidor)
│   ├── Resposta.java        # Objeto de resposta (Servidor → Cliente)
│   ├── Cofre.java           # Estado compartilhado sincronizado
│   ├── ThreadCliente.java   # Thread de atendimento por cliente
│   ├── Servidor.java        # Processo servidor (main)
│   └── Cliente.java         # Processo cliente (main)
│
├── out/                     # Bytecode compilado (.class) — gerado pelo script
│
├── compilar.bat             # Script de compilação (Windows)
└── arquitetura.md           # Este documento
```

---

## 7. Como Executar

### Pré-requisito
- Java Development Kit (JDK) 8 ou superior instalado e no PATH.

### Passo 1 — Compilar
Execute o script de compilação na raiz do projeto:
```
compilar.bat
```
Ou manualmente:
```bash
javac -d out src\Pedido.java src\Resposta.java src\Cofre.java src\ThreadCliente.java src\Servidor.java src\Cliente.java
```

### Passo 2 — Iniciar o Servidor
Em um terminal:
```bash
java -cp out Servidor
# Ou com porta personalizada:
java -cp out Servidor 12345
```

### Passo 3 — Iniciar Clientes
Em terminais separados (um por cliente):
```bash
java -cp out Cliente
# Ou especificando host e porta:
java -cp out Cliente localhost 12345
```

---

## 8. Exemplo de Sessão

### Terminal do Servidor
```
╔══════════════════════════════════════╗
║       SERVIDOR — COFRE DIGITAL       ║
╚══════════════════════════════════════╝
[Servidor] Aguardando conexões na porta 12345...

[Servidor] Cliente conectado: 127.0.0.1
[Servidor] Thread iniciada para cliente: 127.0.0.1
[Servidor] Pedido recebido: Pedido{nome='Alice', aposta=42}
[Servidor] Número gerado para Alice: 350
[Cofre] Alice errou. Apostou: 42 | Número era: 350 | Fundo: R$ 2,00
[Servidor] Resposta enviada a Alice

[Servidor] Cliente conectado: 127.0.0.1
[Servidor] Thread iniciada para cliente: 127.0.0.1
[Servidor] Pedido recebido: Pedido{nome='Bob', aposta=350}
[Servidor] Número gerado para Bob: 350
[Cofre] Bob ACERTOU! Prêmio: R$ 2,40 | Fundo era: R$ 4,00
[Servidor] Resposta enviada a Bob
```

### Terminal do Cliente (Alice)
```
╔══════════════════════════════════════╗
║        CLIENTE — COFRE DIGITAL       ║
╚══════════════════════════════════════╝
Servidor: localhost:12345

Digite seu nome: Alice
Digite um número entre 0 e 999: 42

[Cliente] Conectando ao servidor localhost:12345...
[Cliente] Conectado! Enviando pedido...

══════════════════════════════════════
  RESULTADO:
  Código errado, Alice. O cofre tem R$ 2,00 acumulados. (Você apostou 42, o número era 350)
══════════════════════════════════════
```

### Terminal do Cliente (Bob)
```
...
Digite seu nome: Bob
Digite um número entre 0 e 999: 350
...
══════════════════════════════════════
  RESULTADO:
  Cofre aberto, Bob! Ganhou R$ 2,40 (número sorteado era 350).
══════════════════════════════════════
```

---

## 9. Decisões de Projeto

| Decisão | Justificativa |
|---|---|
| **TCP em vez de UDP** | Garante entrega confiável e ordenada — essencial para dados financeiros do fundo |
| **ObjectInputStream/ObjectOutputStream** | Serialização nativa Java elimina parsing manual de protocolos de texto |
| **`synchronized` em vez de `ReentrantLock`** | Simplicidade; o método é pequeno e o overhead é mínimo para este volume |
| **Thread por cliente (`new Thread`)** | Adequado para a carga esperada em ambiente acadêmico; em produção usaria `ThreadPoolExecutor` |
| **`setDaemon(true)` nas threads** | Threads encerram automaticamente quando o servidor é parado, evitando processos zumbis |
| **Número aleatório gerado no servidor** | Previne trapaças; o cliente nunca conhece o número sorteado antes de enviar sua aposta |
