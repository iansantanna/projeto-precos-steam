import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Teste {
    public static void main(String[] args) throws Exception {


        String[] jogos = {"1174180", "570", "1057090"};

        for (int i = 0; i < jogos.length; i++) {
            System.out.println(buscarPreco(jogos[i]));
        }


    }

    public static String buscarPreco(String idJogo) throws Exception {
        String endereco = "https://store.steampowered.com/api/appdetails?appids=" + idJogo + "&cc=br";


        HttpClient navegador = HttpClient.newHttpClient();
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(endereco)).build();
        HttpResponse<String> resposta = navegador.send(pedido, HttpResponse.BodyHandlers.ofString());


        int codigo = resposta.statusCode();
        String texto = resposta.body();
        int posicaoNome = texto.indexOf("name\":\"");

        String pedacoNome = texto.substring(posicaoNome + 7);
        int fimNome = pedacoNome.indexOf("\"" );

        String nome = pedacoNome.substring(0, fimNome);


        int posicao = texto.indexOf("final_formatted");

        if (posicao < 0) {
            return nome + " - " + "Sem preço";
        }

        String pedaco = texto.substring((posicao));



        int inicioPreco = pedaco.indexOf("R");
        int fimPreco = pedaco.indexOf("}") - 1;
        return nome + " - " + pedaco.substring(inicioPreco, fimPreco);


    }
}
