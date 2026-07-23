package com.brisas.megawalls.game;

import org.bukkit.ChatColor;
import org.bukkit.boss.BarColor;

/**
 * Os times da partida. Este MVP usa 2 times (Vermelho e Azul).
 * Para adicionar mais (Verde, Amarelo) basta acrescentar aqui e nos comandos.
 */
public enum Team {

    VERMELHO("Vermelho", ChatColor.RED, BarColor.RED),
    AZUL("Azul", ChatColor.AQUA, BarColor.BLUE);

    private final String nome;
    private final ChatColor cor;
    private final BarColor corBarra;

    Team(String nome, ChatColor cor, BarColor corBarra) {
        this.nome = nome;
        this.cor = cor;
        this.corBarra = corBarra;
    }

    public String getNome() {
        return nome;
    }

    public ChatColor getCor() {
        return cor;
    }

    public BarColor getCorBarra() {
        return corBarra;
    }

    /** Nome ja colorido, pronto para mostrar no chat. */
    public String colorido() {
        return cor + nome + ChatColor.RESET;
    }

    /** Nome usado como chave no config (VERMELHO / AZUL). */
    public String chave() {
        return name();
    }
}
