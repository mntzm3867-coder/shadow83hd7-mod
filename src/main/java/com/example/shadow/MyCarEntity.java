package com.example.shadow;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MyCarEntity extends PathfinderMob {

	public static EntityType<MyCarEntity> TYPE;
	private static final double TOP_SPEED = 0.50D;

	public MyCarEntity(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 40.0D)
			.add(Attributes.MOVEMENT_SPEED, 0.25D)
			.add(Attributes.FOLLOW_RANGE, 8.0D);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
	}

	@Override
	public LivingEntity getControllingPassenger() {
		return (this.getFirstPassenger() instanceof Player player) ? player : super.getControllingPassenger();
	}

	@Override
	protected void tickRidden(Player player, Vec3 vec) {
		super.tickRidden(player, vec);
		this.setRot(player.getYRot(), player.getXRot());
	}

	@Override
	protected Vec3 getRiddenInput(Player player, Vec3 vec) {
		return new Vec3(player.xxa * 0.5D, 0.0D, player.zza >= 0.0D ? player.zza * 1.0D : player.zza * 0.6D);
	}

	@Override
	protected float getRiddenSpeed(Player player) {
		return (float) TOP_SPEED;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!this.level().isClientSide && !this.isVehicle() && !this.isBaby()) {
			return player.startRiding(this) ? InteractionResult.SUCCESS : InteractionResult.PASS;
		}
		return super.mobInteract(player, hand);
	}
}
