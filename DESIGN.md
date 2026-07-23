# Mega Walls — Documento de Game Design (a "planta" do projeto)

Este documento é o mapa do projeto. Ele descreve como o Mega Walls funciona, o que
a nossa recriação já faz, e o caminho para chegar perto do original do Hypixel. Guarde
este arquivo: sempre que você quiser adicionar algo novo, ele te diz onde a peça encaixa.

## 1. O que é o Mega Walls, em uma frase

Dois (ou quatro) times começam separados por paredes, têm um tempo para se preparar e
minerar recursos, e quando as paredes caem eles lutam. Cada time defende um **Wither**
(um chefão). Enquanto o seu Wither está vivo, seus jogadores renascem quando morrem.
Quando o Wither de um time é destruído, as mortes daquele time passam a ser definitivas.
Vence o último time com jogadores vivos.

O que torna o modo especial não é só o "última equipe de pé": é a combinação de **classes**
(cada jogador escolhe uma, com habilidades próprias), a **fase de construção** (você fortifica
seu lado e protege seu Wither), e a **tensão do Wither** (perder o Wither vira um ponto sem volta).

## 2. O ciclo de uma partida (as fases)

**Lobby / espera.** Jogadores entram, escolhem a classe e aguardam. Quando há gente
suficiente, começa uma contagem regressiva.

**Preparação (paredes levantadas).** Cada time nasce no seu lado, separado dos outros por
paredes sólidas. Aqui você mina, coleta comida, constrói defesas ao redor de onde o Wither
vai aparecer e se posiciona. Não há PvP entre times nesta fase — as paredes bloqueiam a
passagem. No original isso dura vários minutos.

**Queda das paredes.** As paredes somem de uma vez. Os Withers aparecem, um por time. O
combate está liberado.

**Combate.** Os times avançam, tentam destruir o Wither inimigo e eliminar os jogadores
adversários. Enquanto o seu Wither vive, você renasce ao morrer. O objetivo é destruir o
Wither inimigo para tirar o "renascimento" deles, e então caçar os que sobraram.

**Fim.** Quando só resta um time com jogadores vivos, ele vence. O sistema limpa tudo,
restaura o mapa e volta todo mundo pro lobby.

No Hypixel existe ainda uma fase final de **morte súbita / deathmatch** (uma borda que
encolhe, forçando o confronto se a partida se arrastar). Isso é um próximo passo — veja a
seção 7.

## 3. Times

O MVP tem dois times: **Vermelho** e **Azul**. O original tem quatro (soma-se **Verde** e
**Amarelo**). A estrutura do código já foi feita pensando nisso: adicionar um time é
acrescentar uma linha no arquivo `Team.java` e configurar spawn/Wither/parede dele pelos
comandos. Os jogadores são distribuídos automaticamente e de forma equilibrada entre os times.

## 4. O Wither

Cada time tem um Wither que fica parado num local fixo (definido por você na configuração).
Ele não voa nem ataca — é um alvo a ser defendido e atacado. A vida dele é configurável (o
padrão é 300). Uma barra no topo da tela mostra a vida do Wither de cada time.

Regras importantes que a nossa versão já aplica: o Wither não explode blocos ao nascer (isso
estragaria o mapa), não pode ser atacado antes das paredes caírem, e ao morrer ele marca o
time como "sem renascimento". Não larga itens ao morrer.

## 5. Classes (kits) — o coração do modo

Cada jogador escolhe uma classe antes da partida. A classe define armadura, armas, uma
**passiva** (efeito permanente) e uma **habilidade ativa** (usada com um item, com tempo de
recarga). No Hypixel cada classe ainda evolui em quatro níveis conforme você joga com ela.

**Já implementadas nesta versão (exemplos completos e funcionais):**

- **Guerreiro** — corpo a corpo resistente. Armadura de ferro, espada de ferro. Passiva:
  regeneração lenta constante. Habilidade "Fúria": força temporária.
- **Arqueiro** — longo alcance e mobilidade. Arco, flechas, armadura leve. Passiva:
  velocidade. Habilidade "Salto": impulso na direção do olhar.

Elas servem de **molde**: criar uma classe nova é copiar um desses arquivos, trocar os itens
e a habilidade, e registrá-la. O guia técnico dentro do código explica isso.

**Roteiro de classes inspiradas no original (próximos passos), para dar identidade:**
Herobrine, Zumbi, Esqueleto, Enderman, Homem-Porco (Pigman), Blaze, Aranha, Creeper, Golem,
Dreadlord, Renegado, Cavaleiro da Morte, Bruxo, Fera. Cada uma vira uma tarefa isolada e
pequena — dá pra soltar uma por semana e manter a comunidade animada com novidades.

## 6. Anti-cheat e anti-boost (o motivo pelo qual você começou isso)

Sua motivação principal é fugir de cheaters e boosters. Um servidor **seu** já resolve boa
parte, porque você controla quem entra e as regras. O plano de defesa, em camadas:

**Contra cheaters (hack clients).** Instalar um anti-cheat maduro e testado — no mundo Paper,
os mais usados são gratuitos e de código aberto e pegam a maioria dos hacks de movimento e
combate (fly, speed, killaura, reach, autoclicker). Isso entra como um plugin separado ao lado
do nosso. Além disso, o próprio modo ajuda: sem PvP na preparação e com o servidor autoritativo
sobre spawns e fases, várias trapaças perdem efeito.

**Contra boosters (contas fracas de propósito para inflar estatísticas).** Aqui a defesa é de
desenho, não de código de detecção: partidas com fila e ranque, exigir conta com algum tempo
de casa antes de valer ranque, limitar quantas partidas seguidas contam entre as mesmas
pessoas, e ter moderação humana com poder de reverter estatísticas. Como o banco de dados é seu,
você pode zerar ganhos suspeitos — algo que ninguém consegue fazer no Hypixel.

**Moderação e comunidade.** Um Discord, cargos de moderador, sistema de denúncia com replay/log
das partidas, e banimento rápido. Numa comunidade pequena e engajada, a moderação humana é a
arma mais forte contra os dois problemas.

Nada disso precisa estar pronto na primeira versão. A base já foi pensada para conviver com um
anti-cheat externo, e o resto entra conforme a comunidade cresce.

## 7. O que já existe e o que falta (roadmap)

**Pronto nesta versão (MVP jogável):** máquina de fases completa (lobby → preparação → queda
das paredes → combate → fim), dois times, Withers com barra de vida e proteção contra griefing,
paredes que sobem e caem e restauram o mapa no fim, respawn ligado à vida do Wither, condição de
vitória, sistema de classes com duas classes completas e menu de seleção, e todos os comandos de
configuração da arena por dentro do jogo.

**Próximos passos sugeridos, em ordem de impacto:**
1. Mais classes (usar as duas atuais como molde).
2. Quatro times em vez de dois.
3. Placar lateral (scoreboard) mostrando times, vivos e status dos Withers.
4. Suporte a várias arenas/mapas ao mesmo tempo.
5. Banco de dados de estatísticas (vitórias, abates, abates finais) — base para ranque.
6. Fase de morte súbita (borda encolhendo) para partidas longas.
7. Sistema de níveis por classe, como no original.
8. Integração com anti-cheat e ferramentas de moderação.

## 8. Como o código está organizado (visão rápida)

O plugin é escrito em Java para servidores Paper. As peças:

- `MegaWalls` — liga tudo quando o servidor sobe.
- `game/` — o cérebro: fases (`GameManager`), configuração da arena (`Arena`), paredes
  (`WallManager`), Withers (`WitherManager`), times e estados.
- `kits/` — o sistema de classes: a base (`Kit`), o gerenciador com o menu (`KitManager`) e as
  classes de exemplo.
- `listeners/` — reagem aos eventos do jogo (mortes, cliques, dano, proteção do Wither).
- `commands/` — o comando `/mw` que configura e controla as partidas.

Cada arquivo tem comentários em português explicando o que faz. É de propósito: ele foi escrito
para você conseguir ler e mexer aos poucos, mesmo começando do zero.
