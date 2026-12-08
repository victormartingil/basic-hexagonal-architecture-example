package com.example.hexarch.user.infrastructure.event;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class AfterCommitTest {

    private final AtomicInteger executions = new AtomicInteger();

    @AfterEach
    void clearSynchronization() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void runsImmediatelyWithoutTransaction() {
        AfterCommit.run(executions::incrementAndGet);

        assertThat(executions).hasValue(1);
    }

    @Test
    void waitsForCommitInsideTransaction() {
        TransactionSynchronizationManager.initSynchronization();

        AfterCommit.run(executions::incrementAndGet);
        assertThat(executions).hasValue(0);

        TransactionSynchronizationManager.getSynchronizations()
                .forEach(TransactionSynchronization::afterCommit);
        assertThat(executions).hasValue(1);
    }

    @Test
    void doesNotRunWhenTransactionRollsBack() {
        TransactionSynchronizationManager.initSynchronization();

        AfterCommit.run(executions::incrementAndGet);
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));

        assertThat(executions).hasValue(0);
    }
}
