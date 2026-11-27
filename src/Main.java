public class Main {
    public static void main(String[] args) throws Exception {

        String[] jogos = {"1174180", "570", "1057090"};

        for (int i = 0; i < jogos.length; i++) {
            Jogo resultado = Steam.buscarJogo(jogos[i]);
            System.out.println(resultado.nome + " - " + resultado.preco + " - " + resultado.desconto + "%");
        }


    }
}
