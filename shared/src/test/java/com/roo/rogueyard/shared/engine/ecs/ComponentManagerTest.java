package com.roo.rogueyard.shared.engine.ecs;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ComponentManagerTest {
    @BeforeAll
    static void beforeAll() {
        var componentManager = ComponentManager.getInstance();
        componentManager.registerComponent(TestComponentBasic.class);
        componentManager.registerComponent(TestComponentDependent.class);
    }

    @BeforeEach
    void beforeEach() {
        EntityManager.getInstance().clearEntities();
    }

    @Test
    void testAddSameComponent() {
        var entity = EntityManager.getInstance().createEntity();
        entity.addComponent(new TestComponentBasic());

        // Adding another component of the same type is an error.
        assertThrows(RuntimeException.class,
                () -> entity.addComponent(new TestComponentBasic()));
    }

    @Test
    void testAddComponentMissingRequirements() {
        var entity = EntityManager.getInstance().createEntity();

        // Adding a TestComponentDependent without its required
        // TestComponentBasic is an error.
        assertThrows(RuntimeException.class,
                () -> entity.addComponent(new TestComponentDependent()));
    }

    @Test
    void testRemoveRequiredComponent() {
        var entity = EntityManager.getInstance().createEntity();
        entity.addComponent(new TestComponentBasic());
        entity.addComponent(new TestComponentDependent());

        // Removing TestComponentBasic before TestComponentDependent which
        // requires it is an error.
        assertThrows(RuntimeException.class,
                () -> entity.removeComponent(TestComponentBasic.class));
    }

    @AfterAll
    static void afterAll() {
        ComponentManager.getInstance().reset();
        EntityManager.getInstance().reset();
        SystemManager.getInstance().reset();
        ECSManager.getInstance().reset();
    }

    private class TestComponentBasic implements Component {
    }

    private class TestComponentDependent implements ComponentWithRequirements {
        @Override
        public List<Class<? extends Component>> requiredComponents() {
            return new RequiredComponentsBuilder()
                    .add(TestComponentBasic.class)
                    .build();
        }
    }
}
