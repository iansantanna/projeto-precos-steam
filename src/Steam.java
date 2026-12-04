import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

public class Steam {

    //constante para usar caso o ID do jogo seja inválido
    public static final String ID_DO_JOGO_INVALIDO = "ID inválido";

    //verificação para saber se achou ou não a posição de uma variavel
    private static final int NAO_ACHOU_POSICAO = -1;
    public static final double SEM_PRECO = - 1;

    public static Jogo buscarJogo(String idJogo) throws Exception {

        //criar um navegador, monta um pedido de detalhes do jogo e armazena esses detalhes
        String enderecoDetalhesDoJogo = "https://store.steampowered.com/api/appdetails?appids=" + idJogo + "&cc=br";
        HttpClient navegadorDoCodigo = HttpClient.newHttpClient();
        HttpRequest pedidoDetalhesDoJogo = HttpRequest.newBuilder(URI.create(enderecoDetalhesDoJogo)).build();
        HttpResponse<String> respostaDetalhesDoJogo = navegadorDoCodigo.send(pedidoDetalhesDoJogo, HttpResponse.BodyHandlers.ofString());

        //guarda a resposta em JSON dos detalhes do jogo
        String textoJsonDetalhesDoJogo = respostaDetalhesDoJogo.body();

        //palavras chave para buscar no texto
        String chaveName = "name\":\"";
        String chaveDiscountPercent = "discount_percent\":";
        String chaveFinalFormatted = "final_formatted\":\"";
        String chaveFinal = "final\":";
        String chaveIsFree = "is_free\":true";

        //procura as posições das chaves
        int posicaoName = textoJsonDetalhesDoJogo.indexOf(chaveName);
        int posicaoFinalFormatted = textoJsonDetalhesDoJogo.indexOf(chaveFinalFormatted);
        int posicaoDiscountPercent = textoJsonDetalhesDoJogo.indexOf(chaveDiscountPercent);
        int posicaoFinal = textoJsonDetalhesDoJogo.indexOf(chaveFinal);
        int posicaoIsFree = textoJsonDetalhesDoJogo.indexOf(chaveIsFree);

        if (posicaoName == NAO_ACHOU_POSICAO) {

            //instancia um novo objeto pra retornar inválido caso não ache a posição da chaveName
            Jogo jogoIdInvalido = new Jogo();
            jogoIdInvalido.nome = ID_DO_JOGO_INVALIDO;

            return jogoIdInvalido;
        }

        //corta antes do nome do jogo, procura onde termina e depois pega o nome completo, tirando tudo que vem depois do nome
        String corteAntesNomeJogo = textoJsonDetalhesDoJogo.substring(posicaoName + chaveName.length());
        int fimNomeDoJogo = corteAntesNomeJogo.indexOf("\"");
        String nomeDoJogo = corteAntesNomeJogo.substring(0, fimNomeDoJogo);

        if (posicaoFinalFormatted == NAO_ACHOU_POSICAO) {

            //instancia um novo objeto e retorna "sem preço" no terminal se não achar a posição de chaveFinalFormatted
            Jogo jogoSemPreco = new Jogo();
            jogoSemPreco.nome = nomeDoJogo;
            jogoSemPreco.preco = SEM_PRECO;

            return jogoSemPreco;
        }

        //corta antes do preço do jogo, procura onde termina e retorna o preço limpo do jogo
        //String corteAntesPrecoJogo = textoJsonDetalhesDoJogo.substring(posicaoFinalFormatted + chaveFinalFormatted.length());
       // int fimPrecoDoJogo = corteAntesPrecoJogo.indexOf("\"");
        //String precoDoJogo = corteAntesPrecoJogo.substring(0, fimPrecoDoJogo);

        //corta antes do desconto do jogo, procura onde termina e retorna o desconto limpo do jogo
        String corteAntesDescontoJogo = textoJsonDetalhesDoJogo.substring(posicaoDiscountPercent + chaveDiscountPercent.length());
        int fimDescontoDoJogo = corteAntesDescontoJogo.indexOf(",");
        String descontoDoJogo = corteAntesDescontoJogo.substring(0, fimDescontoDoJogo);


        String corteAntesPrecoFinalJogo = textoJsonDetalhesDoJogo.substring(posicaoFinal + chaveFinal.length());
        int fimPrecoFinalJogo = corteAntesPrecoFinalJogo.indexOf(",");
        String precoFinalDoJogo = corteAntesPrecoFinalJogo.substring(0, fimPrecoFinalJogo);
        double precoDoJogo = Integer.parseInt(precoFinalDoJogo) / 100.0;

        //se passar em todas as verificações, instancia um jogo com ID válido e preço
        Jogo jogoValidoComPreco = new Jogo();
        jogoValidoComPreco.nome = nomeDoJogo;
        jogoValidoComPreco.preco = precoDoJogo;

        //transforma o desconto de String pra int
        jogoValidoComPreco.desconto = Integer.parseInt(descontoDoJogo);

        //retorna o objeto inteiro e volta pro main
        return jogoValidoComPreco;

    }

    public static ArrayList<Jogo> buscarPromoEspeciais() throws Exception {

        String enderecoDetalhesCategoriasDaLoja = "https://store.steampowered.com/api/featuredcategories?cc=br";
        HttpClient navegadorDoCodigo = HttpClient.newHttpClient();
        HttpRequest pedidoDetalhesCategoriasDaLoja = HttpRequest.newBuilder(URI.create(enderecoDetalhesCategoriasDaLoja)).build();
        HttpResponse<String> respostaDetalhesCategoriasDaLoja = navegadorDoCodigo.send(pedidoDetalhesCategoriasDaLoja, HttpResponse.BodyHandlers.ofString());

        String textoJsonDetalhesCategoriasDaLoja = respostaDetalhesCategoriasDaLoja.body();

        //palavras chave para buscar no texto
        String chaveName = "name\":\"";
        String chaveSpecials = "specials";
        String chaveComingSoon = "coming_soon";
        String chaveItems = "items";
        String chaveDiscountPercent = "discount_percent\":";
        String chaveFinalPrice = "final_price\":";

        //filtros para saber as posições das chaves
        int posicaoSpecials = textoJsonDetalhesCategoriasDaLoja.indexOf(chaveSpecials);
        int posicaoComingSoon = textoJsonDetalhesCategoriasDaLoja.indexOf(chaveComingSoon);
        int posicaoItems = textoJsonDetalhesCategoriasDaLoja.indexOf(chaveItems, posicaoSpecials);

        //corte pegando a posição inicial de "items" até a posição inicial de "coming_soon" e a posição de "name" dentro desse corte
        String listaItems = textoJsonDetalhesCategoriasDaLoja.substring(posicaoItems, posicaoComingSoon);
        int posicaoName = listaItems.indexOf(chaveName);

        ArrayList<Jogo> listaJogos = new ArrayList<>();

        while (posicaoName != NAO_ACHOU_POSICAO) {

            //corta tudo que vem antes do nome do jogo, procura o caractere onde termina o nome do jogo e corta o nome completo
            String corteAntesNomeJogo = listaItems.substring(posicaoName + chaveName.length());
            int fimNomeDoJogo = corteAntesNomeJogo.indexOf("\"");
            String nomeJogoCompleto = corteAntesNomeJogo.substring(0, fimNomeDoJogo);

            //procura a posição de final price dentro da listaItems, corta o que vem antes da chave, procura onde termina e corta tudo que vem depois
            int posicaoFinalPrice = listaItems.indexOf(chaveFinalPrice, posicaoName);
            String corteAntesPrecoFinalJogo = listaItems.substring(posicaoFinalPrice + chaveFinalPrice.length());
            int fimPrecoFinalDoJogo = corteAntesPrecoFinalJogo.indexOf(",");
            String precoFinalDoJogoNoJson = corteAntesPrecoFinalJogo.substring(0, fimPrecoFinalDoJogo);

            int precoFinalConvertidoDoJogo = Integer.parseInt(precoFinalDoJogoNoJson);
            double precoFinalDoJogo = precoFinalConvertidoDoJogo / 100.0;

            //corta tudo que vem antes do número do desconto, procura o caractere onde termina o desconto e corta ele completo
            int posicaoDiscountPercent = listaItems.indexOf(chaveDiscountPercent, posicaoName);
            String corteAntesNumeroDesconto = listaItems.substring(posicaoDiscountPercent + chaveDiscountPercent.length());
            int fimNumeroDoDesconto = corteAntesNumeroDesconto.indexOf(",");
            String desconto = corteAntesNumeroDesconto.substring(0, fimNumeroDoDesconto);

            Jogo jogoCompletoMontando = new Jogo();
            jogoCompletoMontando.nome = nomeJogoCompleto;
            jogoCompletoMontando.preco = precoFinalDoJogo;
            jogoCompletoMontando.desconto = Integer.parseInt(desconto);
            listaJogos.add(jogoCompletoMontando);

            //esse +1 serve pra sempre atualizar a posição, para não entrar em loop e imprimir o primeiro nome que encontrar repetidamente
            posicaoName = listaItems.indexOf(chaveName, posicaoName + 1);

        }
        return listaJogos;

    }
}
