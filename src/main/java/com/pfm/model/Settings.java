package com.pfm.model;

/** System wide switches controlled by the administrator. */
public record Settings(boolean registrationOpen, boolean maintenance, int warningPercent) {
}
