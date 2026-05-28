# 🔐 Cofre Digital

> **Disciplina:** Sistemas Distribuídos  
> **Tecnologia:** Java — Sockets TCP, Multithreading, Serialização de Objetos  
> **Ambiente:** Windows (compilação via `.bat`) | Compatível com qualquer SO com JDK

---

## 📖 Sobre o Projeto

O **Cofre Digital** é um jogo cliente/servidor distribuído desenvolvido em Java puro. Múltiplos clientes se conectam simultaneamente a um servidor central via **TCP** e tentam adivinhar um número secreto gerado aleatoriamente (entre **0 e 999**).

Cada tentativa, independentemente de acertar ou errar, adiciona **R$ 2,00** a um **fundo acumulado compartilhado**. O cliente que acertar o número recebe **60% do fundo** acumulado até aquele momento — o resto permanece no cofre para a próxima rodada.

### ✨ Conceitos aplicados

| Conceito | Aplicação |
|---|---|
| **Comunicação TCP** | Sockets Java (`Socket` / `ServerSocket`) na porta 12345 |
| **Multithreading** | Uma `Thread` dedicada por cliente conectado |
| **Sincronização** | Monitor Java (`synchronized`) para acesso seguro ao fundo compartilhado |
| **Serialização** | `ObjectInputStream` / `ObjectOutputStream` para troca de objetos via rede |

---

## 🗂️ Estrutura do Projeto

```
cofre-digital/
│
├── src/
│   ├── Pedido.java          # Mensagem Cliente → Servidor (nome + aposta)
│   ├── Resposta.java        # Mensagem Servidor → Cliente (resultado)
│   ├── Cofre.java           # Estado compartilhado (fundo acumulado) — sincronizado
│   ├── ThreadCliente.java   # Thread de atendimento por cliente conectado
│   ├── Servidor.java        # Processo servidor (ponto de entrada do servidor)
│   └── Cliente.java         # Processo cliente (ponto de entrada do jogador)
│
├── out/                     # Bytecode compilado (.class) — gerado automaticamente
│
├── compilar.bat             # Script de compilação para Windows
├── arquitetura.md           # Documento técnico de arquitetura do sistema
└── README.md                # Este arquivo
```

---

## ⚙️ Pré-requisitos

- **Java Development Kit (JDK) 8 ou superior** instalado e configurado no `PATH`.

Para verificar se o Java está instalado corretamente, abra um terminal e execute:

```bash
java -version
javac -version
```

Ambos os comandos devem retornar a versão instalada sem erros.

> 💡 Caso não tenha o JDK, baixe em: https://adoptium.net

---

## 🚀 Primeiro Uso (passo a passo)

### 1. Clone ou baixe o projeto

```bash
git clone <url-do-repositorio>
cd cofre-digital
```

### 2. Compile o projeto

No **diretório raiz** do projeto, execute o script de compilação:

```bat
compilar.bat
```

O script irá:
- Criar automaticamente a pasta `out/` (se não existir)
- Compilar todos os arquivos `.java` de `src/`
- Exibir os comandos para iniciar o servidor e o cliente

> ⚠️ Se a compilação falhar, verifique se o `javac` está acessível no terminal (`javac -version`).

**Alternativa manual (qualquer SO):**

```bash
mkdir out
javac -d out src/Pedido.java src/Resposta.java src/Cofre.java src/ThreadCliente.java src/Servidor.java src/Cliente.java
```

---

### 3. Inicie o Servidor

Abra um terminal e execute:

```bash
java -cp out Servidor
```

Você verá uma saída semelhante a:

```
╔══════════════════════════════════════╗
║       SERVIDOR — COFRE DIGITAL       ║
╚══════════════════════════════════════╝
[Servidor] Aguardando conexões na porta 12345...
```

> O servidor ficará aguardando conexões. **Mantenha este terminal aberto** enquanto os clientes jogam.

---

### 4. Inicie o(s) Cliente(s)

Abra **um novo terminal** para cada jogador e execute:

```bash
java -cp out Cliente
```

Você verá a interface do cliente:

```
╔══════════════════════════════════════╗
║        CLIENTE — COFRE DIGITAL       ║
╚══════════════════════════════════════╝
Servidor: localhost:12345

Digite seu nome: Alice
Digite um número entre 0 e 999: 42
```

Após enviar a aposta, o resultado aparece imediatamente:

```
══════════════════════════════════════
  RESULTADO:
  Código errado, Alice. O cofre tem R$ 2,00 acumulados. (Você apostou 42, o número era 350)
══════════════════════════════════════
```

---

## 🌐 Jogando em Rede (máquinas diferentes)

Por padrão, o cliente conecta em `localhost:12345`. Para conectar a um servidor em outra máquina:

```bash
java -cp out Cliente <IP_DO_SERVIDOR> 12345
```

**Exemplo:**
```bash
java -cp out Cliente 192.168.1.100 12345
```

> Certifique-se de que a porta **12345** está liberada no firewall da máquina do servidor.

---

## 🎮 Como o Jogo Funciona

```
┌──────────────────────────────────────────────────────────┐
│  1. Jogador informa nome e aposta (número de 0 a 999)    │
│  2. Servidor gera um número aleatório secreto            │
│  3. R$ 2,00 são adicionados ao fundo acumulado           │
│                                                          │
│  ✅ Acertou → recebe 60% do fundo | Fundo zera           │
│  ❌ Errou   → fundo permanece acumulado para o próximo   │
└──────────────────────────────────────────────────────────┘
```

> O número sorteado é gerado **no servidor**, nunca revelado antes da aposta — impedindo trapaças.

---

## 💡 Exemplo de Sessão Completa

**Terminal do Servidor:**
```
[Servidor] Cliente conectado: 127.0.0.1
[Cofre] Alice errou. Apostou: 42 | Número era: 350 | Fundo: R$ 2,00

[Servidor] Cliente conectado: 127.0.0.1
[Cofre] Bob ACERTOU! Prêmio: R$ 2,40 | Fundo era: R$ 4,00
```

**Terminal de Alice:**
```
Resultado: Código errado, Alice. O cofre tem R$ 2,00 acumulados.
```

**Terminal de Bob:**
```
Resultado: Cofre aberto, Bob! Ganhou R$ 2,40 (número sorteado era 350).
```

---

## 🏗️ Arquitetura Resumida

```
Cliente A ──┐
Cliente B ──┼──► Servidor (ServerSocket :12345)
Cliente C ──┘         │
                  Uma Thread por cliente
                       │
                  Cofre (synchronized)
                  └── fundo acumulado compartilhado
```

Para a documentação técnica completa (fluxos, decisões de projeto, sincronização), consulte [`arquitetura.md`](./arquitetura.md).

---

## 🛑 Encerrando

- **Cliente:** encerra automaticamente após receber o resultado.
- **Servidor:** pressione `Ctrl+C` no terminal para encerrar. As threads de cliente encerram automaticamente (configuradas como daemon threads).

---

## 📄 Licença

Projeto acadêmico desenvolvido para a disciplina de **Sistemas Distribuídos**. Uso livre para fins educacionais.
