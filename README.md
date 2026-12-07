# Bomberman em Java

Clone do jogo Bomberman com interface gráfica (Swing), desenvolvido para a
disciplina de Programação Orientada a Objetos (UFPel, 2026/2). O jogo roda em
tempo real: cada inimigo e cada bomba têm a sua própria thread. Também existe
um modo console, por turnos, usado na etapa parcial (`--console`).

Autor: Ramiro Quevedo Paz.

## Requisitos

- JDK 17 ou superior (testado com o Temurin 21)
- Terminal com suporte a UTF-8 (no Windows Terminal, `chcp 65001`)

## Compilar e executar

Execute sempre a partir da pasta raiz do projeto (a que contém `src` e
`mapas`), pois os mapas, o jogo salvo e o ranking usam caminhos relativos.

Windows (PowerShell):

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java "-Dfile.encoding=UTF-8" -cp out Main
```

(No PowerShell, o argumento `-D` precisa ficar entre aspas.)

Linux ou macOS:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -Dfile.encoding=UTF-8 -cp out Main
```

Para jogar no modo console (por turnos), acrescente `--console`
(no PowerShell: `java "-Dfile.encoding=UTF-8" -cp out Main --console`):

```bash
java -Dfile.encoding=UTF-8 -cp out Main --console
```

Também é possível abrir a pasta em uma IDE (VS Code, IntelliJ, Eclipse) e
executar a classe `Main`, com a raiz do projeto como diretório de trabalho.

## Como jogar (interface gráfica)

Destrua os caixotes com bombas, derrote todos os inimigos e atravesse a
porta de saída, que fica escondida sob um caixote e só abre quando não
sobra nenhum inimigo. O jogo é em tempo real: os inimigos andam sozinhos
(o rastreador é mais rápido) e a bomba explode 5 segundos após plantada.
O fogo também atinge o jogador.

Menu inicial: **Jogar** (novo jogo com nome e dificuldade, ou carregar jogo
salvo), **Ranking** (top 10) e **Sair**.

| Tecla / botão | Ação |
|---------------|------|
| `W` `A` `S` `D` ou setas | mover |
| `B` ou espaço / botão *Plantar bomba* | plantar bomba |
| `P` / botão *Pausar* | pausar e continuar (para inimigos, bombas e relógio) |
| botão *Dica* | informe uma posição (ex.: `C5`); diz se há power-up escondido a até 2 casas (3 por partida) |
| `X` / botão *DEBUG* | mostra os itens e a porta sob os caixotes |
| botão *Sair* | salvar e voltar ao menu, Reiniciar Jogo, Novo Jogo ou continuar |

No modo console os comandos são `W` `A` `S` `D`, `B`, `E` (esperar um turno),
`H` (dica), `X` (debug) e `Q` (pausa).

Símbolos do console: `P` jogador, `C` inimigo comum, `R` rastreador,
`S` sabotador, `█` parede, `#` caixote, `B` bomba, `+` fogo, `U` power-up de
bomba, `O` power-up de raio, `D` porta de saída. Na interface gráfica, o
tabuleiro usa as mesmas letras sobre círculos e blocos coloridos.

- **Dificuldades:** fácil (mapa 11x11, 5 inimigos), médio (15x15, 10) e
  difícil (21x21, 15). O sabotador, que transforma bombas em armadilhas,
  só aparece no médio e no difícil.
- **Vidas:** você começa com 3. Ao ser atingido, a fase reinicia mantendo
  vidas e pontos; sem vidas, é game over.
- **Ranking:** ao fim de cada partida, o resultado entra no top 10
  (maior pontuação primeiro; empate decidido pelo menor tempo).

## Arquivos gerados

| Arquivo | Conteúdo |
|---------|----------|
| `data/saves/jogo_salvo.txt` | partida salva (menu de pausa → salvar) |
| `data/ranking.txt` | ranking, uma linha `nome;pontuação;tempo` por jogador |
| `data/mapas/*.txt` | layouts dos mapas (`█` parede, `.` livre); podem ser editados |

## Estrutura do projeto

```
src/
  Main.java              ponto de entrada (GUI, ou console com --console)
  console/               modo texto (MenuConsole, ModoConsole, Tela)
  modelo/                regras do jogo (Jogo, Fase, Colisoes, Explosoes, Tabuleiro, ...)
    blocos/ bombas/ inimigos/ itens/ personagens/
    threads/             ThreadJogo, ThreadInimigo, ThreadBomba e GerenciadorThreads
  excecoes/              exceções personalizadas (JogoException e filhas)
  interfaces/            IDestrutivel, IMovel, ITemporizavel
  persistencia/          geração de mapas, salvar/carregar (PartidaSalva) e ranking
  gui/                   interface gráfica Swing (JanelaPrincipal, PainelMenu, PainelJogo, DesenhoTabuleiro)
data/                    mapas, partida salva e ranking
docs/                    diagrama de classes (.puml, .svg, .png, .pdf) e relatório
```

O diagrama de classes está em `docs/diagrama.puml` (PlantUML) e o relatório
do trabalho em `docs/relatorio_bomberman.pdf`.
