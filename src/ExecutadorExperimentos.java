import java.util.Random;

public class ExecutadorExperimentos {

    public static final int CAPACIDADE_HASH = 5000;

    public static int[] gerarChaves(int quantidadeRegistros) {
        Random random = new Random(12345L);   // semente fixa: reproduzível
        int[] chaves = new int[1000];

        for (int i = 0; i < 800; i++) {
            chaves[i] = 1 + random.nextInt(quantidadeRegistros);          // ids existentes (1 a N)
        }
        for (int i = 800; i < 1000; i++) {
            chaves[i] = quantidadeRegistros + 1 + random.nextInt(1000);   // ids inexistentes (N+1 a N+1000)
        }

        // Embaralha para intercalar ids existentes e inexistentes (Fisher-Yates)
        for (int i = chaves.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int temp = chaves[i];
            chaves[i] = chaves[j];
            chaves[j] = temp;
        }

        return chaves;
    }

    private static void executarBuscas(String nome, EstruturaIndexada estrutura, int[] chaves) {
        estrutura.resetarContadores();      // zera antes de cada execução
        long total = 0;
        int maximo = 0;

        for (int id : chaves) {
            estrutura.buscar(id);
            int inspecoes = estrutura.getInspecoesUltimaBusca();
            total += inspecoes;
            if (inspecoes > maximo) maximo = inspecoes;
        }

        System.out.printf("%-9s | %7d | %8.2f | %7d%n",
                nome, chaves.length, (double) total / chaves.length, maximo);
    }

    private static void executarExperimentoBuscas(int n) {
        System.out.println("\n=== " + n + " registros ===");
        Registro[] dados = GeradorDados.gerarAleatorio(n);

        TabelaHash hash = new TabelaHash(CAPACIDADE_HASH);
        BST bst = new BST();
        AVL avl = new AVL();
        for (Registro r : dados) { hash.inserir(r); bst.inserir(r); avl.inserir(r); }

        int colisoes = hash.getColisoes();       // antes do reset
        int[] chaves = gerarChaves(n);

        System.out.printf("%-9s | %7s | %8s | %7s%n", "Estrutura", "Buscas", "Média", "Máximo");
        executarBuscas("Hash", hash, chaves);
        executarBuscas("BST", bst, chaves);
        executarBuscas("AVL", avl, chaves);

        System.out.printf("Hash: Colisões = %d, Fator de carga = %.2f, Capacidade = %d%n",
                colisoes, hash.getFatorCarga(), hash.getCapacidade());
        System.out.println("Altura BST: " + bst.altura() + " | Altura AVL: " + avl.altura());
    }

    public static void experimento1() {
        executarExperimentoBuscas(10000);
    }

    private static void executarExperimentoInsercoes(String ordem, Registro[] dados) {
        // Cada ordem parte de árvores vazias, com os contadores zerados.
        BST bst = new BST();
        AVL avl = new AVL();
        for (Registro registro : dados) {
            bst.inserir(registro);
            avl.inserir(registro);
        }

        System.out.printf("%-11s | %-9s | %9d | %6d | %14d | %8s%n",
                ordem, "BST", bst.tamanho(), bst.altura(), bst.getInspecoesInsercao(), "—");
        System.out.printf("%-11s | %-9s | %9d | %6d | %14d | %8d%n",
                ordem, "AVL", avl.tamanho(), avl.altura(), avl.getInspecoesInsercao(), avl.getRotacoes());
    }

    public static void experimento2() {
        int n = 1000;
        System.out.println("\n=== Efeito da ordem de inserção com " + n + " registros ===");
        System.out.printf("%-11s | %-9s | %9s | %6s | %14s | %8s%n",
                "Ordem", "Estrutura", "Registros", "Altura", "Nós visitados", "Rotações");
        executarExperimentoInsercoes("Aleatória", GeradorDados.gerarAleatorio(n));
        executarExperimentoInsercoes("Crescente", GeradorDados.gerarCrescente(n));
        executarExperimentoInsercoes("Decrescente", GeradorDados.gerarDecrescente(n));
        System.out.println("Altura em arestas: folha = 0; árvore vazia = -1.");
        System.out.println("Nós visitados: total de nós existentes examinados durante as inserções.");
        System.out.println("AVL: cada rotação simples conta 1; uma rotação dupla conta 2. BST não realiza rotações.");
    }

    private static boolean estaEmOrdemCrescente(Registro[] resultado) {
        for (int i = 1; i < resultado.length; i++) {
            if (resultado[i - 1].getId() > resultado[i].getId()) {
                return false;
            }
        }
        return true;
    }

    private static void executarConsulta(String nome, EstruturaIndexada estrutura, int min, int max) {
        estrutura.resetarContadores();      // zera antes de cada execução
        Registro[] resultado = estrutura.consultarIntervalo(min, max);

        System.out.printf("%-9s | %21d | %11d | %-14s%n",
                nome,
                resultado.length,
                estrutura.getInspecoesUltimaConsulta(),
                estaEmOrdemCrescente(resultado) ? "Sim" : "Não");
    }

    public static void experimento3() {
        int n = 10000;
        int min = 4000;
        int max = 6000;

        Registro[] dados = GeradorDados.gerarAleatorio(n);

        TabelaHash hash = new TabelaHash(CAPACIDADE_HASH);
        BST bst = new BST();
        AVL avl = new AVL();
        for (Registro r : dados) { hash.inserir(r); bst.inserir(r); avl.inserir(r); }

        System.out.println("\n=== Consulta por intervalo [" + min + ", " + max + "] com " + n + " registros ===");
        System.out.printf("%-9s | %21s | %11s | %-14s%n", "Estrutura", "Registros Encontrados", "Inspeções", "IDs ordenados?");
        executarConsulta("Hash", hash, min, max);
        executarConsulta("BST", bst, min, max);
        executarConsulta("AVL", avl, min, max);

        System.out.println("Hash: percorre todos os buckets e todos os nós da cadeia, sem poda.");
        System.out.println("BST/AVL: descem só pelos ramos que podem conter ids do intervalo.");
    }

    public static void experimento4() {
        executarExperimentoBuscas(1000);
        executarExperimentoBuscas(5000);
        executarExperimentoBuscas(10000);
    }
}
