package com.eventflow.repository;

/** Projection for grouped counts. */
public interface IdCount {
    Long getId();
    long getTotal();
}
