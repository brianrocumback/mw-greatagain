# MegaWalls (recriação para servidor Paper)

Recriação do modo **Mega Walls** do Hypixel como plugin para servidor Minecraft **Paper 1.21.x**.
Projeto feito para ser lido e evoluído por partes, com comentários em português no código.

## Comece por aqui

- **`GUIA-INSTALACAO.md`** — passo a passo do zero: gerar o `.jar`, montar o servidor, instalar,
  configurar a arena e testar. Comece por este se você é iniciante.
- **`DESIGN.md`** — a "planta" do jogo: como o Mega Walls funciona, o que já está pronto, o
  roadmap e a estratégia anti-cheat/anti-boost.

## O que esta versão (MVP) já faz

Fases completas (lobby → preparação com paredes → queda das paredes → combate → fim), dois times
(Vermelho e Azul), Withers com barra de vida e proteção anti-griefing, paredes que sobem/caem e
restauram o mapa, respawn ligado à vida do Wither, condição de vitória, sistema de classes com
duas classes de exemplo e menu de seleção, e comandos de configuração da arena dentro do jogo.

## Gerar o `.jar`

Mais fácil: suba a pasta num repositório do GitHub e a Action inclusa (`.github/workflows/build.yml`)
compila sozinha — baixe o `.jar` na aba **Actions → Artifacts**. Ou localmente com Java 21 + Maven:

```
mvn clean package
```

O resultado fica em `target/MegaWalls-0.1.0.jar`. Detalhes no guia.

## Licença

Projeto pessoal de comunidade. "Mega Walls" e "Hypixel" pertencem aos seus donos; esta é uma
recriação independente do conceito de jogo, sem usar código ou assets originais.
