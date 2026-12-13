package com.taitl.existential.helper;

import com.taitl.ex.common.helper.collections.*;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ListMapTest
{
    @Test
    @DisplayName("Adding, replacing and removing values maintains key counts")
    void maintainsKeys()
    {
        ListMap<String, String> map = new ListMap<>();
        assertTrue(map.isEmpty());
        assertNull(map.get("missing"));
        assertNull(map.remove("missing"));
        assertNull(map.removeValue("missing", "cat"));
        assertNull(map.removeMatching("missing", x -> true));
        map.add("park", "cat");
        map.add("park", "dog");
        map.add("garden", "cat");
        assertEquals(2, map.size());
        assertNull(map.removeValue("park", "bird"));
        assertEquals("cat", map.removeValue("park", "cat"));
        assertEquals(List.of("dog"), map.get("park"));
        assertNull(map.removeMatching("park", x -> x.equals("bird")));
        assertEquals(List.of("dog"), map.removeMatching("park", x -> x.equals("dog")));
        assertFalse(map.containsKey("park"));
        assertEquals(List.of("cat"), map.put("garden", List.of("bird", "bird")));
        assertTrue(map.containsValue(List.of("bird", "bird")));
        assertEquals(List.of("bird", "bird"), map.put("garden", List.of()));
        assertTrue(map.isEmpty());
    }

    @Test
    @DisplayName("Views and returned lists prevent callers from changing the map")
    void protectsViews()
    {
        ListMap<String, String> map = new ListMap<>(LinkedHashMap::new, ArrayList::new);
        map.putAll(Map.of("park", List.of("cat"), "garden", List.of("dog")));
        assertThrows(UnsupportedOperationException.class, () -> map.get("park").add("bird"));
        assertThrows(UnsupportedOperationException.class, () -> map.keySet().clear());
        assertThrows(UnsupportedOperationException.class, () -> map.values().iterator().next().clear());
        assertThrows(UnsupportedOperationException.class, () -> map.entrySet().iterator().next().setValue(List.of()));
        assertEquals(2, map.size());
        assertEquals(List.of("cat"), map.remove("park"));
        map.clear();
        assertTrue(map.isEmpty());
    }
}
