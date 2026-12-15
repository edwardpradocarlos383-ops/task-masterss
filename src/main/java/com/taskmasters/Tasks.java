package com.taskmasters;

import net.minecraft.entity.EntityType;
import net.minecraft.item.Items;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** Pool de tarefas sorteaveis. Para adicionar uma, basta incluir uma linha aqui. */
public final class Tasks {
    private Tasks() {}

    public static final List<Supplier<Task>> POOL = List.of(
        () -> new Task.AllSheepColors("Mate uma ovelha de CADA uma das 16 cores usando uma pa de ferro", Task.weapon(Items.IRON_SHOVEL)),
        () -> new Task.Kill("Mate um Golem de Ferro no Nether", EntityType.IRON_GOLEM, 1, Task.ANY, World.NETHER),
        () -> new Task.Kill("Mate um Enderman no Overworld usando uma pa de pedra", EntityType.ENDERMAN, 1, Task.weapon(Items.STONE_SHOVEL), World.OVERWORLD),
        () -> new Task.Kill("Mate 5 galinhas usando um bacalhau cru", EntityType.CHICKEN, 5, Task.weapon(Items.COD), null),
        () -> new Task.Kill("Mate um Blaze com uma bola de neve", EntityType.BLAZE, 1, Task.SNOWBALL, null),
        () -> new Task.Kill("Mate uma vaca no End", EntityType.COW, 1, Task.ANY, World.END),
        () -> new Task.Kill("Mate um aldeao usando um machado de ouro", EntityType.VILLAGER, 1, Task.weapon(Items.GOLDEN_AXE), null),
        () -> new Task.Kill("Mate um Porco-Zumbi no Overworld usando uma enxada de madeira", EntityType.ZOMBIFIED_PIGLIN, 1, Task.weapon(Items.WOODEN_HOE), World.OVERWORLD),
        () -> new Task.Kill("Mate um Esqueleto Wither usando um graveto", EntityType.WITHER_SKELETON, 1, Task.weapon(Items.STICK), null),
        () -> new Task.Kill("Mate um Creeper no Nether", EntityType.CREEPER, 1, Task.ANY, World.NETHER),
        () -> new Task.Kill("Mate um Esqueleto no End", EntityType.SKELETON, 1, Task.ANY, World.END),
        () -> new Task.Obtain("Tenha um Totem da Imortalidade no inventario", Items.TOTEM_OF_UNDYING, 1),
        () -> new Task.Obtain("Tenha um Tridente no inventario", Items.TRIDENT, 1),
        () -> new Task.Obtain("Tenha uma Maca Dourada Encantada no inventario", Items.ENCHANTED_GOLDEN_APPLE, 1),
        () -> new Task.Obtain("Tenha um Coracao do Mar no inventario", Items.HEART_OF_THE_SEA, 1),
        () -> new Task.Obtain("Tenha um Bloco de Diamante no inventario", Items.DIAMOND_BLOCK, 1),
        () -> new Task.Obtain("Tenha 6 Olhos de Ender no inventario", Items.ENDER_EYE, 6),
        () -> new Task.Dim("Entre no End", World.END),
        () -> new Task.Wear("Vista uma armadura completa de ferro dentro do Nether",
                Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, World.NETHER),
        () -> new Task.Manual("Domestique 3 lobos e leve todos ate o Nether"),
        () -> new Task.Manual("Pesque um item encantado"),
        () -> new Task.Manual("Cure um aldeao zumbi"),
        () -> new Task.Manual("Construa um Golem de Neve e um Golem de Ferro lado a lado")
    );

    /** Sorteia n tarefas diferentes (repete a pool se houver mais jogadores que tarefas). */
    public static List<Task> pick(int n) {
        List<Task> result = new ArrayList<>();
        while (result.size() < n) {
            List<Supplier<Task>> bag = new ArrayList<>(POOL);
            Collections.shuffle(bag);
            for (Supplier<Task> s : bag) {
                if (result.size() >= n) break;
                result.add(s.get());
            }
        }
        return result;
    }
}
