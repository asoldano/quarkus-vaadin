/**
 * ECharts wrapper for Vaadin Flow.
 * This file provides a simple JavaScript interface to Apache ECharts.
 */

(function() {
  let chartInstance = null;
  let containerElement = null;
  let resizeObserver = null;

  /**
   * Initialize the ECharts instance on the given element.
   */
  window.EChartsAPI_init = function(element) {
    if (!element) {
      console.error('[ECharts Wrapper] No element provided for initialization');
      return;
    }

    // Clean up existing chart
    window.EChartsAPI_destroy();

    // Create container div
    const chartDiv = document.createElement('div');
    chartDiv.style.width = '100%';
    chartDiv.style.height = '100%';
    chartDiv.style.minHeight = '400px';

    element.innerHTML = '';
    element.appendChild(chartDiv);
    containerElement = chartDiv;

    // Load ECharts from npm package or CDN
    if (window.echarts) {
      createChart(chartDiv);
    } else {
      const script = document.createElement('script');
      script.src = 'https://cdn.jsdelivr.net/npm/echarts@5.5.0/dist/echarts.min.js';
      script.onload = () => createChart(chartDiv);
      script.onerror = () => {
        console.error('[ECharts Wrapper] Failed to load ECharts from CDN');
      };
      document.head.appendChild(script);
    }

    // Setup resize observer
    if (window.ResizeObserver) {
      resizeObserver = new ResizeObserver(() => {
        window.EChartsAPI_resize();
      });
      resizeObserver.observe(element);
    }

    // Listen for window resize as fallback
    window.addEventListener('resize', handleWindowResize);
  };

  function createChart(container) {
    try {
      chartInstance = echarts.init(container);

      // Setup tooltip defaults
      const defaultOptions = {
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(255, 255, 255, 0.9)',
          borderColor: '#ccc',
          borderWidth: 1,
          textStyle: {
            color: '#333'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        }
      };

      chartInstance.setOption(defaultOptions);

      // Dispatch ready event for Vaadin
      const event = new CustomEvent('echarts-ready', {
        bubbles: true,
        composed: true,
        detail: { instance: chartInstance }
      });
      container.dispatchEvent(event);
    } catch (error) {
      console.error('[ECharts Wrapper] Failed to initialize chart:', error);
    }
  }

  function handleWindowResize() {
    if (chartInstance && resizeObserver) {
      // Debounce resize
      clearTimeout(window._echartsResizeTimer);
      window._echartsResizeTimer = setTimeout(() => {
        chartInstance.resize();
      }, 100);
    }
  }

  function destroy() {
    if (chartInstance) {
      chartInstance.dispose();
      chartInstance = null;
    }
    containerElement = null;

    if (resizeObserver) {
      resizeObserver.disconnect();
      resizeObserver = null;
    }

    window.removeEventListener('resize', handleWindowResize);
  }

  /**
   * Set chart options.
   */
  window.EChartsAPI_setOptions = function(options) {
    if (!chartInstance) {
      console.warn('[ECharts Wrapper] Chart not initialized');
      return;
    }
    if (options && typeof options === 'object') {
      chartInstance.setOption(options, true);
    }
  };

  /**
   * Clear the chart.
   */
  window.EChartsAPI_clear = function() {
    if (chartInstance) {
      chartInstance.clear();
    }
  };

  /**
   * Resize the chart.
   */
  window.EChartsAPI_resize = function() {
    if (chartInstance) {
      chartInstance.resize();
    }
  };

  /**
   * Show loading indicator.
   */
  window.EChartsAPI_showLoading = function() {
    if (chartInstance) {
      chartInstance.showLoading({
        text: 'Loading...',
        color: '#1976d2'
      });
    }
  };

  /**
   * Hide loading indicator.
   */
  window.EChartsAPI_hideLoading = function() {
    if (chartInstance) {
      chartInstance.hideLoading();
    }
  };

  /**
   * Destroy the chart instance.
   */
  window.EChartsAPI_destroy = function() {
    destroy();
  };

})();
