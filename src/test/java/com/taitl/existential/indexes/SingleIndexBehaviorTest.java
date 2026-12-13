package com.taitl.existential.indexes;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class SingleIndexBehaviorTest
{
    static class Item
    {
        String key;

        Item(String key)
        {
            this.key = key;
        }
    }

    @Test
    @DisplayName("Reindexing checks the new key and moves only the indexed object")
    void reindex()
    {
        SingleIndex<String, Item> index = new SingleIndex<>(item -> item.key);
        Item cat = new Item("park");
        Item other = new Item("park");
        index.index(null, cat);
        assertTrue(index.contains(cat));
        assertFalse(index.contains(other));
        assertTrue(index.contains("park", item -> item == cat));
        assertFalse(index.contains("missing", item -> true));
        assertFalse(index.contains("park", item -> item == other));
        assertNull(index.removeMatching("missing", item -> true));
        assertNull(index.removeMatching("park", item -> false));
        cat.key = "garden";
        assertThrows(IllegalArgumentException.class, () -> index.reindex("park", "wrong", cat));
        index.reindex("missing", "garden", cat);
        assertSame(cat, index.get("park"));
        assertNull(index.get("garden"));
        index.reindex("park", cat);
        assertNull(index.get("park"));
        assertSame(cat, index.get("garden"));
        index.index(cat, null);
        assertTrue(index.isEmpty());
    }

    @Test
    @DisplayName("Index map views cannot mutate its contents")
    void views()
    {
        SingleIndex<String, Item> index = new SingleIndex<>(item -> item.key);
        Item cat = new Item("park");
        Item dog = new Item("garden");
        index.putAll(Map.of("park", cat, "garden", dog));
        assertEquals(2, index.size());
        assertTrue(index.containsValue(cat));
        assertThrows(UnsupportedOperationException.class, () -> index.keySet().clear());
        assertThrows(UnsupportedOperationException.class, () -> index.values().clear());
        assertThrows(UnsupportedOperationException.class, () -> index.entrySet().iterator().next().setValue(dog));
        assertSame(cat, index.remove("park"));
        assertSame(dog, index.removeMatching("garden", item -> true));
        index.add(cat);
        index.clear();
        assertTrue(index.isEmpty());
    }
}
