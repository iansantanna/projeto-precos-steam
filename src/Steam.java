import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Steam {

    //constante para usar caso o ID do jogo seja inválido
    public static final String ID_DO_JOGO_INVALIDO = "ID inválido";

    public static Jogo buscarJogo(String idJogo) throws Exception {

        //endereco -> API da steam que busca informações dos jogos
        //&cc=br -> pede o preço do jogo em real(country code)
        //idJogo -> variável que recebe o ID de um jogo
        String endereco = "https://store.steampowered.com/api/appdetails?appids=" + idJogo + "&cc=br";

        //cria o navegador por onde vai ser enviado o pedido/o link vai ser aberto
        HttpClient navegador = HttpClient.newHttpClient();

        //montagem do pedido já com o ID do jogo, requisitando as informações do jogo para a API da Steam
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(endereco)).build();

        //o navegador envia o pedido e a resposta guarda as informações que foram recebidas
        HttpResponse<String> resposta = navegador.send(pedido, HttpResponse.BodyHandlers.ofString());


        //resposta.body pega somente o texto da variável resposta
        String texto = resposta.body();

        //guarda o texto "name":" que vem antes do nome do jogo.
        String chaveNome = "name\":\"";

        //guarda a posição no índice antes do inicio do nome do jogo
        int posicaoNome = texto.indexOf(chaveNome);

        if (posicaoNome < 0) {
            Jogo jogo = new Jogo();

            //atrela o nome do jogo a variável ID_DO_JOGO_INVALIDO
            jogo.nome = ID_DO_JOGO_INVALIDO;

            return jogo;
        }

        //vai cortar tudo o que vem antes do nome do jogo
        String pedacoNome = texto.substring(posicaoNome + chaveNome.length());

        //acha a posição da aspa
        int fimNome = pedacoNome.indexOf("\"");

        //vai filtrar o nome completo do jogo, começando por 0 e terminando no fimNome
        String nome = pedacoNome.substring(0, fimNome);


        //guarda o texto final_formatted":" que vem antes do preço do jogo.
        String chavePreco = "final_formatted\":\"";

        //armazena a posição de onde começa o "final_formatted"(se não achar, devolve -1)
        int posicaoPreco = texto.indexOf(chavePreco);

        //pega jogo que não tem preço
        if (posicaoPreco < 0) {

            //instancia um objeto do tipo Jogo, com os atributos do nome e o jogo sem preco, sem desconto
            Jogo achado2 = new Jogo();
            achado2.nome = nome;
            achado2.preco = "Sem preço";

            //retorna o objeto inteiro e volta pro main
            return achado2;
        }

        //vai cortar tudo o que vem antes do preco do jogo
        String pedacoPreco = texto.substring(posicaoPreco + chavePreco.length());

        //acha a posição da aspa
        int fimPreco = pedacoPreco.indexOf("\"");

        //vai filtrar o preco do jogo, começando por 0 e terminando no fimPreco
        String preco = pedacoPreco.substring(0, fimPreco);


        //guarda o texto "discount_percent": que vem antes do desconto do jogo.
        String chaveDesconto = "discount_percent\":";

        //guarda a posição no índice antes do inicio do desconto do jogo
        int posicaoDesconto = texto.indexOf(chaveDesconto);

        //vai cortar tudo o que vem antes do desconto do jogo
        String pedacoDesconto = texto.substring(posicaoDesconto + chaveDesconto.length());

        //ele acha a posição da vírgula, número vem sem aspa no JSON
        int fimDesconto = pedacoDesconto.indexOf(",");

        //vai filtrar o desconto do jogo, começando por 0 e terminando no fimDesconto
        String desconto = pedacoDesconto.substring(0, fimDesconto);

        //instancia um objeto do tipo Jogo, com os atributos do nome e o jogo com preco
        Jogo achado = new Jogo();
        achado.nome = nome;
        achado.preco = preco;

        //transforma o desconto de String pra int
        achado.desconto = Integer.parseInt(desconto);

        //retorna o objeto inteiro e volta pro main
        return achado;


    }

    public static void buscarPromoEspeciais() throws Exception {

        String endereco = "https://store.steampowered.com/api/featuredcategories?cc=br";
        HttpClient navegador = HttpClient.newHttpClient();
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(endereco)).build();
        HttpResponse<String> resposta = navegador.send(pedido, HttpResponse.BodyHandlers.ofString());

        String texto = resposta.body();

        //palavras chave para buscar no texto
        String chaveName = "name\":\"";
        String chaveSpecials = "specials";
        String chaveComingSoon = "coming_soon";
        String chaveItems = "items";
        String chaveDiscountPercent = "discount_percent\":";

        //filtros para saber as posições das chaves
        int posicaoSpecials = texto.indexOf(chaveSpecials);
        int posicaoComingSoon = texto.indexOf(chaveComingSoon);
        int posicaoItems = texto.indexOf(chaveItems, posicaoSpecials);

        //corte pegando a posição inicial de "items" até a posição inicial de "coming_soon" e a posição de "name" dentro desse corte
        String listaItems = texto.substring(posicaoItems, posicaoComingSoon);
        int posicaoName = listaItems.indexOf(chaveName);

        //verificação para saber se o while achou ou não a posição da variável "posicaoName"
        final int NAO_ACHOU_POSICAO = -1;

        while(posicaoName != NAO_ACHOU_POSICAO) {

            //corta tudo que vem antes do nome do jogo, procura o caractere onde termina o nome do jogo e corta o nome completo
            String corteAntesNomeJogo = listaItems.substring(posicaoName + chaveName.length());
            int fimDoNomeJogo = corteAntesNomeJogo.indexOf("\"");
            String nomeJogoCompleto = corteAntesNomeJogo.substring(0, fimDoNomeJogo);

            //corta tudo que vem antes do número do desconto, procura o caractere onde termina o desconto e corta ele completo
            int posicaoDiscountPercent = listaItems.indexOf(chaveDiscountPercent, posicaoName);
            String corteAntesNumeroDesconto = listaItems.substring(posicaoDiscountPercent + chaveDiscountPercent.length());
            int fimDoNumeroDesconto = corteAntesNumeroDesconto.indexOf(",");
            String desconto = corteAntesNumeroDesconto.substring(0, fimDoNumeroDesconto);


            System.out.println(nomeJogoCompleto + " - " + desconto + "%");

            //esse +1 serve pra sempre atualizar a posição, para não entrar em loop e imprimir o primeiro nome que encontrar repetidamente
            posicaoName = listaItems.indexOf(chaveName, posicaoName + 1);

        }

    }
}
