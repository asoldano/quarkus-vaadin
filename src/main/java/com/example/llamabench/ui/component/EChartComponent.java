package com.example.llamabench.ui.component;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.dom.Element;
import elemental.json.JsonObject;
import elemental.json.impl.JreJsonFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Vaadin component wrapper for Apache ECharts.
 * Provides a simple interface to render and update charts.
 */
@JsModule("./frontend/echarts-wrapper.js")
@NpmPackage(value = "apache-echarts", version = "5.5.0")
public class EChartComponent extends Div {

    private static final Logger LOG = LoggerFactory.getLogger(EChartComponent.class);
    private static final JreJsonFactory jsonFactory = new JreJsonFactory();

    public EChartComponent() {
        // Set up the container for ECharts
        getElement().setAttribute("echarts-container", true);
        getElement().getStyle()
                .set("width", "100%")
                .set("height", "500px")
                .set("min-height", "400px");

        // Initialize the chart after attachment
        getElement().getNode().runWhenAttached(ui -> {
            ui.getPage().executeJs(
                    "if (window.EChartsAPI) window.EChartsAPI.init(this);"
            );
        });
    }

    /**
     * Set chart options from a JSON string.
     */
    public void setOptions(String optionsJson) {
        if (optionsJson == null || optionsJson.isEmpty()) {
            LOG.warn("Attempted to set empty chart options");
            return;
        }

        try {
            JsonObject options = jsonFactory.parse(optionsJson);
            getElement().callJsFunction("EChartsAPI_setOptions", options);
            LOG.debug("Chart options updated successfully");
        } catch (Exception e) {
            LOG.error("Failed to set chart options: {}", e.getMessage(), e);
            throw new IllegalArgumentException("Invalid chart options JSON", e);
        }
    }

    /**
     * Set chart options from a JsonObject.
     */
    public void setOptions(JsonObject options) {
        getElement().callJsFunction("EChartsAPI_setOptions", options);
    }

    /**
     * Clear the chart.
     */
    public void clear() {
        getElement().callJsFunction("EChartsAPI_clear");
    }

    /**
     * Resize the chart to fit its container.
     */
    public void resize() {
        getElement().callJsFunction("EChartsAPI_resize");
    }

    /**
     * Show loading indicator.
     */
    public void showLoading() {
        getElement().callJsFunction("EChartsAPI_showLoading");
    }

    /**
     * Hide loading indicator.
     */
    public void hideLoading() {
        getElement().callJsFunction("EChartsAPI_hideLoading");
    }

    /**
     * Set the chart height.
     */
    public void setHeight(String height) {
        getElement().getStyle().set("height", height);
    }

    /**
     * Get the current container ID for JavaScript access.
     */
    public String getContainerId() {
        return "echarts-" + hashCode();
    }
}
