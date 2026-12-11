package com.dsa2.sorting.model;

import java.util.Objects;

/**
 * Domain record representing an item with a potentially long string key whose
 * lexicographical comparison is expensive, plus an original sequence id and payload.
 *
 * <p>Equality in {@link #compareTo(SortableRecord)} is intentionally based solely on
 * {@code key} so that stability (preserving relative order of equal keys) can be
 * observed and tested across sorting algorithms.</p>
 */
public final class SortableRecord implements Comparable<SortableRecord> {
    private final long id;
    private final String key;
    private final String payload;

    public SortableRecord(long id, String key, String payload) {
        if (id < 0) {
            throw new IllegalArgumentException("Record id must be non-negative, got: " + id);
        }
        if (key == null) {
            throw new IllegalArgumentException("Record key must not be null");
        }
        if (payload == null) {
            throw new IllegalArgumentException("Record payload must not be null");
        }
        this.id = id;
        this.key = key;
        this.payload = payload;
    }

    public long getId() {
        return id;
    }

    public String getKey() {
        return key;
    }

    public String getPayload() {
        return payload;
    }

    @Override
    public int compareTo(SortableRecord other) {
        return this.key.compareTo(other.key);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SortableRecord that)) {
            return false;
        }
        return id == that.id && key.equals(that.key) && payload.equals(that.payload);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, key, payload);
    }

    @Override
    public String toString() {
        String preview = key.length() > 24 ? key.substring(0, 24) + "..." : key;
        return "SortableRecord{id=" + id + ", key='" + preview + "', payload='" + payload + "'}";
    }
}
