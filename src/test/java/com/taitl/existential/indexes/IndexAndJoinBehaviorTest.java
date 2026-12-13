package com.taitl.existential.indexes;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class IndexAndJoinBehaviorTest
{
    static class Person
    {
        String key;

        Person(String key)
        {
            this.key = key;
        }
    }

    static class Task
    {
        String key;

        Task(String key)
        {
            this.key = key;
        }
    }

    @Test
    @DisplayName("A multi-index preserves other values through reindexing and removal")
    void multiIndex()
    {
        MultiIndex<String, Person> index = new MultiIndex<>(p -> p.key);
        Person alice = new Person("A"), bob = new Person("A"), cara = new Person("B");
        index.addAll(List.of(alice, bob));
        index.index(null, cara);
        assertEquals(Set.of(alice, bob), index.get("A"));
        assertTrue(index.contains(alice));
        assertFalse(index.contains(new Person("C")));
        assertTrue(index.contains("A", values -> values.size() == 2));
        assertFalse(index.contains("C", values -> true));
        assertFalse(index.contains("A", values -> values.size() == 3));
        alice.key = "B";
        assertThrows(IllegalArgumentException.class, () -> index.reindex("A", "C", alice));
        index.reindex("A", alice);
        assertEquals(Set.of(bob), index.get("A"));
        assertEquals(Set.of(alice, cara), index.get("B"));
        assertEquals(Set.of(cara), index.remove("B", p -> p == cara));
        assertNull(index.remove("B", p -> false));
        index.index(bob, null);
        assertFalse(index.containsKey("A"));
        assertThrows(UnsupportedOperationException.class, () -> index.get("B").clear());
        assertTrue(index.containsValue(Set.of(alice)));
        assertEquals(Set.of("B"), index.keySet());
        assertEquals(1, index.values().size());
        assertEquals(1, index.entrySet().size());
        assertEquals(Set.of(alice), index.remove("B"));
        index.putAll(Map.of("B", Set.of(cara)));
        assertEquals(1, index.size());
        index.clear();
        assertTrue(index.isEmpty());
    }

    @Test
    @DisplayName("Single join replacement and removal preserve the opposite side")
    void singleJoin()
    {
        SingleJoin<Person, Task, String> join = new SingleJoin<>(p -> p.key, t -> t.key);
        Person alice = new Person("A"), bob = new Person("A");
        Task task = new Task("A"), other = new Task("A");
        join.indexLeft(null, alice);
        join.indexRight(null, task);
        assertSame(task, join.getRightByLeft(alice));
        assertNull(join.removeLeft("A", bob));
        assertNull(join.removeRight("A", other));
        assertSame(task, join.getRightByLeft(alice));
        join.indexLeft(alice, bob);
        assertNull(join.getRightByLeft(alice));
        assertSame(task, join.getRightByLeft(bob));
        join.indexRight(task, other);
        assertSame(other, join.getRightByLeft(bob));
        assertNull(join.get(task));
        assertNull(join.get(new Object()));
        assertFalse(join.containsLeft(new Object()));
        assertFalse(join.containsRight(new Object()));
        join.reindexLeft("missing", "A", alice);
        join.reindexRight("missing", "A", task);
        assertSame(bob, join.getLeft("A"));
        assertSame(other, join.getRight("A"));
        assertSame(bob, join.removeLeft(bob));
        assertTrue(join.left().isEmpty());
        assertSame(other, join.removeRight(other));
        join.clear();
        assertTrue(join.right().isEmpty());
    }

    @Test
    @DisplayName("Multi join maintains all associations as either side changes")
    void multiJoin()
    {
        MultiJoin<Person, Task, String> join = new MultiJoin<>(p -> p.key, t -> t.key);
        Person alice = new Person("A"), bob = new Person("A");
        Task task = new Task("A"), other = new Task("A");
        join.addAllLeft(List.of(alice, bob));
        join.addAllRight(List.of(task, other));
        assertEquals(Set.of(task, other), join.getRightByLeft(alice));
        assertEquals(Set.of(alice, bob), join.getLeftByRight(task));
        assertNull(join.removeLeft("B", alice));
        assertNull(join.removeRight("B", task));
        alice.key = "B";
        assertThrows(IllegalArgumentException.class, () -> join.reindexLeft("A", "C", alice));
        join.reindexLeft("A", "B", alice);
        assertNull(join.getRightByLeft(alice));
        task.key = "B";
        assertThrows(IllegalArgumentException.class, () -> join.reindexRight("A", "C", task));
        join.reindexRight("A", "B", task);
        assertEquals(Set.of(task), join.getRightByLeft(alice));
        assertEquals(Set.of(other), join.getRightByLeft(bob));
        join.indexLeft(bob, null);
        join.indexRight(other, null);
        assertFalse(join.containsLeft(bob));
        assertFalse(join.containsRight(other));
        join.clear();
        assertTrue(join.left().isEmpty());
        assertTrue(join.right().isEmpty());
    }
}
