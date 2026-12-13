package com.taitl.ex.logic.evaluation.events.split_events.maps;

import com.taitl.existential.events.*;
import com.taitl.existential.events.combined_events.*;
import com.taitl.existential.events.types.*;
import com.taitl.existential.exceptions.*;
import com.taitl.existential.keys.*;
import com.taitl.existential.transactions.*;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ToMemoBehaviorTest
{
    static class Item
    {
    }

    Item before = new Item();
    Item after = new Item();
    TypeKey<Item> type = new TypeKey<>(Item.class);
    Tr tr = mock(Tr.class);
    ToMemo mapper = new ToMemo();

    RuntimeKey<Item> key(Event<Item> event)
    {
        return new RuntimeKey<>(event, type, after);
    }

    @Test
    @DisplayName("Update-like events require a before state for transition handlers")
    void transitions()
    {
        for (Event<Item> event : List.of(new Update<>(after), new CU<>(after), new UD<>(after), new CUD<>(after)))
        {
            RuntimeKey<Item> key = key(event);
            assertTrue(mapper.memoSensitive(key));
            assertNull(mapper.forSplit(new Transit<>(before, after), key, tr));
            assertThrows(MemoException.class, () -> mapper.forExecution(key, true, tr));
            when(tr.hasMemo(after, type)).thenReturn(true);
            when(tr.beforeState(after, type)).thenReturn(before);
            Transit<Item> result = (Transit<Item>) mapper.forExecution(key, true, tr);
            assertSame(before, result.t0);
            assertSame(after, result.t1);
            assertInstanceOf(Transit.class, mapper.forSplit(new Transit<>(before, after), key, tr));
            when(tr.hasMemo(after, type)).thenReturn(false);
            when(tr.beforeState(after, type)).thenReturn(null);
        }
    }

    @Test
    @DisplayName("Create and delete events map to a port with the correct missing endpoint")
    void ports()
    {
        RuntimeKey<Item> create = key(new Create<>(after));
        assertFalse(mapper.memoSensitive(create));
        Port<Item> added = (Port<Item>) mapper.forExecution(create, true, tr);
        assertNull(added.t0);
        assertSame(after, added.t1);
        RuntimeKey<Item> delete = key(new Delete<>(after));
        assertTrue(mapper.memoSensitive(delete));
        assertNull(mapper.forSplit(new Port<>(before, null), delete, tr));
        assertThrows(MemoException.class, () -> mapper.forExecution(delete, true, tr));
        when(tr.hasMemo(after, type)).thenReturn(true);
        when(tr.beforeState(after, type)).thenReturn(before);
        Port<Item> removed = (Port<Item>) mapper.forExecution(delete, true, tr);
        assertSame(before, removed.t0);
        assertNull(removed.t1);
        assertInstanceOf(Port.class, mapper.forSplit(new Port<>(before, null), delete, tr));
        assertSame(delete.event(), mapper.forExecution(delete, false, tr));
        assertSame(delete.event(), mapper.forSplit(delete.event(), delete, tr));
    }

    @Test
    @DisplayName("Already paired events keep their values through splitting")
    void pairedEvents()
    {
        Transit<Item> transition = new Transit<>(before, after);
        Port<Item> port = new Port<>(before, after);
        assertSame(transition, mapper.forExecution(key(transition), true, tr));
        assertSame(port, mapper.forExecution(key(port), true, tr));
        assertInstanceOf(Port.class, mapper.forSplit(port, key(transition), tr));
        assertInstanceOf(Transit.class, mapper.forSplit(transition, key(port), tr));
        assertNull(mapper.forSplit(transition, key(new Port<>(null, after)), tr));
    }
}
