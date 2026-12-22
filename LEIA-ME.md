# Music Player (Forge 1.8.9)

## Gerar o .jar pelo GitHub (sem instalar nada no PC)
1. Crie um repositorio em github.com.
2. Extraia este zip e envie TODO o conteudo (Add file > Upload files), mantendo as pastas.
   Confira se o arquivo `.github/workflows/build.yml` foi junto. Se nao foi, crie-o pelo site.
3. Abra a aba Actions, espere o "Compilar mod" terminar e baixe o `mod-jar`.

## Gerar no seu PC
Com JDK 17 instalado, rode `gradlew.bat build` (Windows) ou `bash gradlew build`.
O mod fica em `build/libs`.

## Instalar
Instale o Forge 1.8.9 e coloque o `musicplayer-1.0.0.jar` em `.minecraft/mods`.
Abra o jogo uma vez: a pasta `.minecraft/musicas` sera criada.
Coloque arquivos .mp3, .ogg ou .wav nela e aperte R.

## Teclas (mudam em Opcoes > Controles)
P tocar/pausar | setas: esquerda/direita troca musica, cima/baixo volume
O abre a pasta | R recarrega | H fixa o aviso na tela
As teclas funcionam dentro do mundo.
