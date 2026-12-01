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

        //bloco de filtros dos nomes que vão buscar
        String texto = resposta.body();
        String chaveNome = "name\":\"";
        String chavePromo1 = "specials";
        String chavePromo2 = "coming_soon";
        String items = "items";
        String desconto = "discount_percent\":";

        //bloco dos filtros para saber o índice
        int posicaoPromo1 = texto.indexOf(chavePromo1);
        int posicaoPromo2 = texto.indexOf(chavePromo2);

        int posicaoItems = texto.indexOf(items, posicaoPromo1);

        String secaoPromocoes = texto.substring(posicaoItems, posicaoPromo2);
        int posicaoNome = secaoPromocoes.indexOf(chaveNome);

        //repetição while para buscar os jogos em promoção
        while(posicaoNome >= 0){

            //bloco de corte dos nomes dos jogos, eliminando qualquer coisa que não seja o nome dos jogos em promo
            String pedacoNome = secaoPromocoes.substring(posicaoNome + chaveNome.length());
            int fimNome = pedacoNome.indexOf("\"");
            String nome = pedacoNome.substring(0, fimNome);

            int posicaoDesconto = secaoPromocoes.indexOf(desconto, posicaoNome);
            String pedacoDesconto = secaoPromocoes.substring(posicaoDesconto + desconto.length());
            int fimDesconto = pedacoDesconto.indexOf(",");
            String descontoFinal = pedacoDesconto.substring(0, fimDesconto);


            System.out.println(nome + " - " + descontoFinal + "%");

            //esse +1 serve pra sempre atualizar a posição, pra não imprimir um loop infinito com SPECIALS
            posicaoNome = secaoPromocoes.indexOf(chaveNome, posicaoNome + 1);

        }

    }
}
