package com.pfm.model;

/** A record that belongs to exactly one user. An id of 0 means "not saved yet". */
public interface Owned {
    int id();

    int userId();
}
