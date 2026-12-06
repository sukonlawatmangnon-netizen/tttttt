package com.herogolem.entity;

import com.herogolem.gui.HeroGolemMenu;
import com.herogolem.registry.ModRegistry;
import com.herogolem.registry.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Veeraburut - village knight golem.
 * 600 HP, vanilla iron golem movement speed (0.25), 100 iron to awaken,
 * iron-only repairs with a tiny permanent frailty, throw-away sword + suicide charge
 * at the breaking point, armor, five conditioned upgrades and a secret final form.
 */
public class HeroGolemEntity extends TamableAnimal {
    public static final double BASE_MAX_HEALTH = 600.0D;
    public static final double NORMAL_SPEED = 0.25D;
    public static final int LAST_STAND_HEALTH = 60;
    public static final int ASCEND_TICKS = 3600;

    public enum Order { FOLLOW, STAY, GUARD_HOME, GUARD_OWNER }

    private static final EntityDataAccessor<Integer> DATA_ORDER = SynchedEntityData.defineId(HeroGolemEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_REPAIRS = SynchedEntityData.defineId(HeroGolemEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_KILLS = SynchedEntityData.defineId(HeroGolemEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_UPGRADE = SynchedEntityData.defineId(HeroGolemEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ASCENDED = SynchedEntityData.defineId(HeroGolemEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_EMERGENCY = SynchedEntityData.defineId(HeroGolemEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_LAST_STAND = SynchedEntityData.defineId(HeroGolemEntity.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer armor = new SimpleContainer(4);
    private BlockPos home = BlockPos.ZERO;
    private int ascendTicks = 0;
    private int lastStandTicks = 0;
    private int emergencySaves = 0;
    private long lastEmergencyTick = -10000;
    private Order orderBeforeEmergency = Order.FOLLOW;
    private boolean trackerRegistered = false;

    public HeroGolemEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.2F);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, BASE_MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, NORMAL_SPEED)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ORDER, Order.FOLLOW.ordinal());
        this.entityData.define(DATA_REPAIRS, 0);
        this.entityData.define(DATA_KILLS, 0);
        this.entityData.define(DATA_UPGRADE, 0);
        this.entityData.define(DATA_ASCENDED, false);
        this.entityData.define(DATA_EMERGENCY, false);
        this.entityData.define(DATA_LAST_STAND, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new HeroGolemGoals.LastStandChargeGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(3, new HeroGolemGoals.FollowOwnerGoal(this));
        this.goalSelector.addGoal(4, new HeroGolemGoals.GuardHomeGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, true));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Order", getOrder().ordinal());
        tag.putInt("Repairs", getRepairs());
        tag.putInt("Kills", getKills());
        tag.putInt("Upgrade", getUpgradeLevel());
        tag.putInt("EmergencySaves", emergencySaves);
        tag.putBoolean("Ascended", isAscended());
        tag.putInt("AscendTicks", ascendTicks);
        tag.putInt("HomeX", home.getX());
        tag.putInt("HomeY", home.getY());
        tag.putInt("HomeZ", home.getZ());
        for (int i = 0; i < 4; i++) {
            tag.put("Armor" + i, armor.getItem(i).save(new CompoundTag()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setOrder(Order.values()[Math.max(0, Math.min(Order.values().length - 1, tag.getInt("Order")))]);
        this.entityData.set(DATA_REPAIRS, tag.getInt("Repairs"));
        this.entityData.set(DATA_KILLS, tag.getInt("Kills"));
        this.entityData.set(DATA_UPGRADE, tag.getInt("Upgrade"));
        emergencySaves = tag.getInt("EmergencySaves");
        this.entityData.set(DATA_ASCENDED, tag.getBoolean("Ascended"));
        ascendTicks = tag.getInt("AscendTicks");
        home = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        for (int i = 0; i < 4; i++) {
            armor.setItem(i, ItemStack.of(tag.getCompound("Armor" + i)));
        }
        recalculateStats();
    }

    // ------------------------------------------------------------------ state

    public Order getOrder() {
        return Order.values()[Math.max(0, Math.min(Order.values().length - 1, this.entityData.get(DATA_ORDER)))];
    }

    public void setOrder(Order order) {
        this.entityData.set(DATA_ORDER, order.ordinal());
        this.setOrderedToSit(order == Order.STAY);
    }

    public int getRepairs() { return this.entityData.get(DATA_REPAIRS); }
    public int getKills() { return this.entityData.get(DATA_KILLS); }
    public int getUpgradeLevel() { return this.entityData.get(DATA_UPGRADE); }
    public boolean isAscended() { return this.entityData.get(DATA_ASCENDED); }
    public boolean isEmergency() { return this.entityData.get(DATA_EMERGENCY); }
    public boolean isLastStand() { return this.entityData.get(DATA_LAST_STAND); }
    public SimpleContainer getArmorInventory() { return armor; }
    public BlockPos getHome() { return home; }
    public int getEmergencySaves() { return emergencySaves; }
    public int getAscendTicks() { return ascendTicks; }

    public void setHome(BlockPos pos) { this.home = pos.immutable(); }

    public void addKill() {
        this.entityData.set(DATA_KILLS, getKills() + 1);
    }

    public int getArmorBonus() {
        int bonus = 0;
        for (int i = 0; i < 4; i++) {
            ItemStack stack = armor.getItem(i);
            if (stack.getItem() instanceof ArmorItem item) {
                bonus += item.getDefense();
            }
        }
        return bonus;
    }

    /** Iron mendings make him weaker by a genuinely tiny amount, forever. */
    public float getFrailty() {
        return getRepairs() * 0.002F;
    }

    public void recalculateStats() {
        double max = BASE_MAX_HEALTH + getUpgradeLevel() * 40.0D - getRepairs() * 0.5D;
        if (isAscended()) {
            max = Math.min(max, 160.0D);
        }
        max = Math.max(100.0D, max);
        AttributeInstance hp = getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) {
            hp.setBaseValue(max);
            if (getHealth() > max) {
                setHealth((float) max);
            }
        }
        double damage = 18.0D + getUpgradeLevel() * 3.0D + getArmorBonus() * 0.5D + (isAscended() ? 32.0D : 0.0D);
        AttributeInstance attack = getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            attack.setBaseValue(damage);
        }
        AttributeInstance defense = getAttribute(Attributes.ARMOR);
        if (defense != null) {
            defense.setBaseValue(8.0D + getArmorBonus() * 0.5D + getUpgradeLevel() * 2.0D);
        }
        // Normal iron golem speed is never changed, not even for the final charge.
        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(NORMAL_SPEED);
        }
    }

    // ------------------------------------------------------------------ interaction

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!isOwnedBy(player)) {
            if (!level().isClientSide) {
                player.sendSystemMessage(Component.literal("\u0E27\u0E35\u0E23\u0E1A\u0E38\u0E23\u0E38\u0E29\u0E23\u0E31\u0E1A\u0E43\u0E0A\u0E49\u0E40\u0E08\u0E49\u0E32\u0E02\u0E2D\u0E07\u0E40\u0E02\u0E32\u0E40\u0E17\u0E48\u0E32\u0E19\u0E31\u0E49\u0E19"));
            }
            return InteractionResult.PASS;
        }
        if (held.is(Items.IRON_INGOT) && !isAscended()) {
            if (!level().isClientSide) {
                repairWithIron(player);
            }
            return InteractionResult.SUCCESS;
        }
        if (held.getItem() instanceof ArmorItem) {
            if (!level().isClientSide) {
                equipArmor(player, held);
            }
            return InteractionResult.SUCCESS;
        }
        if (held.is(ModRegistry.HERO_SIGIL.get()) || held.isEmpty()) {
            openMenu(player);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public void openMenu(Player player) {
        if (level().isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        NetworkHooks.openScreen(serverPlayer,
                new SimpleMenuProvider((id, inv, p) -> new HeroGolemMenu(id, inv, this.getId()),
                        Component.translatable("gui.herogolem.title")),
                buf -> buf.writeInt(this.getId()));
    }

    public void equipArmor(Player player, ItemStack stack) {
        EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(stack);
        int index = switch (slot) {
            case HEAD -> 3;
            case CHEST -> 2;
            case LEGS -> 1;
            case FEET -> 0;
            default -> -1;
        };
        if (index < 0) {
            return;
        }
        ItemStack old = armor.getItem(index);
        armor.setItem(index, stack.copyWithCount(1));
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        if (!old.isEmpty() && !player.getInventory().add(old)) {
            player.drop(old, false);
        }
        setItemSlot(slot, armor.getItem(index).copy());
        recalculateStats();
    }

    public boolean repairWithIron(Player player) {
        if (isAscended() || isLastStand()) {
            return false;
        }
        if (getHealth() >= getMaxHealth()) {
            return false;
        }
        if (!ModUtil.consumeItem(player, Items.IRON_INGOT, 1)) {
            return false;
        }
        this.entityData.set(DATA_REPAIRS, getRepairs() + 1);
        recalculateStats();
        setHealth(Math.min(getMaxHealth(), getHealth() + 100.0F));
        sendToOwner(Component.translatable("message.herogolem.repair"));
        return true;
    }

    // ------------------------------------------------------------------ upgrades

    public static final class UpgradeRequirement {
        public final int kills;
        public final int xpLevel;
        public final int saves;
        public final net.minecraft.world.level.ItemLike[] items;
        public final int[] counts;

        public UpgradeRequirement(int kills, int xpLevel, int saves, net.minecraft.world.level.ItemLike[] items, int[] counts) {
            this.kills = kills;
            this.xpLevel = xpLevel;
            this.saves = saves;
            this.items = items;
            this.counts = counts;
        }
    }

    private static final UpgradeRequirement[] UPGRADES = {
            new UpgradeRequirement(20, 10, 0, new net.minecraft.world.level.ItemLike[]{Items.IRON_INGOT, Items.GOLD_INGOT}, new int[]{32, 4}),
            new UpgradeRequirement(60, 20, 0, new net.minecraft.world.level.ItemLike[]{Items.GOLD_INGOT, Items.DIAMOND}, new int[]{16, 4}),
            new UpgradeRequirement(120, 30, 1, new net.minecraft.world.level.ItemLike[]{Items.DIAMOND, Items.EMERALD}, new int[]{8, 8}),
            new UpgradeRequirement(200, 40, 2, new net.minecraft.world.level.ItemLike[]{Items.NETHERITE_INGOT, Items.DIAMOND}, new int[]{1, 16}),
            new UpgradeRequirement(300, 50, 3, new net.minecraft.world.level.ItemLike[]{Items.NETHERITE_INGOT, Items.NETHER_STAR, Items.EMERALD}, new int[]{3, 1, 16})
    };

    @Nullable
    public UpgradeRequirement nextRequirement() {
        int level = getUpgradeLevel();
        return level < UPGRADES.length ? UPGRADES[level] : null;
    }

    public boolean tryUpgrade(Player player) {
        UpgradeRequirement req = nextRequirement();
        if (req == null || isAscended() || getKills() < req.kills || player.experienceLevel < req.xpLevel || emergencySaves < req.saves) {
            return false;
        }
        for (int i = 0; i < req.items.length; i++) {
            if (ModUtil.countItem(player, req.items[i]) < req.counts[i]) {
                return false;
            }
        }
        for (int i = 0; i < req.items.length; i++) {
            ModUtil.consumeItem(player, req.items[i], req.counts[i]);
        }
        this.entityData.set(DATA_UPGRADE, getUpgradeLevel() + 1);
        recalculateStats();
        setHealth(Math.min(getMaxHealth(), getHealth() + 60.0F));
        sendToOwner(Component.translatable("message.herogolem.upgrade"));
        return true;
    }

    // ------------------------------------------------------------------ combat / story

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float armorSoak = Math.min(0.55F, getArmorBonus() * 0.012F + getUpgradeLevel() * 0.03F);
        return super.hurt(source, amount * (1.0F + getFrailty()) * (1.0F - armorSoak));
    }

    /** Whatever the cause, if the owner is about to die the knight overrides EVERY order. */
    public void triggerEmergency(Player owner) {
        if (level().isClientSide || !isAlive() || isAscended() && isLastStand()) {
            return;
        }
        if (tickCount - lastEmergencyTick < 200) {
            return;
        }
        lastEmergencyTick = tickCount;
        if (!isEmergency()) {
            orderBeforeEmergency = getOrder();
            emergencySaves++;
        }
        this.entityData.set(DATA_EMERGENCY, true);
        setOrder(Order.GUARD_OWNER);
        setOrderedToSit(false);
        if (owner.level() == this.level()) {
            this.teleportTo(owner.getX() + 1.0D, owner.getY(), owner.getZ() + 1.0D);
            LivingEntity threat = owner.getLastHurtByMob();
            if (threat == null || !threat.isAlive()) {
                List<Monster> nearby = level().getEntitiesOfClass(Monster.class, new AABB(owner.blockPosition()).inflate(16.0D));
                if (!nearby.isEmpty()) {
                    threat = nearby.get(0);
                }
            }
            if (threat != null) {
                setTarget(threat);
            }
        }
        sendToOwner(Component.translatable("message.herogolem.emergency"));
    }

    public void ascend() {
        if (isAscended()) {
            return;
        }
        this.entityData.set(DATA_ASCENDED, true);
        this.entityData.set(DATA_LAST_STAND, false);
        ascendTicks = ASCEND_TICKS;
        setHealth(Math.min(getHealth(), 120.0F));
        recalculateStats();
        setItemSlot(EquipmentSlot.MAINHAND, ModRegistry.createAscendedBlade());
        setItemSlot(EquipmentSlot.OFFHAND, ModRegistry.createAscendedBlade());
        level().playSound(null, blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 0.6F);
        sendToOwner(Component.translatable("message.herogolem.ascend"));
    }

    private void startLastStand() {
        this.entityData.set(DATA_LAST_STAND, true);
        lastStandTicks = 90;
        ItemStack blade = getMainHandItem().copy();
        if (blade.isEmpty()) {
            blade = ModRegistry.createWarriorSword();
        }
        setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        LivingEntity owner = getOwner();
        double tx = owner != null ? owner.getX() : getX();
        double ty = owner != null ? owner.getY() + 0.5D : getY();
        double tz = owner != null ? owner.getZ() : getZ();
        ItemEntity thrown = new ItemEntity(level(), getX(), getY() + 1.5D, getZ(), blade);
        thrown.setDeltaMovement((tx - getX()) * 0.08D, 0.25D, (tz - getZ()) * 0.08D);
        thrown.setPickUpDelay(0);
        thrown.setUnlimitedLifetime();
        level().addFreshEntity(thrown);
        level().playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_DAMAGE, SoundSource.HOSTILE, 3.0F, 0.5F);
        sendToOwner(Component.translatable("message.herogolem.last_stand"));
    }

    private void detonate() {
        LivingEntity target = getTarget();
        if (target != null && target.isAlive() && target.distanceTo(this) < 24.0D) {
            this.teleportTo(target.getX(), target.getY(), target.getZ());
        }
        // Normal golem speed was kept; the charge is just a relentless path, not a speed buff.
        level().explode(this, getX(), getY(), getZ(), 6.0F, false, Level.ExplosionInteraction.MOB);
        this.kill();
    }

    private void finishAscension() {
        if (!level().isClientSide) {
            level().explode(this, getX(), getY(), getZ(), 3.5F, false, Level.ExplosionInteraction.MOB);
        }
        this.kill();
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide) {
            HeroGolemTracker.unregister(this);
            ItemStack drop = isAscended() ? ModRegistry.createHeroFlower() : ModRegistry.createCore();
            ItemEntity item = new ItemEntity(level(), getX(), getY() + 0.5D, getZ(), drop);
            item.setPickUpDelay(10);
            item.setUnlimitedLifetime();
            item.setGlowingTag(true);
            level().addFreshEntity(item);
            if (isAscended()) {
                sendToOwner(Component.translatable("message.herogolem.final_words"));
            }
        }
        super.die(source);
    }

    public void sendToOwner(Component message) {
        LivingEntity owner = getOwner();
        if (owner instanceof Player player) {
            player.sendSystemMessage(message);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (!trackerRegistered) {
            HeroGolemTracker.register(this);
            trackerRegistered = true;
        }
        if (isLastStand()) {
            lastStandTicks--;
            if (lastStandTicks <= 0) {
                detonate();
            }
            return;
        }
        if (isAscended()) {
            ascendTicks--;
            if (ascendTicks <= 0) {
                finishAscension();
            }
            return;
        }
        if (isAlive() && getHealth() > 0.0F && getHealth() <= LAST_STAND_HEALTH) {
            startLastStand();
        }
        if (isEmergency() && tickCount % 20 == 0) {
            LivingEntity owner = getOwner();
            if (owner == null || !owner.isAlive() || owner.getHealth() > 10.0F || tickCount - lastEmergencyTick > 400) {
                this.entityData.set(DATA_EMERGENCY, false);
                setOrder(orderBeforeEmergency);
            }
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
