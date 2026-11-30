package mod.emt.hyxcate.celestialevent.solar.event;

import mod.emt.hyxcate.capability.CapabilityCelestialEvent;
import mod.emt.hyxcate.celestialevent.solar.SolarEventRedGiant;
import mod.emt.hyxcate.config.HyxcateData;
import mod.emt.hyxcate.config.HyxcateSolarEventsConfig;
import mod.emt.hyxcate.util.HyxcateDamageSource;
import mod.emt.hyxcate.util.helpers.ConfigHelper;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class RedGiantEvent {
    @SubscribeEvent
    public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        EntityLivingBase entity = event.getEntityLiving();
        CapabilityCelestialEvent Hyxcate = CapabilityCelestialEvent.get(entity.world);
        if (Hyxcate == null || !(entity instanceof IMob || entity instanceof EntityMob)) return;
        if (event.getSpawner() == null) {
            ResourceLocation name = EntityList.getKey(entity);
            if (Hyxcate.currentSolarEvent instanceof SolarEventRedGiant) {
                if (!HyxcateData.EXCLUSIVE_SPAWNS_RED_GIANT.isEmpty() && !HyxcateData.EXCLUSIVE_SPAWNS_RED_GIANT.contains(name)) {
                    event.setResult(Event.Result.DENY);
                }
            }
        }
    }

    @SubscribeEvent
    public void onSpawn(LivingSpawnEvent.SpecialSpawn event) {
        EntityLivingBase entity = event.getEntityLiving();
        CapabilityCelestialEvent Hyxcate = CapabilityCelestialEvent.get(entity.world);
        if (Hyxcate == null) return;

        if (Hyxcate.currentSolarEvent instanceof SolarEventRedGiant) {
            if (HyxcateSolarEventsConfig.RED_GIANT.spawnsExtraChance > 0 && entity.world.rand.nextInt(HyxcateSolarEventsConfig.RED_GIANT.spawnsExtraChance) == 0) {
                ConfigHelper.handleExtraSpawn(entity, "red_giant_spawn", HyxcateData.EXTRA_SPAWNS_RED_GIANT);
            }
            event.setCanceled(ConfigHelper.handleReplacementSpawn(entity, "red_giant_spawn", HyxcateData.REPLACEMENT_SPAWNS_RED_GIANT));

            // TODO: Seems silly and rushed for the event, needs a redo
            // Increase health by 50%
            IAttributeInstance maxHealthAttribute = entity.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
            double newMaxHealth = maxHealthAttribute.getBaseValue() * 1.5;
            maxHealthAttribute.setBaseValue(newMaxHealth);
            entity.setHealth((float) newMaxHealth);
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();

        if (entity.world.isRemote || entity.isDead || !HyxcateSolarEventsConfig.RED_GIANT.hardcoreExposure) {
            return;
        }

        CapabilityCelestialEvent celestialEvent = CapabilityCelestialEvent.get(entity.world);
        if (celestialEvent == null || !(celestialEvent.currentSolarEvent instanceof SolarEventRedGiant)) {
            return;
        }

        BlockPos eyePos = new BlockPos(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ);
        if (entity.world.canSeeSky(eyePos)) {
            if (entity.getRNG().nextInt(HyxcateSolarEventsConfig.RED_GIANT.hardcoreExposureChance) == 0) {
                entity.attackEntityFrom(HyxcateDamageSource.RED_GIANT, (float) HyxcateSolarEventsConfig.RED_GIANT.hardcoreExposureDamage);
                entity.hurtResistantTime = HyxcateSolarEventsConfig.RED_GIANT.hardcoreExposureInvincibilityFrames;
                entity.hurtTime = HyxcateSolarEventsConfig.RED_GIANT.hardcoreExposureInvincibilityFrames;
            }
        }
    }
}
