# Task Masters (mod Fabric 1.21.1)

Inspirado no video "Minecraft Task Masters" do Dream.

## Como funciona
- Todos os jogadores dividem UM corpo (inventario, vida, fome, XP, efeitos, posicao).
- Cada jogador recebe uma tarefa aleatoria. Os turnos seguem uma ordem sorteada.
- Quem esta esperando vira espectador no ponto mais alto do mundo e ve so uma TELA PRETA:
  - proximo da fila: "Faltam X segundos para voce jogar"
  - os demais: "Fulano esta na sua frente" + tempo estimado
- Vence quem cumprir a propria tarefa durante o seu turno (mude `ONLY_OWN_TURN` em Game.java se quiser outra regra).

## Comandos
- `/tm iniciar [segundos]`  inicia (padrao: 120s por turno). Requer OP / cheats ligados.
- `/tm parar`  cancela e devolve os inventarios originais.
- `/tm concluir <jogador>`  confirma tarefas manuais.
- `/tarefa`  mostra a sua tarefa.

## Instalacao
- TODOS os jogadores precisam do mod + Fabric API (a tela preta e desenhada no cliente).
- Compilar: instale Java 21 + Gradle 8.8+, rode `gradle wrapper` e depois `./gradlew build`.
  O .jar fica em build/libs/.

## Adicionar tarefas
Edite `Tasks.java` e inclua uma linha na POOL.
