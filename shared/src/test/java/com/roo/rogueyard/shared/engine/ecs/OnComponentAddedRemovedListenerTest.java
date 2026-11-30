package com.roo.rogueyard.shared.engine.ecs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OnComponentAddedRemovedListenerTest {
    private static TestSystem testSystem;

    @BeforeAll
    static void beforeAll() {
        ComponentManager.getInstance().registerComponent(TestComponent.class);

        testSystem = new TestSystem();
    }

    @BeforeEach
    void beforeEach() {
        EntityManager.getInstance().clearEntities();

        testSystem.reset();
    }

    @Test
    void testOnComponentAdded() {
        var entity = EntityManager.getInstance().createEntity();

        // Before the update the event should not have been recieved.
        assertEquals(0, testSystem.added());

        // Adding the component leads to the event being sent.
        entity.addComponent(new TestComponent());

        // After an update the event must have been recieved by the listener.
        assertEquals(1, testSystem.added());
    }

    @Test
    void testOnComponentRemoved() {
        var entity = EntityManager.getInstance().createEntity();
        entity.addComponent(new TestComponent());

        // Before the update the event should not have been recieved.
        assertEquals(0, testSystem.removed());

        // Removing the component leads to the event being sent.
        entity.removeComponent(TestComponent.class);

        // After an update the event must have been recieved by the listener.
        assertEquals(1, testSystem.removed());
    }

    @AfterAll
    static void afterAll() {
        ComponentManager.getInstance().reset();
        EntityManager.getInstance().reset();
        SystemManager.getInstance().reset();
        ECSManager.getInstance().reset();
    }

    private class TestComponent implements Component {
    }

    private static class TestSystem extends ECSSystemSingle<TestComponent>
            implements ComponentAddedListener, ComponentRemovedListener {
        private int added;
        private int removed;

        public TestSystem() {
            super(TestComponent.class);

            ComponentManager.getInstance().addComponentAddedListener(this);
            ComponentManager.getInstance().addComponentRemovedListener(this);
        }

        public int added() {
            return added;
        }

        public int removed() {
            return removed;
        }

        public void reset() {
            added = 0;
            removed = 0;
        }

        @Override
        protected void updateSingle(Entity entity, TestComponent visualComponent) {
        }

        @Override
        public void onComponentAdded(Entity entity, Class<?> componentType, Object component) {
            if (componentType == TestComponent.class) {
                added += 1;
            }
        }

        @Override
        public void onComponentRemoved(Entity entity, Class<?> componentType, Object component) {
            if (componentType == TestComponent.class) {
                removed += 1;
            }
        }
    }
}
