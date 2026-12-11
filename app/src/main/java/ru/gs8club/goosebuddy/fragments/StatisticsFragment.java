package ru.gs8club.goosebuddy.fragments;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.yftech.settings.widget.SwitchMultiButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ru.gs8club.goosebuddy.BaseFragment;
import ru.gs8club.goosebuddy.R;
import ru.gs8club.goosebuddy.telemetry.TelemetryChartStyle;
import ru.gs8club.goosebuddy.telemetry.TelemetryDemo;
import ru.gs8club.goosebuddy.telemetry.TelemetryMetric;
import ru.gs8club.goosebuddy.telemetry.TelemetrySample;
import ru.gs8club.goosebuddy.telemetry.TelemetryStore;

public class StatisticsFragment extends BaseFragment {
    private static final int DEFAULT_WINDOW_SECONDS = 60;
    private static final long UPDATE_INTERVAL_MS = 1000L;

    @SuppressLint("StaticFieldLeak")
    private static StatisticsFragment mInstance;

    private final LinkedHashSet<TelemetryMetric> selectedMetrics =
            new LinkedHashSet<>(Arrays.asList(TelemetryMetric.RPM, TelemetryMetric.VOLTAGE));
    private final Map<TelemetryMetric, TextView> metricChips =
            new EnumMap<>(TelemetryMetric.class);
    private final Map<TelemetryMetric, LineDataSet> dataSets =
            new EnumMap<>(TelemetryMetric.class);
    private final Map<TelemetryMetric, TextView> legendItems =
            new EnumMap<>(TelemetryMetric.class);

    private LineChart chart;
    private LinearLayout legend;
    private SwitchMultiButton rangeSelector;
    private TextView selectionView;

    private Handler handler;
    private int windowSeconds = DEFAULT_WINDOW_SECONDS;
    private long selectionUntilMs;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (getView() == null) {
                return;
            }
            render();
            Handler current = handler;
            if (current != null) {
                current.postDelayed(this, UPDATE_INTERVAL_MS);
            }
        }
    };

    public StatisticsFragment() {
    }

    public static StatisticsFragment getInstance() {
        if (mInstance == null) {
            mInstance = new StatisticsFragment();
        }
        return mInstance;
    }

    @Override
    @Nullable
    public View onCreateView(LayoutInflater layoutInflater0, @Nullable ViewGroup viewGroup0, Bundle bundle0) {
        View root = layoutInflater0.inflate(R.layout.fragment_statistics, viewGroup0, false);

        chart = root.findViewById(R.id.stat_chart);
        legend = root.findViewById(R.id.stat_legend);
        selectionView = root.findViewById(R.id.stat_selection);
        rangeSelector = root.findViewById(R.id.stat_range_selector);
        selectionUntilMs = 0L;

        setupBigChart();

        bindMetricChip(root, R.id.stat_chip_rpm, TelemetryMetric.RPM);
        bindMetricChip(root, R.id.stat_chip_speed, TelemetryMetric.SPEED);
        bindMetricChip(root, R.id.stat_chip_voltage, TelemetryMetric.VOLTAGE);
        bindMetricChip(root, R.id.stat_chip_coolant, TelemetryMetric.COOLANT);

        rangeSelector.setOnSwitchListener((button, index, text, fromUser) -> {
            windowSeconds = index == 0 ? 60 : index == 1 ? 300 : 900;
            clearSelection();
            render();
        });

        rebuildSeries();
        rangeSelector.setSelectedTab(rangeIndex(windowSeconds), false);
        render();

        return root;
    }

    private void setupBigChart() {
        TelemetryChartStyle.styleBigChart(chart, requireContext());

        chart.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(Entry entry, Highlight highlight) {
                List<TelemetryMetric> metrics = orderedMetrics();
                int index = highlight.getDataSetIndex();
                if (index < 0 || index >= metrics.size()) {
                    return;
                }
                TelemetryMetric metric = metrics.get(index);
                float actual = entry.getY();
                Object payload = entry.getData();
                if (payload instanceof Number) {
                    actual = ((Number) payload).floatValue();
                }
                selectionUntilMs = SystemClock.elapsedRealtime() + 5000L;
                selectionView.setText(getString(R.string.stat_selection_series_format,
                        getString(metric.getTitleRes()),
                        TelemetryChartStyle.formatTime(entry.getX()),
                        metric.formatValue(actual),
                        getString(metric.getUnitRes())));
            }

            @Override
            public void onNothingSelected() {
                // График обновляется каждую секунду; не сбрасываем
                // подпись сразу, чтобы она не мигала при перерисовке.
            }
        });

        chart.invalidate();
    }

    private void bindMetricChip(View root, int id, TelemetryMetric metric) {
        TextView chip = root.findViewById(id);
        chip.setSelected(selectedMetrics.contains(metric));
        chip.setOnClickListener(v -> toggleMetric(metric));
        metricChips.put(metric, chip);
    }

    private void toggleMetric(TelemetryMetric metric) {
        if (selectedMetrics.contains(metric)) {
            if (selectedMetrics.size() == 1) {
                return;
            }
            selectedMetrics.remove(metric);
        } else {
            selectedMetrics.add(metric);
        }

        TextView chip = metricChips.get(metric);
        if (chip != null) {
            chip.setSelected(selectedMetrics.contains(metric));
        }
        clearSelection();
        rebuildSeries();
        render();
    }

    private void rebuildSeries() {
        List<TelemetryMetric> metrics = orderedMetrics();
        boolean normalized = metrics.size() > 2;
        List<ILineDataSet> sets = new ArrayList<>();

        dataSets.clear();
        for (TelemetryMetric metric : metrics) {
            int color = ContextCompat.getColor(requireContext(), metric.getColorRes());
            LineDataSet set = TelemetryChartStyle.createDataSet(
                    new ArrayList<>(), color, metrics.size() == 1);

            if (!normalized && metrics.size() == 2) {
                set.setAxisDependency(metric == metrics.get(0)
                        ? YAxis.AxisDependency.LEFT
                        : YAxis.AxisDependency.RIGHT);
            } else {
                set.setAxisDependency(YAxis.AxisDependency.LEFT);
            }

            sets.add(set);
            dataSets.put(metric, set);
        }

        chart.setData(new LineData(sets));
        applySeriesAxes(metrics, normalized);
        rebuildLegend(metrics);
        chart.notifyDataSetChanged();
        chart.invalidate();
    }

    private void applySeriesAxes(List<TelemetryMetric> metrics, boolean normalized) {
        YAxis left = chart.getAxisLeft();
        YAxis right = chart.getAxisRight();

        left.setDrawGridLines(true);
        left.setDrawAxisLine(false);
        left.setTextColor(0x99FFFFFF);
        left.setTextSize(12f);

        if (normalized) {
            left.setAxisMinimum(0f);
            left.setAxisMaximum(100f);
            left.setGranularity(25f);
            left.setGranularityEnabled(true);
            left.setLabelCount(5, true);
            left.setValueFormatter((value, axis) ->
                    String.format(Locale.US, "%d%%", Math.round(value)));
            right.setEnabled(false);
            return;
        }

        TelemetryMetric leftMetric = metrics.get(0);
        left.setTextColor(axisColor(leftMetric));
        left.setAxisMinimum(leftMetric.getMin());
        left.setAxisMaximum(leftMetric.getMax());
        left.setGranularity(leftMetric.getGranularity());
        left.setGranularityEnabled(true);
        left.setLabelCount(leftMetric.getLabelCount(), false);
        left.setValueFormatter((value, axis) -> leftMetric.formatAxis(value));

        if (metrics.size() == 2) {
            TelemetryMetric rightMetric = metrics.get(1);
            right.setEnabled(true);
            right.setAxisMinimum(rightMetric.getMin());
            right.setAxisMaximum(rightMetric.getMax());
            right.setGranularity(rightMetric.getGranularity());
            right.setGranularityEnabled(true);
            right.setLabelCount(rightMetric.getLabelCount(), false);
            right.setValueFormatter((value, axis) -> rightMetric.formatAxis(value));
            right.setTextColor(axisColor(rightMetric));
            right.setTextSize(12f);
            right.setDrawGridLines(false);
            right.setDrawAxisLine(false);
        } else {
            right.setEnabled(false);
        }
    }

    private int axisColor(TelemetryMetric metric) {
        int color = ContextCompat.getColor(requireContext(), metric.getColorRes());
        return Color.argb(210, Color.red(color), Color.green(color), Color.blue(color));
    }

    private void rebuildLegend(List<TelemetryMetric> metrics) {
        legend.removeAllViews();
        legendItems.clear();

        int gap = dp(12);
        for (int i = 0; i < metrics.size(); i++) {
            TelemetryMetric metric = metrics.get(i);
            TextView item = new TextView(requireContext());
            item.setTextSize(14f);
            item.setMaxLines(1);
            item.setEllipsize(TextUtils.TruncateAt.END);
            item.setPadding(0, 0, gap, 0);
            item.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            item.setTextColor(ContextCompat.getColor(requireContext(), metric.getColorRes()));
            legend.addView(item);
            legendItems.put(metric, item);
        }
    }

    private void render() {
        TelemetryDemo.maybeGenerate(requireContext());
        List<TelemetrySample> samples = TelemetryStore.get().snapshot();
        TelemetrySample latest = samples.isEmpty() ? null : samples.get(samples.size() - 1);

        renderBigChart(samples, latest);
    }

    private void renderBigChart(List<TelemetrySample> samples, TelemetrySample latest) {
        List<TelemetryMetric> metrics = orderedMetrics();
        boolean normalized = metrics.size() > 2;

        for (TelemetryMetric metric : metrics) {
            LineDataSet dataSet = dataSets.get(metric);
            if (dataSet == null) {
                continue;
            }

            List<Entry> entries = buildEntries(samples, metric, windowSeconds);
            if (normalized) {
                for (int i = 0; i < entries.size(); i++) {
                    Entry entry = entries.get(i);
                    float actual = entry.getY();
                    entries.set(i, new Entry(entry.getX(), normalize(metric, actual), actual));
                }
            }

            if (entries.size() >= 2) {
                dataSet.setValues(entries);
            } else {
                dataSet.clear();
            }
        }

        applyXAxis();
        chart.notifyDataSetChanged();
        chart.invalidate();

        updateLegend(latest, metrics);

        long now = SystemClock.elapsedRealtime();
        if (now >= selectionUntilMs) {
            Highlight[] highlights = chart.getHighlighted();
            if (highlights != null && highlights.length > 0) {
                chart.highlightValues(null);
            }
            if (metrics.size() > 2) {
                selectionView.setText(R.string.stat_scale_norm);
            } else if (metrics.size() == 2) {
                selectionView.setText(R.string.stat_scale_abs);
            } else {
                selectionView.setText(R.string.stat_scale_single);
            }
        }
    }

    private void clearSelection() {
        selectionUntilMs = 0L;
        if (chart != null) {
            chart.highlightValues(null);
        }
    }

    private void updateLegend(TelemetrySample latest, List<TelemetryMetric> metrics) {
        for (TelemetryMetric metric : metrics) {
            TextView item = legendItems.get(metric);
            if (item == null) {
                continue;
            }
            String value = latest == null
                    ? getString(R.string.stat_placeholder)
                    : metric.formatValue(metric.value(latest));
            item.setText(getString(R.string.stat_legend_format,
                    getString(metric.getTitleRes()),
                    value,
                    getString(metric.getUnitRes())));
        }
    }

    private void applyXAxis() {
        XAxis x = chart.getXAxis();
        x.setAxisMinimum(0f);
        x.setAxisMaximum(windowSeconds);
        x.setLabelCount(xLabelCount(windowSeconds), true);
    }

    private float normalize(TelemetryMetric metric, float value) {
        float range = metric.getMax() - metric.getMin();
        if (range <= 0f) {
            return 50f;
        }
        float normalized = (value - metric.getMin()) / range * 100f;
        return Math.max(0f, Math.min(100f, normalized));
    }

    private List<TelemetryMetric> orderedMetrics() {
        return new ArrayList<>(selectedMetrics);
    }

    private List<Entry> buildEntries(List<TelemetrySample> samples,
                                     TelemetryMetric metric, int window) {
        List<Entry> entries = new ArrayList<>();
        if (samples.size() < 2) {
            return entries;
        }

        long latestElapsed = samples.get(samples.size() - 1).getElapsedMs();
        long from = latestElapsed - window * 1000L;

        int start = samples.size() - 1;
        while (start > 0 && samples.get(start - 1).getElapsedMs() >= from) {
            start--;
        }

        for (int i = start; i < samples.size(); i++) {
            TelemetrySample sample = samples.get(i);
            float x = (sample.getElapsedMs() - from) / 1000f;
            if (x < 0f) {
                x = 0f;
            } else if (x > window) {
                x = window;
            }
            entries.add(new Entry(x, metric.value(sample)));
        }
        return entries;
    }

    private int rangeIndex(int seconds) {
        if (seconds == 300) {
            return 1;
        }
        if (seconds == 900) {
            return 2;
        }
        return 0;
    }

    private int xLabelCount(int window) {
        if (window == 300) {
            return 6;
        }
        if (window == 900) {
            return 4;
        }
        return 5;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (handler == null) {
            handler = new Handler(Looper.getMainLooper());
        }
        handler.removeCallbacks(tick);
        handler.post(tick);
    }

    @Override
    public void onPause() {
        stopUpdates();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        stopUpdates();
        chart = null;
        legend = null;
        rangeSelector = null;
        selectionView = null;
        metricChips.clear();
        dataSets.clear();
        legendItems.clear();
        super.onDestroyView();
    }

    private void stopUpdates() {
        if (handler != null) {
            handler.removeCallbacks(tick);
            handler = null;
        }
    }
}
