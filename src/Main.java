public class Main {
    public static void main(String[] args) throws Exception {

        //vetor que armazena o ID dos jogos
        String[] jogos = {"1174180", "570", "1057090"};

        //for que percorre o vetor com o ID dos jogos
        for (int i = 0; i < jogos.length; i++) {

            //método para buscar nome, preço e desconto do jogo através do ID dentro do vetor
            //resultado é a variável que armazena o retorno dessa busca
            Jogo resultado = Steam.buscarJogo(jogos[i]);

            //imprime de forma organizada o nome, preço e desconto do jogo
            System.out.println(resultado.nome + " - " + resultado.preco + " - " + resultado.desconto + "%");
        }


    }
}
