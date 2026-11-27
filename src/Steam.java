import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Steam {
    public static Jogo buscarJogo(String idJogo) throws Exception {
        String endereco = "https://store.steampowered.com/api/appdetails?appids=" + idJogo + "&cc=br";


        HttpClient navegador = HttpClient.newHttpClient();
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(endereco)).build();
        HttpResponse<String> resposta = navegador.send(pedido, HttpResponse.BodyHandlers.ofString());


        String texto = resposta.body();
        int posicaoNome = texto.indexOf("name\":\"");
        int posicaoDesconto = texto.indexOf("discount_percent");

        String pedacoNome = texto.substring(posicaoNome + 7);
        int fimNome = pedacoNome.indexOf("\"");


        String nome = pedacoNome.substring(0, fimNome);


        int posicao = texto.indexOf("final_formatted");

        if (posicao < 0) {
            Jogo achado2 = new Jogo();
            achado2.nome = nome;
            achado2.preco = "Sem preço";

            return achado2;
        }

        String pedacoDesconto = texto.substring(posicaoDesconto + 18);
        int fimDesconto = pedacoDesconto.indexOf(",");
        String desconto = pedacoDesconto.substring(0, fimDesconto);


        String pedacoPreco = texto.substring(posicao);

        int inicioPreco = pedacoPreco.indexOf("R");
        int fimPreco = pedacoPreco.indexOf("}") - 1;

        Jogo achado = new Jogo();
        achado.nome = nome;
        achado.preco = pedacoPreco.substring(inicioPreco, fimPreco);
        achado.desconto = Integer.parseInt(desconto);

        return achado;


    }
}
