package com.pfm.service;

import com.pfm.dao.SystemDao;
import com.pfm.model.AuditEntry;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Producer-consumer audit log. Request threads only put an entry on the queue;
 * one background thread writes to the database.
 */
public class AuditLogger implements AutoCloseable {
    private static final AuditEntry STOP = new AuditEntry("", "", "");

    private final BlockingQueue<AuditEntry> queue = new LinkedBlockingQueue<>();
    private final Thread worker;

    public AuditLogger(SystemDao dao) {
        worker = new Thread(() -> drain(dao), "audit-writer");
        worker.setDaemon(true);
        worker.start();
    }

    public void log(String actor, String action) {
        queue.add(new AuditEntry(actor, action, Instant.now().truncatedTo(ChronoUnit.SECONDS).toString()));
    }

    private void drain(SystemDao dao) {
        try {
            for (AuditEntry e = queue.take(); e != STOP; e = queue.take()) {
                try {
                    dao.addAudit(e);
                } catch (RuntimeException ex) {
                    System.err.println("Audit entry lost: " + ex.getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Writes everything still queued, then stops the worker. */
    @Override
    public void close() {
        queue.add(STOP);
        try {
            worker.join(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
