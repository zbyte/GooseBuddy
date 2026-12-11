package ru.gs8club.goosebuddy.telemetry;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;

import java.util.List;
import java.util.Locale;

import ru.gs8club.goosebuddy.R;

/**
 * Единое оформление графиков телеметрии: тёмная тема, тонкие линии,
 * градиентная заливка и минимум лишних элементов.
 */
public final class TelemetryChartStyle {
    private static final int AXIS_TEXT_COLOR = 0x99FFFFFF;
    private static final int GRID_COLOR = 0x1AFFFFFF;

    private TelemetryChartStyle() {
    }

    public static void styleBigChart(LineChart chart, Context context) {
        chart.setBackgroundColor(Color.TRANSPARENT);
        chart.setDrawGridBackground(false);
        chart.setDrawBorders(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);

        chart.setTouchEnabled(true);
        chart.setDragEnabled(false);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);
        chart.setDoubleTapToZoomEnabled(false);
        chart.setHighlightPerTapEnabled(true);
        chart.setHighlightPerDragEnabled(false);
        chart.setMaxHighlightDistance(48f);

        chart.setNoDataText(context.getString(R.string.stat_no_data));
        chart.setNoDataTextColor(0x80FFFFFF);
        chart.setExtraOffsets(6f, 8f, 10f, 4f);

        YAxis left = chart.getAxisLeft();
        left.setDrawGridLines(true);
        left.setGridColor(GRID_COLOR);
        left.setGridLineWidth(1f);
        left.setDrawAxisLine(false);
        left.setTextColor(AXIS_TEXT_COLOR);
        left.setTextSize(12f);
        left.setLabelCount(5, false);
        left.setGranularityEnabled(true);

        YAxis right = chart.getAxisRight();
        right.setEnabled(false);

        XAxis x = chart.getXAxis();
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setDrawGridLines(false);
        x.setDrawAxisLine(false);
        x.setTextColor(AXIS_TEXT_COLOR);
        x.setTextSize(12f);
        x.setLabelCount(5, false);
        x.setGranularity(1f);
        x.setGranularityEnabled(true);
        x.setAvoidFirstLastClipping(true);
        x.setValueFormatter(timeFormatter());

        chart.invalidate();
    }

    public static LineDataSet createDataSet(List<Entry> entries, int color, boolean filled) {
        LineDataSet set = new LineDataSet(entries, "");
        set.setColor(color);
        set.setLineWidth(2f);
        set.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        set.setCubicIntensity(0.15f);
        set.setDrawCircles(false);
        set.setDrawValues(false);
        if (filled) {
            set.setDrawFilled(true);
            set.setFillDrawable(fill(color));
        } else {
            set.setDrawFilled(false);
        }
        set.setHighlightEnabled(true);
        set.setDrawHorizontalHighlightIndicator(false);
        set.setDrawVerticalHighlightIndicator(true);
        set.setHighlightLineWidth(1f);
        set.setVisible(true);
        return set;
    }

    public static GradientDrawable fill(int color) {
        int top = Color.argb(90, Color.red(color), Color.green(color), Color.blue(color));
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{top, Color.TRANSPARENT});
        drawable.setShape(GradientDrawable.RECTANGLE);
        return drawable;
    }

    public static IAxisValueFormatter timeFormatter() {
        return (value, axis) -> formatTime(value);
    }

    public static String formatTime(float seconds) {
        int total = Math.max(0, Math.round(seconds));
        int minutes = total / 60;
        int secs = total % 60;
        return String.format(Locale.US, "%d:%02d", minutes, secs);
    }
}
