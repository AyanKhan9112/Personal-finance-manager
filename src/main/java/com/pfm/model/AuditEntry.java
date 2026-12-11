package com.pfm.model;

public record AuditEntry(String actor, String action, String at) {
}
