// IMPORTAÇÃO DE BIBLIOTECAS NECESSÁRIAS

import java.util.Scanner;

/*
 * Representação do mar (vetor de 30 posições, índices 0 a 29):
 *   0 = água
 *   1 = parte de submarino       (ocupa 1 posição)
 *   2 = parte de contratorpedeiro (ocupa 2 posições consecutivas)
 *   3 = parte de cruzador        (ocupa 3 posições consecutivas)
 * Regras:
 *   - 2 submarinos, 2 contratorpedeiros, 1 cruzador
 *   - Embarcações do MESMO tipo não podem ser vizinhas entre si
 *   - Embarcações de tipos diferentes PODEM ser vizinhas
 *   - Máximo de 15 tiros por partida
 *   - Vence quem afundar todas antes de esgotar os tiros
 */

public class BatalhaNaval {

    // DECLARAÇÃO DE VARIÁVEIS GLOBAIS

    // Vetor do mar: 0=água, 1=submarino, 2=contratorpedeiro, 3=cruzador
    static int[] mar = new int[30];

    // Vetor de controle de disparos: 0=não atirado, 1=já atirado nesta posição
    static int[] disparos = new int[30];

    // Quantidade de tiros disponíveis na partida atual
    static int tirosRestantes;

    // Acumuladores de resultado entre partidas
    static int partidasVencidas = 0;
    static int partidasPerdidas = 0;

    // Controla se ainda é possível atirar na partida atual
    static boolean partidaAtiva;

    // MÉTODO PRINCIPAL - fluxo geral do programa

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        gerarMapa(); // Inicializa o mapa para a primeira partida

        int opcao = 0;
        while (opcao != 3) {
            exibirMenu();
            opcao = sc.nextInt();

            if (opcao == 1) {
                realizarTiro(sc);         // Opção 1: solicita posição e processa o tiro

            } else if (opcao == 2) {
                gerarMapa();              // Opção 2: reinicia tudo (mapa + tiros + estado)
                System.out.println("Nova partida iniciada!");

            }
            // Opção 3: encerra o laço while normalmente
        }

        // Exibe o placar final ao encerrar o programa
        System.out.println("\n=== ENCERRAMENTO DO JOGO ===");
        System.out.println("Partidas vencidas: " + partidasVencidas);
        System.out.println("Partidas perdidas: " + partidasPerdidas);

        sc.close();
    }

    // GERAR MAPA
    // Reseta o vetor do mar e dos disparos e posiciona todas as embarcações
    // aleatoriamente. Também restaura a quantidade de tiros e o estado da partida.

    static void gerarMapa() {

        // Zera todas as posições do mar e do registro de disparos
        for (int i = 0; i < 30; i++) {
            mar[i]      = 0; // Agua em todas as posicoes
            disparos[i] = 0; // Nenhuma posicao foi atacada ainda
        }

        tirosRestantes = 15;  // Restaura os tiros disponíveis
        partidaAtiva   = true; // Libera novos tiros

        // Posiciona 2 submarinos: tipo 1, cada um ocupa 1 posição
        for (int i = 0; i < 2; i++) {
            colocarEmbarcacao(1, 1);
        }

        // Posiciona 2 contratorpedeiros: tipo 2, cada um ocupa 2 posições
        for (int i = 0; i < 2; i++) {
            colocarEmbarcacao(2, 2);
        }

        // Posiciona 1 cruzador: tipo 3, ocupa 3 posições consecutivas
        colocarEmbarcacao(3, 3);
    }

    // COLOCAR EMBARCAÇÃO
    // Sorteia posições aleatórias até encontrar uma válida e então marca
    // as posições no vetor mar com o tipo informado.
    // Parâmetros:
    //   tipo    - valor que representa a embarcação no vetor (1, 2 ou 3)
    //   tamanho - número de posições consecutivas que a embarcação ocupa

    static void colocarEmbarcacao(int tipo, int tamanho) {
        boolean colocado = false;

        while (!colocado) {
            // Gera posição inicial aleatória conforme o enunciado
            int posicao = (int) (Math.random() * 30);

            // Verifica se a posição atende todas as regras do jogo
            if (podePosicionar(posicao, tipo, tamanho)) {
                // Marca cada posição da embarcação no vetor mar
                for (int i = 0; i < tamanho; i++) {
                    mar[posicao + i] = tipo;
                }
                colocado = true; // Encerra o laço: embarcação posicionada com sucesso
            }
            // Se não foi possível posicionar, o laço sorteia uma nova posição
        }
    }

    // PODE POSICIONAR
    // Verifica se uma embarcação pode ser colocada a partir da posição
    // informada, respeitando: limite do vetor, posições livres e adjacência
    // com embarcações do mesmo tipo.
    // Retorna true se a posição é válida, false caso contrário.

    static boolean podePosicionar(int posicao, int tipo, int tamanho) {

        // Regra 1: a embarcação não pode ultrapassar o fim do vetor (índice 29)
        if (posicao + tamanho > 30) {
            return false;
        }

        // Regra 2: todas as posições a serem ocupadas devem estar livres (= 0)
        for (int i = 0; i < tamanho; i++) {
            if (mar[posicao + i] != 0) {
                return false; // Posição já ocupada por outra embarcação
            }
        }

        // Regra 3: não pode haver embarcação do MESMO tipo imediatamente à esquerda
        if (posicao > 0 && mar[posicao - 1] == tipo) {
            return false;
        }

        // Regra 4: não pode haver embarcação do MESMO tipo imediatamente à direita
        // (posicao + tamanho é o índice logo após o último elemento da embarcação)
        if (posicao + tamanho < 30 && mar[posicao + tamanho] == tipo) {
            return false;
        }

        return true; // Todos os critérios atendidos: posição válida
    }

    // EXIBIR MENU
    // Mostra o tabuleiro de disparos e o menu de opções para o jogador

    static void exibirMenu() {
        System.out.println("\n========== BATALHA NAVAL ==========");
        System.out.println("Tiros restantes: " + tirosRestantes);
        exibirTabuleiro(); // Mostra o estado visual das posições
        System.out.println("1 - Realizar tiro");
        System.out.println("2 - Reiniciar partida");
        System.out.println("3 - Encerrar jogo");
        System.out.print("Escolha: ");
    }

    // EXIBIR TABULEIRO
    // Imprime o mapa de disparos do jogador com legenda visual:
    //   [-] = posição ainda não atacada
    //   [X] = disparo caiu na água (erro)
    //   [O] = disparo acertou uma embarcação

    static void exibirTabuleiro() {
        System.out.println("[-]=intacto  [X]=agua  [O]=acerto");
        for (int i = 0; i < 30; i++) {
            if (disparos[i] == 0) {
                System.out.print("[-]"); // Posição não atacada
            } else if (mar[i] == 0) {
                System.out.print("[X]"); // Tiro caiu na água
            } else {
                System.out.print("[O]"); // Tiro acertou embarcação
            }
            // Quebra de linha e exibe o intervalo de índices a cada 10 posições
            if ((i + 1) % 10 == 0) {
                System.out.println("  (" + (i - 9) + " a " + i + ")");
            }
        }
        System.out.println();
    }

    // REALIZAR TIRO
    // Solicita a posição do tiro ao jogador, registra o disparo, informa o
    // resultado ("Água" / acertou qual embarcação) e verifica se a embarcação
    // atingida foi afundada. Por fim, chama verificarFimDePartida.

    static void realizarTiro(Scanner sc) {

        // Bloqueia novos tiros se a partida já terminou (vitória ou derrota anterior)
        if (!partidaAtiva) {
            System.out.println("A partida ja terminou! Use a opcao 2 para reiniciar.");
            return;
        }

        System.out.print("Posicao para o tiro (0 a 29): ");
        int posicao = sc.nextInt();

        // Verifica se a posição já foi atacada nesta partida
        if (disparos[posicao] == 1) {
            System.out.println("Posicao ja foi atacada! Escolha outra.");
            return; // Não desconta tiro: permite nova tentativa
        }

        // Registra o disparo e decrementa o contador de tiros
        disparos[posicao] = 1;
        tirosRestantes--;

        // Lê o que há na posição atingida para determinar o resultado
        int tipo = mar[posicao];

        if (tipo == 0) {
            // Nenhuma embarcação: tiro caiu na água
            System.out.println("Resultado: Agua");

        } else if (tipo == 1) {
            // Atingiu um submarino
            System.out.println("Resultado: Acertou submarino");
            // Verifica se o submarino inteiro foi destruído
            if (embarcacaoAfundada(posicao)) {
                System.out.println(">>> Submarino afundado! <<<");
            }

        } else if (tipo == 2) {
            // Atingiu um contratorpedeiro
            System.out.println("Resultado: Acertou contratorpedeiro");
            // Verifica se ambas as posições do contratorpedeiro foram atingidas
            if (embarcacaoAfundada(posicao)) {
                System.out.println(">>> Contratorpedeiro afundado! <<<");
            }

        } else if (tipo == 3) {
            // Atingiu o cruzador
            System.out.println("Resultado: Acertou cruzador");
            // Verifica se as 3 posições do cruzador foram atingidas
            if (embarcacaoAfundada(posicao)) {
                System.out.println(">>> Cruzador afundado! <<<");
            }
        }

        // Após cada tiro, verifica se a partida chegou ao fim
        verificarFimDePartida();
    }

    // EMBARCAÇÃO AFUNDADA
    // Verifica se a embarcação que ocupa a posição informada foi completamente
    // afundada, ou seja, se TODAS as suas posições consecutivas foram atingidas.
    // Estratégia:
    //   1. Caminha para a esquerda até achar o início da embarcação
    //   2. Caminha para a direita até achar o fim da embarcação
    //   3. Verifica se todos os índices entre inicio e fim estão em disparos[]
  
    static boolean embarcacaoAfundada(int posicao) {
        int tipo = mar[posicao]; // Tipo da embarcação na posição atingida

        // Caminha para a ESQUERDA enquanto a posição anterior for do mesmo tipo
        // Condição "inicio > 0" evita acessar índice negativo (mar[-1])
        int inicio = posicao;
        while (inicio > 0 && mar[inicio - 1] == tipo) {
            inicio--;
        }

        // Caminha para a DIREITA enquanto a próxima posição for do mesmo tipo
        // Condição "fim < 29" evita ultrapassar o limite do vetor (mar[30])
        int fim = posicao;
        while (fim < 29 && mar[fim + 1] == tipo) {
            fim++;
        }

        // Verifica se TODAS as posições entre inicio e fim foram atingidas
        for (int i = inicio; i <= fim; i++) {
            if (disparos[i] == 0) {
                return false; // Encontrou posição intacta: embarcação ainda viva
            }
        }
        return true; // Todas as posições foram atingidas: embarcação afundada
    }

    // TODAS AFUNDADAS
    // Percorre o vetor mar e verifica se TODAS as posições com embarcação
    // (valor diferente de 0) já foram atingidas (disparos[i] == 1).
    // Retorna true se não houver mais nenhuma embarcação intacta.

    static boolean todasAfundadas() {
        for (int i = 0; i < 30; i++) {
            // Se tem embarcação (mar[i] != 0) e não foi atingida (disparos[i] == 0):
            // ainda existe pelo menos uma embarcação de pé
            if (mar[i] != 0 && disparos[i] == 0) {
                return false;
            }
        }
        return true; // Todas as embarcações foram destruídas
    }

    // VERIFICAR FIM DE PARTIDA
    // Deve ser chamado após cada tiro.
    // Verifica se houve vitória (todas afundadas) ou derrota (sem tiros).
    // Atualiza os contadores e desativa a partida em caso de encerramento.

    static void verificarFimDePartida() {

        if (todasAfundadas()) {
            // Vitória: todas as embarcações foram afundadas
            System.out.println("\n*** Voce VENCEU! ***");
            System.out.println("Todas as embarcacoes foram afundadas!");
            partidasVencidas++;
            partidaAtiva = false; // Bloqueia novos tiros até reiniciar

        } else if (tirosRestantes == 0) {
            // Derrota: os tiros acabaram e ainda há embarcações intactas
            System.out.println("\n*** DERROTA! Os tiros acabaram. ***");
            System.out.println("Nem todas as embarcacoes foram afundadas.");
            partidasPerdidas++;
            partidaAtiva = false; // Bloqueia novos tiros até reiniciar
        }
        // Se nenhuma condição for verdadeira: a partida continua normalmente
    }
}