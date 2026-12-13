package com.taitl.existential.quantifiers;

import com.taitl.ex.examples.night_city.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ExistsTest
{
    @Nested
    class Membership
    {
        @ParameterizedTest
        @ValueSource(booleans = { false, true })
        @DisplayName("Map membership uses its key lookup without iterating stored keys")
        void mapDoesNotScan(boolean described)
        {
            Map<Cat, Object> map = new LinkedHashMap<>() {
                public Set<Cat> keySet()
                {
                    throw new AssertionError("Membership must not scan keys");
                }
            };
            map.put(new Cat("Black", "Park"), null);
            Exists<Cat> exists = described ? new Exists<>(map, "Map membership") : new Exists<>(map);
            assertTrue(exists.test(new Cat("Black", "Park")));
            assertFalse(exists.test(new Cat("Grey", "Garden")));
        }

        @ParameterizedTest
        @ValueSource(booleans = { false, true })
        @DisplayName("Set membership uses contains without iterating stored values")
        void setDoesNotScan(boolean described)
        {
            Set<Cat> set = new LinkedHashSet<>() {
                public Iterator<Cat> iterator()
                {
                    throw new AssertionError("Membership must not scan values");
                }
            };
            set.add(new Cat("Black", "Park"));
            Exists<Cat> exists = described ? new Exists<>(set, "Set membership") : new Exists<>(set);
            assertTrue(exists.test(new Cat("Black", "Park")));
            assertFalse(exists.test(new Cat("Grey", "Garden")));
        }
    }

    @Nested
    class Constructors
    {
        @Test
        @DisplayName("Construct with set only")
        void withSetOnly()
        {
            Exists<String> exists = new Exists<>(Set.of("a", "boat"));
            assertTrue(exists.test("boat"));
            assertFalse(exists.test("goat"));
            assertEquals("", exists.description());
        }

        @Test
        @DisplayName("Construct with set and description")
        void withSetAndDescription()
        {
            Exists<String> exists = new Exists<>(Set.of("a", "boat"), "At least one value must exist");
            assertEquals("At least one value must exist", exists.description());
        }

        @Test
        @DisplayName("Construct with set entity-value bipredicate")
        void withSetEntityValueBipredicate()
        {
            Exists<String> exists = new Exists<>(Set.of(new String("boat")),
                    (entity, matched) -> entity != matched && entity.equals(matched));

            assertTrue(exists.test(new String("boat")));
            assertFalse(exists.test("goat"));
        }

        @Test
        @DisplayName("Construct with collection preserves duplicates in matching values")
        void withCollectionPreservesDuplicates()
        {
            Exists<String> exists = new Exists<>(List.of("boat", "boat"), values -> values.size() == 2, 0);
            assertTrue(exists.test("boat"));
            assertFalse(exists.test("goat"));
        }

        @Test
        @DisplayName("Construct with map only")
        void withMapOnly()
        {
            Exists<String> exists = new Exists<>(Map.of("a", 1, "boat", 2));
            assertTrue(exists.test("boat"));
            assertFalse(exists.test("goat"));
        }

        @Test
        @DisplayName("Construct map collection-predicate")
        void withMapCollectionPredicate()
        {
            Exists<String> exists = new Exists<>(Map.of("a", 1, "boat", 2), values -> values.size() == 1, 0);
            assertTrue(exists.test("boat"));
            assertFalse(exists.test("goat"));
        }

        @Test
        @DisplayName("Construct set entity-matches bipredicate")
        void withSetEntityMatchesBipredicate()
        {
            Exists<String> exists = new Exists<>(Set.of("a", "boat"),
                    (String entity, Set<String> matches) -> matches.size() == 1 && matches.contains(entity), "set",
                    "");
            assertTrue(exists.test("boat"));
            assertFalse(exists.test("goat"));
        }

        @Test
        @DisplayName("Construct map key-value bipredicate")
        void withMapKeyValueBipredicate()
        {
            Exists<String> exists = new Exists<>(Map.of("a", 1, "boat", 2), (key, value) -> key.length() > value);
            assertTrue(exists.test("boat"));
            assertFalse(exists.test("a"));
        }

        @Test
        @DisplayName("Construct map entity-matches bipredicate")
        void withMapEntityMatchesBipredicate()
        {
            Exists<String> exists = new Exists<>(Map.of("a", 1, "boat", 2),
                    (entity, matches) -> matches.size() == 1 && matches.contains(entity), 0);
            assertTrue(exists.test("boat"));
            assertFalse(exists.test("goat"));
        }
    }

    @Nested
    class PredicateSources
    {
        @Test
        @DisplayName("Collection predicates inspect matching values, including duplicates")
        void collectionPredicates()
        {
            Collection<String> values = List.of("cat", "cat", "dog");
            Exists<String> member = new Exists<>(values, "membership");
            Exists<String> predicate = new Exists<>(values, value -> value.length() == 3, "length");
            Exists<String> pair = new Exists<>(values, (entity, value) -> entity.equals(value), "pair");
            Exists<String> matches = new Exists<>(values, found -> found.size() == 2, 0, "duplicates");
            Exists<String> both = new Exists<>(values, (entity, found) -> found.contains(entity), 0, "both");
            for (Exists<String> rule : List.of(member, predicate, pair, matches, both))
            {
                assertTrue(rule.test("cat"));
                assertFalse(rule.test("bird"));
                assertFalse(rule.description().isEmpty());
            }
            assertFalse(predicate.test("bird"));
            assertNull(member.evaluate("cat"));
            assertThrows(RuntimeException.class, () -> member.evaluate("bird"));
        }

        @Test
        @DisplayName("Set predicates see the matched source value and missing values")
        void setPredicates()
        {
            Set<String> values = Set.of("cat", "dog");
            Exists<String> predicate = new Exists<>(values, value -> value.startsWith("c"), "starts c");
            Exists<String> pair = new Exists<>(values, (entity, value) -> entity.equals(value), "pair");
            Exists<String> matches = new Exists<>(values, found -> found.size() == 1, "set", "one");
            for (Exists<String> rule : List.of(predicate, pair, matches))
            {
                assertTrue(rule.test("cat"));
                assertFalse(rule.test("bird"));
            }
            assertFalse(predicate.test("dog"));
        }

        @Test
        @DisplayName("Map predicates see matching keys and their associated values")
        void mapPredicates()
        {
            Map<String, Integer> values = Map.of("cat", 3, "dog", 2);
            Exists<String> predicate = new Exists<>(values, key -> key.startsWith("c"), "starts c");
            Exists<String> pair = new Exists<>(values, (key, value) -> key.length() == value, "length");
            Exists<String> matches = new Exists<>(values, found -> found.size() == 1, 0, "one");
            Exists<String> both = new Exists<>(values, (key, found) -> found.contains(key), 0, "both");
            for (Exists<String> rule : List.of(predicate, pair, matches, both))
            {
                assertTrue(rule.test("cat"));
                assertFalse(rule.test("bird"));
            }
            assertFalse(pair.test("dog"));
        }
    }

}
