
package com.raishazahra.frontend.states;

import com.raishazahra.frontend.objects.GameObject;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.AlternatingRingShot;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.RingShot;
import com.raishazahra.frontend.objects.patterns.shootingStrategy.SpreadShot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class RumiaAttacks {

    private RumiaAttacks() {
    }

    // Non-Spell 1 attacks
    public static List<Supplier<Attack>> nonSpell1(GameObject player) {

        List<Supplier<Attack>> attacks = new ArrayList<>();

        attacks.add(() -> new Attack("Crimson Spread")
            .at(0f, new SpreadShot(180f, 5, 55f, 10))
            .at(1f, new SpreadShot(180f, 5, 55f, 10))
            .thenRest(2f));

        attacks.add(() -> new Attack("Red Ring")
            .at(0f, new RingShot(150f, 16, 10))
            .at(1f, new RingShot(150f, 16, 10))
            .thenRest(2f));

        attacks.add(() -> new Attack("Alternating Danmaku")
            .at(0f, new AlternatingRingShot(130f, 12, 10, 2, 25f))
            .at(1.2f, new AlternatingRingShot(130f, 12, 10, 2, 25f))
            .thenRest(2.5f));

        attacks.add(() -> new Attack("Rapid Spread")
            .at(0f, new SpreadShot(220f, 7, 75f, 10))
            .at(0.7f, new SpreadShot(220f, 7, 75f, 10))
            .thenRest(2f));

        return attacks;
    }

    // Spell Card: Night Bird Wings
    public static Attack nightBirdWings(GameObject player) {

        return new Attack("Night Bird Wings")
            .at(0f, new RingShot(150f, 12, 10))
            .at(0.8f, new AlternatingRingShot(130f, 16, 10, 2, 25f))
            .at(1.6f, new RingShot(170f, 16, 10))
            .at(2.4f, new AlternatingRingShot(150f, 20, 10, 2, 30f))
            .thenRest(3f);
    }
}
