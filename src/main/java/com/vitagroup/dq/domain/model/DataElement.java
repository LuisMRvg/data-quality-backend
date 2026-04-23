package com.vitagroup.dq.domain.model;

import com.vitagroup.dq.domain.valueobjects.DataPath;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Represents a single data element that was evaluated.
 * This is an immutable domain object.
 */
public final class DataElement {
    
    private final String elementId;
    private final DataPath path;
    private final Object extractedValue;
    private final LocalDateTime timestamp;
    private final Map<String, Object> metadata;
    
    private DataElement(Builder builder) {
        this.elementId = builder.elementId;
        this.path = builder.path;
        this.extractedValue = builder.extractedValue;
        this.timestamp = builder.timestamp;
        this.metadata = builder.metadata != null ? builder.metadata : new HashMap<>();
    }
    
    public String getElementId() {
        return elementId;
    }
    
    public DataPath getPath() {
        return path;
    }
    
    public Object getExtractedValue() {
        return extractedValue;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    /**
     * Get timestamp as Optional
     */
    public Optional<LocalDateTime> getTimestampOptional() {
        return Optional.ofNullable(timestamp);
    }
    
    /**
     * Get a metadata value by key
     */
    public Optional<Object> getMetadata(String key) {
        return Optional.ofNullable(metadata.get(key));
    }
    
    /**
     * Check if metadata contains a key
     */
    public boolean hasMetadata(String key) {
        return metadata.containsKey(key);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataElement that = (DataElement) o;
        return Objects.equals(elementId, that.elementId) &&
               Objects.equals(path, that.path) &&
               Objects.equals(extractedValue, that.extractedValue) &&
               Objects.equals(timestamp, that.timestamp) &&
               Objects.equals(metadata, that.metadata);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(elementId, path, extractedValue, timestamp, metadata);
    }
    
    @Override
    public String toString() {
        return "DataElement(" +
               "elementId=" + elementId +
               ", path=" + path +
               ", extractedValue=" + extractedValue +
               ", timestamp=" + timestamp +
               ", metadata=" + metadata +
               ")";
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public Builder toBuilder() {
        return new Builder()
            .elementId(this.elementId)
            .path(this.path)
            .extractedValue(this.extractedValue)
            .timestamp(this.timestamp)
            .metadata(this.metadata);
    }
    
    public static class Builder {
        private String elementId;
        private DataPath path;
        private Object extractedValue;
        private LocalDateTime timestamp;
        private Map<String, Object> metadata;
        
        private Builder() {}
        
        public Builder elementId(String elementId) {
            this.elementId = elementId;
            return this;
        }
        
        public Builder path(DataPath path) {
            this.path = path;
            return this;
        }
        
        public Builder extractedValue(Object extractedValue) {
            this.extractedValue = extractedValue;
            return this;
        }
        
        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public Builder metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }
        
        public DataElement build() {
            return new DataElement(this);
        }
    }
}
