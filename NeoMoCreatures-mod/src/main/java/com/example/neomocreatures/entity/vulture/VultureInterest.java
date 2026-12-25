package com.example.neomocreatures.entity.vulture;

import java.util.Optional;

import net.minecraft.world.phys.Vec3;

/** Something a vulture wants to circle over. */
@FunctionalInterface
interface VultureInterest {

    Optional<Vec3> locate(MoCVultureEntity vulture);
}