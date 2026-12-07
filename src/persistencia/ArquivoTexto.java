package persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import excecoes.ArquivoException;

/** Utilidades de leitura e escrita de arquivos de texto usadas pela persistencia. */
class ArquivoTexto {
    static void criarPasta(File arquivo) {
        File pasta = arquivo.getParentFile();

        if (pasta != null) {
            pasta.mkdirs();
        }
    }

    static void escrever(BufferedWriter escritor, String linha) throws IOException {
        escritor.write(linha);
        escritor.newLine();
    }

    static ArrayList<String> lerLinhas(String caminho) throws ArquivoException {
        ArrayList<String> linhas = new ArrayList<>();

        try (BufferedReader leitor = new BufferedReader(new FileReader(caminho, StandardCharsets.UTF_8))) {
            String linha;

            while ((linha = leitor.readLine()) != null) {
                linhas.add(linha);
            }
        } catch (IOException e) {
            throw new ArquivoException("nao foi possivel ler " + caminho);
        }

        return linhas;
    }
}
