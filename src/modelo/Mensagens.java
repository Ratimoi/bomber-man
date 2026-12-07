package modelo;

import java.util.ArrayList;
import java.util.List;

/** Historico curto de mensagens mostradas ao jogador. */
public class Mensagens {
    private static final int MAXIMO = 20;
    private static final int VISIVEIS = 5;

    private final List<String> lista = new ArrayList<>();

    public void registrar(String mensagem) {
        lista.add(mensagem);

        if (lista.size() > MAXIMO) {
            lista.remove(0);
        }
    }

    public void limpar() {
        lista.clear();
    }

    public List<String> getUltimas() {
        int de = Math.max(0, lista.size() - VISIVEIS);

        return new ArrayList<>(lista.subList(de, lista.size()));
    }
}
