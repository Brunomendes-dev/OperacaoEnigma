import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class FiltroVermelhoMagico implements FiltroImagem {

    private static final int PRETO = 0xFF000000;
    private static final int BRANCO = 0xFFFFFFFF;

    @Override
    public void aplicarFiltro(String caminhoEntrada, String caminhoSaida) throws IOException {
        BufferedImage entrada = ImageIO.read(new File(caminhoEntrada));
        if (entrada == null) {
            throw new IOException("Não foi possível ler a imagem: " + caminhoEntrada);
        }

        int largura = entrada.getWidth();
        int altura = entrada.getHeight();
        BufferedImage saida = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                int vermelho = (entrada.getRGB(x, y) >> 16) & 0xFF;
                // Ímpar = preto, Par = branco
                saida.setRGB(x, y, (vermelho % 2 != 0) ? PRETO : BRANCO);
            }
        }

        ImageIO.write(saida, "png", new File(caminhoSaida));
    }
}
