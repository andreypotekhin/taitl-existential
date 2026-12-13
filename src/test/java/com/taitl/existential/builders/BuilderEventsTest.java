package com.taitl.existential.builders;

import com.taitl.existential.*;
import com.taitl.existential.constraints.*;
import com.taitl.existential.handlers.*;
import com.taitl.existential.handlers.access_handlers.*;
import com.taitl.existential.handlers.combined_event_handlers.*;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.function.*;
import static org.junit.jupiter.api.Assertions.*;

class BuilderEventsTest
{
    @Test
    @DisplayName("Intent builder preserves event order and conditions")
    void intents()
    {
        Existential ex = new Existential();
        IntentBuilder<String> b = new ConfigBuilder(ex).context("/events").intent(String.class);
        Predicate<String> condition = v -> v.startsWith("a");
        b.on(condition, "on")
                .create(condition, "create")
                .delete(condition, "delete")
                .read(condition, "read")
                .write(condition, "write")
                .update(condition, "update")
                .cu(condition, "cu")
                .cud(condition, "cud")
                .ud(condition, "ud")
                .rl(condition, "rl")
                .transit(condition, "transit")
                .port(condition, "port");
        Intent<String> rules = b.build();
        assertEquals(12, rules.list().size());
        assertInstanceOf(On.class, rules.list().get(0));
        assertInstanceOf(OnCreate.class, rules.list().get(1));
        assertInstanceOf(OnDelete.class, rules.list().get(2));
        assertInstanceOf(OnRead.class, rules.list().get(3));
        assertInstanceOf(OnWrite.class, rules.list().get(4));
        assertInstanceOf(OnUpdate.class, rules.list().get(5));
        assertInstanceOf(OnCU.class, rules.list().get(6));
        assertInstanceOf(OnCUD.class, rules.list().get(7));
        assertInstanceOf(OnUD.class, rules.list().get(8));
        On<String> on = (On<String>) rules.list().get(0);
        assertEquals("on", on.description());
        assertTrue(on.condition.test("alpha"));
        assertFalse(on.condition.test("beta"));
        ex.close();
    }

    @Test
    @DisplayName("Effect builder keeps callbacks and descriptions with event handlers")
    void effects()
    {
        Existential ex = new Existential();
        EffectBuilder<String> b = new ConfigBuilder(ex).context("/events").effect(String.class);
        List<String> called = new ArrayList<>();
        Predicate<String> condition = v -> v.startsWith("a");
        Consumer<String> action = called::add;
        b.create(condition, action, "create")
                .delete(condition, action, "delete")
                .read(condition, action, "read")
                .write(condition, action, "write")
                .update(condition, action, "update")
                .cu(condition, action, "cu")
                .cud(condition, action, "cud")
                .ud(condition, action, "ud")
                .rl(condition, action, "rl");
        Effect<String> rules = b.build();
        assertEquals(9, rules.list().size());
        assertInstanceOf(OnCreate.class, rules.list().get(0));
        assertInstanceOf(OnDelete.class, rules.list().get(1));
        assertInstanceOf(OnRead.class, rules.list().get(2));
        assertInstanceOf(OnWrite.class, rules.list().get(3));
        assertInstanceOf(OnUpdate.class, rules.list().get(4));
        assertInstanceOf(OnCU.class, rules.list().get(5));
        assertInstanceOf(OnCUD.class, rules.list().get(6));
        assertInstanceOf(OnUD.class, rules.list().get(7));
        OnCreate<String> handler = (OnCreate<String>) rules.list().get(0);
        assertEquals("create", handler.description());
        assertTrue(handler.condition.test("alpha"));
        assertFalse(handler.condition.test("beta"));
        handler.action.accept("alpha");
        assertEquals(List.of("alpha"), called);
        ex.close();
    }
}
