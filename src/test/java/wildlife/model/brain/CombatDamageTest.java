package wildlife.model.brain;

import org.junit.jupiter.api.Test;
import wildlife.model.environment.Environment;
import wildlife.model.environment.component.OrganismRegistry;
import wildlife.model.environment.component.ResourceManager;
import wildlife.model.environment.component.TerrainComponent;
import wildlife.model.environment.component.TimeComponent;
import wildlife.model.environment.enums.TerrainType;
import wildlife.model.organism.animal.canivores.Wolf;
import wildlife.model.organism.animal.hebivores.Rabbit;
import wildlife.model.organism.component.AdaptabilityComponent;
import wildlife.model.organism.component.GrowthComponent;
import wildlife.model.organism.component.SurvivalStatsComponent;
import wildlife.util.RegionBoundary;
import wildlife.util.ValueRange;
import wildlife.util.Vector2D;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CombatDamageTest {

    @Test
    void hunterAttackAppliesConfiguredDamageOnce() {
        TestEnvironment env = new TestEnvironment();
        Vector2D position = new Vector2D(8f, 8f);
        Wolf wolf = createWolf(env, position);
        Rabbit rabbit = createRabbit(env, position);
        env.addOrganism(wolf);
        env.addOrganism(rabbit);
        wolf.getStats().applyHungerThirstDecay(1000f, 0f);
        HunterStrategy strategy = new HunterStrategy(
                2f, 100f, 6f, 22f, 50f, 1, Rabbit.class);

        assertTrue(strategy.isApplicable(wolf, env));
        strategy.execute(wolf, env);

        assertEquals(78f, rabbit.getStats().getHp(), 0.001f);
    }

    @Test
    void scaredStrategyCounterattackAppliesCombatPowerOnce() {
        TestEnvironment env = new TestEnvironment();
        Vector2D position = new Vector2D(8f, 8f);
        Wolf wolf = createWolf(env, position);
        Rabbit rabbit = createRabbit(env, position);
        env.addOrganism(wolf);
        env.addOrganism(rabbit);
        rabbit.getStats().reduceHp(75f);
        ScaredStrategy strategy = new ScaredStrategy(
                1f, 20f, 1, 5f, 0.25f, 1f, Wolf.class);

        assertTrue(strategy.isApplicable(rabbit, env));
        strategy.execute(rabbit, env);

        assertEquals(99f, wolf.getStats().getHp(), 0.001f);
    }

    private static Wolf createWolf(Environment env, Vector2D position) {
        return new Wolf(
                "wolf-test", "Wolf", position, env,
                new GrowthComponent(100f, 15f, 0.2f, 0.7f, 100f),
                new SurvivalStatsComponent(100f, 30f, 0.1f, 0.08f),
                adaptability());
    }

    private static Rabbit createRabbit(Environment env, Vector2D position) {
        return new Rabbit(
                "rabbit-test", "Rabbit", position, env,
                new GrowthComponent(100f, 5f, 0.2f, 0.7f, 100f),
                new SurvivalStatsComponent(100f, 35f, 0.18f, 0.25f),
                adaptability());
    }

    private static AdaptabilityComponent adaptability() {
        return new AdaptabilityComponent(
                List.of(TerrainType.GRASSLAND),
                new ValueRange(15f, 35f),
                new ValueRange(0f, 45f),
                new ValueRange(-60f, -10f));
    }

    private static final class TestEnvironment extends Environment {
        private TestEnvironment() {
            super(
                    "test", "test", 25f, 25f, 1f,
                    new TimeComponent(),
                    terrain(),
                    new OrganismRegistry(),
                    new ResourceManager());
        }

        private static TerrainComponent terrain() {
            RegionBoundary boundary = new RegionBoundary(16f);
            boundary.addTile(new Vector2D(0f, 0f));
            return new TerrainComponent(boundary, TerrainType.GRASSLAND);
        }

        @Override
        protected void initialize() {}

        @Override
        protected void applySeasonEffect() {}

        @Override
        protected void applyWeatherEffect() {}
    }
}
