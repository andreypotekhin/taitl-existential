package com.taitl.existential.configs;

import com.taitl.existential.constants.*;
import com.taitl.existential.constraints.*;
import com.taitl.existential.evaluables.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class TransactionRulesTest
{
    @Test
    @DisplayName("Rules retain their owner and cannot be attached to a different transaction")
    void ruleOwnership()
    {
        Transaction first = new Transaction("/app", "first");
        Transaction second = new Transaction("/app", "second");
        Invariant<String> invariant = new Invariant<>(String.class);
        Effect<String> effect = new Effect<>(String.class);
        Intent<String> intent = new Intent<>(String.class);
        Life<Transaction> life = new Life<>(Transaction.class).begin(t -> {
        });
        first.invariant(invariant);
        first.effect(effect);
        first.intent(intent);
        first.cycle(life);
        assertSame(first, invariant.transaction());
        assertSame(first, effect.getTransaction());
        assertSame(first, intent.transaction());
        assertSame(first, life.transaction());
        assertThrows(RuntimeException.class, () -> second.invariant(invariant));
        assertThrows(RuntimeException.class, () -> second.effect(effect));
        assertThrows(RuntimeException.class, () -> second.intent(intent));
        assertThrows(RuntimeException.class, () -> second.cycle(life));
        first.invariant(invariant, StageName.COMMIT);
        first.effect(effect, StageName.COMMIT);
        first.intent(intent, StageName.COMMIT);
        first.cycle(life, StageName.COMMIT);
        assertTrue(first.stage().at(StageName.COMMIT).contains(invariant));
        assertTrue(first.stage().at(StageName.COMMIT).contains(effect));
        assertTrue(first.stage().at(StageName.COMMIT).contains(intent));
        assertTrue(first.stage().at(StageName.COMMIT).contains(life));
    }

    @Test
    @DisplayName("Lifecycle handlers select their respective stages and reject empty definitions")
    void lifecycleStages()
    {
        Transaction transaction = new Transaction("/app", "stages");
        Life<Transaction> life = new Life<>(Transaction.class).begin(t -> {
        }).commit(t -> {
        })
                .checkpoint(t -> {
                })
                .rollback(t -> {
                });
        transaction.cycle(life);
        for (StageName stage : new StageName[] { StageName.BEGIN, StageName.COMMIT, StageName.CHECKPOINT,
                StageName.ROLLBACK })
        {
            assertTrue(transaction.stage().at(stage).contains(life));
        }
        assertThrows(IllegalArgumentException.class, () -> transaction.cycle(new Life<>(Transaction.class)));
        Life<Transaction> invalid = new Life<>(Transaction.class);
        invalid.add(new Ev<Transaction>() {
        });
        assertThrows(IllegalArgumentException.class, () -> transaction.cycle(invalid));
        Life<Transaction> explicit = new Life<>(Transaction.class).begin(t -> {
        });
        transaction.immediate().cycle(explicit);
        assertTrue(transaction.stage().at(StageName.IMMEDIATE).contains(explicit));
    }
}
