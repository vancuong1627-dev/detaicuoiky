package common.protocol;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private ActionType action;
    private Map<String, Object> data;

    public Request(ActionType action) {
        this.action = action;
        this.data = new HashMap<>();
    }

    public ActionType getAction() { return action; }
    public void setAction(ActionType action) { this.action = action; }

    public Map<String, Object> getData() { return data; }
    public void setData(Map<String, Object> data) { this.data = data; }

    public void put(String key, Object value) {
        data.put(key, value);
    }

    public Object get(String key) {
        return data.get(key);
    }

    public String getString(String key) {
        Object v = data.get(key);
        return v != null ? v.toString() : null;
    }

    public int getInt(String key) {
        Object v = data.get(key);
        if (v instanceof Number) return ((Number) v).intValue();
        return Integer.parseInt(v.toString());
    }

    public double getDouble(String key) {
        Object v = data.get(key);
        if (v instanceof Number) return ((Number) v).doubleValue();
        return Double.parseDouble(v.toString());
    }
}
