package nl.saxion.e6.dss.web.common;

import org.primefaces.event.ColumnToggleEvent;
import org.primefaces.model.Visibility;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class ColumnTogglerState implements Serializable {
    @Serial
    private static final long serialVersionUID = 1963438846893929196L;

    private final Map<String, Visibility> visibilityMap = new HashMap<>();

    public boolean isVisible(String columnName, boolean defaultValue) {
        var viz = visibilityMap.getOrDefault(columnName, defaultValue ? Visibility.VISIBLE : Visibility.HIDDEN);
        return viz == Visibility.VISIBLE;
    }

    public void onToggle(ColumnToggleEvent e) {
        visibilityMap.put(e.getColumn().getHeaderText(), e.getVisibility());
    }
}
