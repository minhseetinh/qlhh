package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportData {
    private Map<String, Object> metadata;
    private List<Map<String, Object>> details;
    
    public ReportData() {
        this.metadata = new HashMap<>();
        this.details = new ArrayList<>();
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
    
    public void addMetadata(String key, Object value) {
        metadata.put(key, value);
    }
    
    public List<Map<String, Object>> getDetails() {
        return details;
    }
    
    public void setDetails(List<Map<String, Object>> details) {
        this.details = details;
    }
    
    public void addDetail(Map<String, Object> detail) {
        details.add(detail);
    }
}