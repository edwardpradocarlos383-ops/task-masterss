package com.taskmasters;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.Set;
import java.util.function.Predicate;

/** Uma tarefa. Cada subclasse sabe detectar sozinha quando foi concluida. */
public abstract class Task {
    public final String description;
    protected boolean done = false;

    protected Task(String description) {
        this.description = description;
    }

    public boolean isDone() { return done; }
    public void markDone() { done = true; }
    public boolean isManual() { return false; }
    public void onKill(ServerPlayerEntity p, LivingEntity victim, DamageSource src) {}
    public void poll(ServerPlayerEntity p) {}
    public String progress() { return ""; }

    // ---- filtros de "como matou" ----
    public static final Predicate<DamageSource> ANY = ds -> true;
    public static final Predicate<DamageSource> SNOWBALL = ds -> ds.getSource() instanceof SnowballEntity;

    /** Golpe corpo a corpo com o item na mao principal. */
    public static Predicate<DamageSource> weapon(Item item) {
        return ds -> ds.getAttacker() instanceof LivingEntity a
                && ds.getSource() == a
                && a.getMainHandStack().isOf(item);
    }

    // ---- tipos de tarefa ----

    public static class Kill extends Task {
        private final EntityType<?> type;
        private final int needed;
        private final Predicate<DamageSource> how;
        private final RegistryKey<World> dim;
        private int count = 0;

        public Kill(String d, EntityType<?> type, int needed, Predicate<DamageSource> how, RegistryKey<World> dim) {
            super(d);
            this.type = type; this.needed = needed; this.how = how; this.dim = dim;
        }

        @Override
        public void onKill(ServerPlayerEntity p, LivingEntity v, DamageSource s) {
            if (done || v.getType() != type || !how.test(s)) return;
            if (dim != null && v.getWorld().getRegistryKey() != dim) return;
            if (++count >= needed) done = true;
        }

        @Override
        public String progress() { return needed > 1 ? count + "/" + needed : ""; }
    }

    /** Matar ovelhas de todas as 16 cores com um item especifico. */
    public static class AllSheepColors extends Task {
        private final Predicate<DamageSource> how;
        private final Set<DyeColor> seen = EnumSet.noneOf(DyeColor.class);

        public AllSheepColors(String d, Predicate<DamageSource> how) {
            super(d);
            this.how = how;
        }

        @Override
        public void onKill(ServerPlayerEntity p, LivingEntity v, DamageSource s) {
            if (done || !(v instanceof SheepEntity sheep) || !how.test(s)) return;
            seen.add(sheep.getColor());
            if (seen.size() >= DyeColor.values().length) done = true;
        }

        @Override
        public String progress() { return seen.size() + "/" + DyeColor.values().length; }
    }

    /** Ter N de um item no inventario. */
    public static class Obtain extends Task {
        private final Item item;
        private final int amount;

        public Obtain(String d, Item item, int amount) {
            super(d);
            this.item = item; this.amount = amount;
        }

        @Override
        public void poll(ServerPlayerEntity p) {
            if (!done && p.getInventory().count(item) >= amount) done = true;
        }
    }

    /** Estar em uma dimensao. */
    public static class Dim extends Task {
        private final RegistryKey<World> dim;

        public Dim(String d, RegistryKey<World> dim) {
            super(d);
            this.dim = dim;
        }

        @Override
        public void poll(ServerPlayerEntity p) {
            if (!done && p.getWorld().getRegistryKey() == dim) done = true;
        }
    }

    /** Vestir armadura completa (opcionalmente em uma dimensao). */
    public static class Wear extends Task {
        private final Item head, chest, legs, feet;
        private final RegistryKey<World> dim;

        public Wear(String d, Item head, Item chest, Item legs, Item feet, RegistryKey<World> dim) {
            super(d);
            this.head = head; this.chest = chest; this.legs = legs; this.feet = feet; this.dim = dim;
        }

        @Override
        public void poll(ServerPlayerEntity p) {
            if (done) return;
            if (dim != null && p.getWorld().getRegistryKey() != dim) return;
            if (p.getEquippedStack(EquipmentSlot.HEAD).isOf(head)
                    && p.getEquippedStack(EquipmentSlot.CHEST).isOf(chest)
                    && p.getEquippedStack(EquipmentSlot.LEGS).isOf(legs)
                    && p.getEquippedStack(EquipmentSlot.FEET).isOf(feet)) {
                done = true;
            }
        }
    }

    /** Nao detectavel automaticamente: um OP confirma com /tm concluir <jogador>. */
    public static class Manual extends Task {
        public Manual(String d) { super(d + " §7(manual: um OP confirma com /tm concluir)"); }
        @Override public boolean isManual() { return true; }
    }
}
