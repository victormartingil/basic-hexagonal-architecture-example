package com.example.hexarch.user.infrastructure.event;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Ejecuta una acción cuando la transacción en curso hace commit.
 * Sin transacción activa, la ejecuta en el momento.
 *
 * Así no se publica en un broker un cambio que después hace rollback.
 * No sustituye a un patrón Outbox: si el envío falla tras el commit, el evento se pierde.
 */
final class AfterCommit {

    private AfterCommit() {
    }

    static void run(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }
}
