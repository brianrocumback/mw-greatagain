# Guia de Instalação — Mega Walls (do zero, para iniciante)

Este guia assume que você **nunca** montou um servidor nem programou. Vai com calma, um passo
de cada vez. No fim você vai ter o modo Mega Walls rodando num servidor de Minecraft seu.

Você vai fazer 5 coisas:

1. Transformar o código em um arquivo `.jar` (o plugin pronto).
2. Criar um servidor Minecraft Paper no seu PC.
3. Colocar o plugin no servidor.
4. Montar a arena no mundo (dois lados + uma parede no meio).
5. Configurar com comandos e testar.

---

## Passo 1 — Conseguir o arquivo `.jar` do plugin

O código precisa ser "compilado" (virar um `.jar`). Você tem dois caminhos. **Recomendo o A**,
porque não instala nada no seu PC — o próprio GitHub compila pra você de graça.

### Caminho A (recomendado): deixar o GitHub compilar

1. Crie uma conta grátis em https://github.com se ainda não tiver.
2. Clique em **New repository** (novo repositório), dê um nome como `mega-walls`, marque como
   **Público** e crie.
3. Na página do repositório vazio, clique em **uploading an existing file** (enviar arquivos).
4. Arraste **todo o conteúdo da pasta do projeto** (o arquivo `pom.xml`, a pasta `src`, a pasta
   `.github`, etc.) para lá e confirme (**Commit changes**).
5. Vá na aba **Actions** do repositório. Vai aparecer um processo rodando chamado
   "Compilar MegaWalls". Espere ele terminar (fica verde, ~1–2 minutos).
6. Clique nesse processo. Lá embaixo, em **Artifacts**, vai ter **MegaWalls-plugin**. Baixe.
   Dentro do zip está o seu `MegaWalls-0.1.0.jar`. Pronto!

> Se a aba Actions pedir para habilitar workflows, clique em "I understand... enable".

### Caminho B: compilar no seu PC

Só siga por aqui se quiser aprender a parte técnica.

1. Instale o **Java 21 (JDK)**: https://adoptium.net (baixe o "Temurin 21").
2. Instale o **Maven**: https://maven.apache.org/download.cgi (siga o guia de instalação deles).
3. Abra o terminal/prompt dentro da pasta do projeto (onde está o `pom.xml`) e rode:

   ```
   mvn clean package
   ```

4. O plugin pronto aparece em `target/MegaWalls-0.1.0.jar`.

---

## Passo 2 — Criar o servidor Paper

1. Vá em https://papermc.io/downloads/paper e baixe a versão **1.21.4** (o arquivo `.jar` do
   servidor). É importante ser 1.21.x, que é para o qual o plugin foi feito.
2. Crie uma pasta no seu PC, por exemplo `MeuServidor`, e coloque esse `.jar` dentro.
3. Nessa pasta, crie um arquivo de texto chamado `start.bat` (no Windows) com o conteúdo:

   ```
   java -Xmx2G -jar paper-1.21.4.jar nogui
   ```

   (troque `paper-1.21.4.jar` pelo nome exato do arquivo que você baixou.)
4. Dê dois cliques no `start.bat`. Vai rodar e parar pedindo para aceitar as regras. Abra o
   arquivo `eula.txt` que apareceu, troque `eula=false` por `eula=true`, salve.
5. Rode o `start.bat` de novo. Agora o servidor sobe de verdade. Quando aparecer "Done", está no ar.
6. Digite `stop` no console para desligar quando quiser.

> Dica: você e seus amigos entram pelo Minecraft Java em **Multijogador → Conexão direta** usando
> o IP do seu PC. Para amigos de fora da sua casa, você vai precisar liberar a porta (25565) no
> roteador ou usar um serviço de túnel — isso é assunto para depois de funcionar localmente.

---

## Passo 3 — Instalar o plugin

1. Com o servidor desligado, abra a pasta `plugins` (ela nasce dentro de `MeuServidor` depois do
   primeiro boot).
2. Copie o `MegaWalls-0.1.0.jar` para dentro de `plugins`.
3. Ligue o servidor. Nos logs deve aparecer "MegaWalls ativado!". Vai nascer também
   `plugins/MegaWalls/config.yml` (você não precisa editar na mão — os comandos fazem isso).

---

## Passo 4 — Montar a arena no mundo

Entre no servidor e vire **operador** para poder usar os comandos de admin. No console do
servidor digite (troque `SeuNick`):

```
op SeuNick
```

Agora, dentro do jogo, construa (ou escolha um lugar no mapa) com:

- **Um lobby** — onde as pessoas esperam.
- **Um lado para o time Vermelho** e **um lado para o Azul**, afastados.
- Em cada lado, um ponto onde o **Wither** vai ficar (deixe um espaço aberto em volta).
- **Uma parede no meio**, separando os dois lados. Pode ser uma parede simples de pedra; o plugin
  cuida de levantá-la e derrubá-la. Você só precisa dizer a região dela.

Dica de iniciante: use o modo criativo (`/gamemode creative`) para construir rápido.

---

## Passo 5 — Configurar com comandos e testar

Fique de pé no lugar certo e rode cada comando (você precisa ser OP):

```
/mw setlobby                      (fique no lobby e rode)
/mw setspawn VERMELHO             (fique no spawn do time vermelho)
/mw setspawn AZUL                 (fique no spawn do time azul)
/mw setwither VERMELHO            (fique onde o wither vermelho deve nascer)
/mw setwither AZUL                (fique onde o wither azul deve nascer)
/mw setwall VERMELHO pos1         (fique num canto da parede)
/mw setwall VERMELHO pos2         (vá ao canto oposto da parede e rode)
```

> A "parede" pode ser a mesma região no meio para os dois times. Se quiser paredes separadas
> por time, repita o `setwall AZUL pos1/pos2` na parede do lado azul. Se você usar só uma, basta
> configurar a do VERMELHO — o importante é que exista uma barreira.

Confira se está tudo certo:

```
/mw status
```

Se disser "Arena configurada e pronta", pode testar. Com pelo menos 2 jogadores online a
partida começa sozinha. Para forçar o início na hora (sozinho, para testar):

```
/mw comecar
```

Para escolher sua classe, use o item **Estrela do Nether** no lobby (clique direito) ou o
comando `/mw kit`. Para resetar tudo:

```
/mw parar
```

---

## Comandos de referência

| Comando | Para que serve | Quem usa |
|---|---|---|
| `/mw kit` | Abrir o menu de classes | Todos |
| `/mw status` | Ver a fase atual e o que falta configurar | Todos |
| `/mw setlobby` | Definir o lobby na sua posição | Admin |
| `/mw setspawn <VERMELHO\|AZUL>` | Definir o spawn de um time | Admin |
| `/mw setwither <VERMELHO\|AZUL>` | Definir onde o Wither do time nasce | Admin |
| `/mw setwall <VERMELHO\|AZUL> <pos1\|pos2>` | Marcar os cantos da parede | Admin |
| `/mw comecar` | Forçar o início da partida | Admin |
| `/mw parar` | Resetar a partida | Admin |

---

## Como se joga (as regras)

Você nasce no seu lado com as paredes de pé. Tem um tempo para minerar, pegar comida e montar
defesa em volta do seu Wither. Quando as paredes caem, o combate começa e os Withers aparecem.
Enquanto o **seu** Wither estiver vivo, você renasce ao morrer. Destrua o Wither inimigo para
tirar o renascimento deles e depois elimine os jogadores que sobraram. O último time com
jogadores vivos vence.

---

## Problemas comuns

**"O plugin não aparece / erro no log."** Confirme que o servidor é Paper 1.21.x e que você
usou o Java 21. Versões diferentes de Minecraft podem não carregar o plugin.

**"Não consigo usar `/mw setlobby`."** Você precisa ser OP. Rode `op SeuNick` no console do
servidor.

**"A partida não começa."** Rode `/mw status` para ver o que falta. Ela precisa de todos os
spawns e Withers configurados e de pelo menos 2 jogadores (ou use `/mw comecar`).

**"O Wither some / não some do jeito certo."** Verifique se o local do Wither tem espaço aberto
e se você rodou `/mw setwither` para os dois times.

---

## E agora?

Quando isso estiver rodando, o próximo passo natural é **adicionar mais classes** e depois
**quatro times**. O arquivo `DESIGN.md` tem o roadmap completo em ordem de prioridade. Me chame
que a gente faz a próxima peça juntos.
