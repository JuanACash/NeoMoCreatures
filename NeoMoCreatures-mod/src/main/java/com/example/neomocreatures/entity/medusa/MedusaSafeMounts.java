package com.example.neomocreatures.entity.medusa;

import com.example.neomocreatures.breeding.MoCHorseGenetics.Species;
import com.example.neomocreatures.entity.horse.MoCHorseEntity;

import net.minecraft.world.entity.Entity;

/** Mounts that keep their rider safe from Medusa: she ignores the rider and her gaze does not work on them. */
public final class MedusaSafeMounts {

    private MedusaSafeMounts() {
    }

    public static boolean isRidingSafeMount(Entity rider) {
        return rider.getVehicle() instanceof MoCHorseEntity horse && isSafeSpecies(horse.getSpecies());
    }

    private static boolean isSafeSpecies(Species species) {
        return species == Species.PEGASUS || species == Species.DARK_PEGASUS;
    }
}