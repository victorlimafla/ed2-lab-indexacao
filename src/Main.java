import java.util.List;
import java.util.Scanner;

public class Main {
    private static BST bst = new BST();
    private static AVL avl = new AVL();
    private static TabelaHash hash = new TabelaHash(ExecutadorExperimentos.CAPACIDADE_HASH);

    private static Scanner entrada = new Scanner(System.in);

    private static final int LIMITE_EXIBICAO = 20;

    private static void exibirMenu() {
        System.out.println("Escolha uma das opções abaixo:");
        System.out.println("1 - Obter dados");
        System.out.println("2 - Inserir registros");
        System.out.println("3 - Buscar registros");
        System.out.println("4 - Remover registros");
        System.out.println("5 - Exibir percurso em ordem de BST e AVL");
        System.out.println("6 - Executar consultas por intervalo de IDs");
        System.out.println("7 - Executar experimentos");
        System.out.println("8 - Exibir métricas coletadas");
        System.out.println("0 - Fechar programa");
    }

    private static int lerEntrada() {
        String texto = entrada.nextLine().trim();

        try{
            return Integer.parseInt(texto);
        }
        catch (NumberFormatException e){
            return -1;
        }
    }

    private static void obterDados() {
        System.out.println("Escolha a ordem dos dados:");
        System.out.println("1 - Crescente");
        System.out.println("2 - Decrescente");
        System.out.println("3 - Aleatória");
        int ordem = lerEntrada();
        if (ordem < 1 || ordem > 3) {
            System.out.println("Ordem inválida.");
            return;
        }

        System.out.println("Digite um número para a quantidade de registros:");
        int quantidade = lerEntrada();
        if (quantidade <= 0) {
            System.out.println("Quantidade inválida: informe um número inteiro positivo.");
            return;
        }

        Registro[] dados = switch (ordem) {
            case 1 -> GeradorDados.gerarCrescente(quantidade);
            case 2 -> GeradorDados.gerarDecrescente(quantidade);
            default -> GeradorDados.gerarAleatorio(quantidade);
        };

        avl = new AVL();
        bst = new BST();
        hash = new TabelaHash(ExecutadorExperimentos.CAPACIDADE_HASH);

        for (Registro r : dados) {
            avl.inserir(r);
            bst.inserir(r);
            hash.inserir(r);
        }

        System.out.println("Estruturas construídas com " + quantidade + " registros.");
        System.out.println("Altura AVL: " + avl.altura() + " | Altura BST: " + bst.altura());
    }

    private static int lerIdValido(String mensagem) {
        System.out.println(mensagem);
        int id = lerEntrada();
        if (id < 1) {
            System.out.println("ID inválido: informe um inteiro maior ou igual a 1.");
            return -1;
        }
        return id;
    }

    private static void inserirRegistro() {
        int id = lerIdValido("ID:");
        if (id == -1) return;

        System.out.println("Nome:");
        String nome = entrada.nextLine().trim();
        System.out.println("Categoria:");
        String categoria = entrada.nextLine().trim();
        if (nome.isEmpty() || categoria.isEmpty()) {
            System.out.println("Nome e categoria não podem ser vazios.");
            return;
        }

        System.out.println("Pontuação:");
        int pontuacao = lerEntrada();
        if (pontuacao < 0) {
            System.out.println("Pontuação inválida: informe um inteiro maior ou igual a 0.");
            return;
        }

        Registro registro = new Registro(id, nome, categoria, pontuacao);
        System.out.println("AVL:  " + (avl.inserir(registro) ? "inserido" : "id duplicado"));
        System.out.println("BST:  " + (bst.inserir(registro) ? "inserido" : "id duplicado"));
        System.out.println("Hash: " + (hash.inserir(registro) ? "inserido" : "id duplicado"));
    }

    private static void buscarRegistro() {
        int id = lerIdValido("ID a buscar:");
        if (id == -1) return;

        exibirBusca("AVL ", avl, id);
        exibirBusca("BST ", bst, id);
        exibirBusca("Hash", hash, id);
    }

    private static void exibirBusca(String nome, EstruturaIndexada estrutura, int id) {
        Registro r = estrutura.buscar(id);
        System.out.println(nome + ": " + (r == null ? "não encontrado" : r)
                + " | inspeções: " + estrutura.getInspecoesUltimaBusca());
    }

    private static void removerRegistro() {
        int id = lerIdValido("ID a remover:");
        if (id == -1) return;

        System.out.println("AVL:  " + (avl.remover(id) ? "removido" : "não encontrado"));
        System.out.println("BST:  " + (bst.remover(id) ? "removido" : "não encontrado"));
        System.out.println("Hash: " + (hash.remover(id) ? "removido" : "não encontrado"));
    }

    private static void exibirListaLimitada(String titulo, List<Registro> registros) {
        System.out.println(titulo + " (" + registros.size() + " registros):");
        int limite = Math.min(registros.size(), LIMITE_EXIBICAO);
        for (int i = 0; i < limite; i++) {
            System.out.println("  " + registros.get(i));
        }
        if (registros.size() > limite) {
            System.out.println("  ... (+" + (registros.size() - limite) + ")");
        }
    }

    private static void exibirPercurso() {
        if (bst.tamanho() == 0) {
            System.out.println("Estruturas vazias. Use a opção 1 primeiro.");
            return;
        }
        exibirListaLimitada("Percurso em ordem da BST", bst.emOrdem());
        exibirListaLimitada("Percurso em ordem da AVL", avl.emOrdem());
    }

    private static void consultarIntervalo() {
        System.out.println("ID mínimo:");
        int min = lerEntrada();
        System.out.println("ID máximo:");
        int max = lerEntrada();
        if (min < 1 || max < min) {
            System.out.println("Intervalo inválido.");
            return;
        }

        exibirConsulta("AVL ", avl, min, max);
        exibirConsulta("BST ", bst, min, max);
        exibirConsulta("Hash", hash, min, max);
    }

    private static void exibirConsulta(String nome, EstruturaIndexada estrutura, int min, int max) {
        Registro[] resultado = estrutura.consultarIntervalo(min, max);
        System.out.println(nome + ": " + resultado.length + " registro(s) | inspeções: "
                + estrutura.getInspecoesUltimaConsulta());
        int limite = Math.min(resultado.length, 5);
        for (int i = 0; i < limite; i++) System.out.println("    " + resultado[i]);
        if (resultado.length > limite) System.out.println("    ... (+" + (resultado.length - limite) + ")");
    }

    private static void executarExperimentos() {
        System.out.println("1 - Experimento 1 (busca exata)");
        System.out.println("2 - Experimento 2 (ordem de inserção)");
        System.out.println("3 - Experimento 3 (intervalo)");
        System.out.println("4 - Experimento 4 (crescimento da entrada)");
        switch (lerEntrada()) {
            case 1 -> ExecutadorExperimentos.experimento1();
            case 2 -> System.out.println("Experimento 2 ainda não disponível.");
            case 3 -> ExecutadorExperimentos.experimento3();
            case 4 -> ExecutadorExperimentos.experimento4();
            default -> System.out.println("Opção inválida.");
        }
    }

    private static void exibirMetricas() {
        System.out.println("Registros: BST " + bst.tamanho() + " | AVL " + avl.tamanho() + " | Hash " + hash.tamanho());
        System.out.println("Altura BST: " + bst.altura() + " | Altura AVL: " + avl.altura());
        System.out.println("Rotações AVL: " + avl.getRotacoes());
        System.out.println("Hash: colisões = " + hash.getColisoes()
                + ", fator de carga = " + String.format("%.2f", hash.getFatorCarga())
                + ", capacidade = " + hash.getCapacidade());
    }

    public static void main(String[] args) {
        System.out.println("=====================");
        System.out.println("   Menu do ED2 Lab   ");
        System.out.println("=====================\n");

        int opcao;

        do{
            System.out.println();
            exibirMenu();
            opcao = lerEntrada();
            switch (opcao){
                case 1 -> obterDados();
                case 2 -> inserirRegistro();
                case 3 -> buscarRegistro();
                case 4 -> removerRegistro();
                case 5 -> exibirPercurso();
                case 6 -> consultarIntervalo();
                case 7 -> executarExperimentos();
                case 8 -> exibirMetricas();
                case 0 -> {}
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);

        System.out.println("Programa encerrado.");
        entrada.close();
    }
}
