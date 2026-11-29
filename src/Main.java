import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {

    private static final String PASTA = "src/";

    public static void main(String[] args) throws IOException {

        // ETAPA 1: ler os bytes escondidos no final do JPG (depois do marcador FFD9)
        byte[] bytesJpg = Files.readAllBytes(Paths.get(PASTA + "pista_01.jpg"));
        int fimImagem = -1;
        for (int i = bytesJpg.length - 2; i >= 0; i--) {
            if ((bytesJpg[i] & 0xFF) == 0xFF && (bytesJpg[i + 1] & 0xFF) == 0xD9) {
                fimImagem = i + 2;
                break;
            }
        }
        if (fimImagem < 0 || fimImagem >= bytesJpg.length) {
            System.out.println("Nenhum dado oculto encontrado na imagem.");
            return;
        }
        String ocultoBase64 = new String(bytesJpg, fimImagem, bytesJpg.length - fimImagem,
                StandardCharsets.UTF_8).trim();
        System.out.println("[1] Dado oculto (Base64): " + ocultoBase64);

        // ETAPA 2: Base64 revela a chave e o alvo
        Decodificador base64 = new DecodificadorBase64();
        String pista = base64.decodificar(ocultoBase64);
        System.out.println("[2] Pista decodificada: " + pista);

        // Formato esperado: "Chave_Cesar: 7 | Alvo: mensagem.txt"
        String[] partes = pista.split("\\|");
        int chave = Integer.parseInt(partes[0].split(":")[1].trim());
        String alvo = partes[1].split(":")[1].trim();

        // ETAPA 3: Cifra de César no arquivo alvo
        String cifrado = new String(Files.readAllBytes(Paths.get(PASTA + alvo)),
                StandardCharsets.UTF_8).trim();
        Decodificador cesar = new DecodificadorCesar(chave);
        String instrucao = cesar.decodificar(cifrado);
        System.out.println("[3] Instrução suprema: " + instrucao);

        // ETAPA 4: filtro no canal vermelho (regra do UML: ímpar = preto, par = branco)
        FiltroImagem filtro = new FiltroVermelhoMagico();
        filtro.aplicarFiltro(PASTA + "ruido.bmp", PASTA + "resultado.png");
        System.out.println("[4] Imagem gerada: " + PASTA + "resultado.png");
    }
}
