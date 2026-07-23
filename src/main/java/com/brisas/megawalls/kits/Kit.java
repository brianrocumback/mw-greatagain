package com.brisas.megawalls.kits;

import org.bukkit.Material;
import org.bukkit.entity.Player;

/**
 * Base de uma classe/kit. Para criar uma classe nova, crie uma sub-classe
 * disso, defina os itens em aplicar() e (opcional) a habilidade().
 */
public abstract class Kit {

    private final String id;
    private final String nome;
    private final Material icone;
    private final String descricao;

    protected Kit(String id, String nome, Material icone, String descricao) {
        this.id = id;
        this.nome = nome;
        this.icone = icone;
        this.descricao = descricao;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public Material getIcone() { return icone; }
    public String getDescricao() { return descricao; }

    /** Entrega os itens, armadura e efeitos passivos do kit ao jogador. */
    public abstract void aplicar(Player p);

    /** Ativada quando o jogador usa o item de habilidade. Padrao: nada. */
    public void habilidade(Player p) {
        // sem habilidade ativa por padrao
    }

    /** Cooldown da habilidade em segundos. 0 = sem habilidade. */
    public int cooldownSegundos() {
        return 0;
    }

    /** Material do item que ativa a habilidade (clique direito). Null = nenhum. */
    public Material itemHabilidade() {
        return null;
    }
}
