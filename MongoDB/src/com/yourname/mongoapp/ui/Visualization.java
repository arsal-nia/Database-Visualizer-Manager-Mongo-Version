package com.yourname.mongoapp.ui;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.statistics.HistogramDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class Visualization {

    private final MongoDatabase db;

    public Visualization(MongoDatabase db) {
        this.db = db;
    }

    // Bar chart
    public ChartPanel barChart(String collection, String xField, String yField) {
        MongoCollection<Document> col = db.getCollection(collection);
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (Document d : col.find()) {
            Object x = d.get(xField);
            Object y = d.get(yField);
            if (x != null && y instanceof Number) {
                dataset.addValue(((Number) y).doubleValue(), yField, x.toString());
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Bar Chart", xField, yField, dataset,
                PlotOrientation.VERTICAL, false, true, false
        );

        return new ChartPanel(chart);
    }

    // Pie chart
    public ChartPanel pieChart(String collection, String field) {
        MongoCollection<Document> col = db.getCollection(collection);
        DefaultPieDataset dataset = new DefaultPieDataset();

        for (Document d : col.find()) {
            Object v = d.get(field);
            if (v != null) {
                String key = v.toString();
                if (dataset.getKeys().contains(key)) {
                    double current = dataset.getValue(key).doubleValue();
                    dataset.setValue(key, current + 1);
                } else {
                    dataset.setValue(key, 1);
                }
            }
        }

        JFreeChart chart = ChartFactory.createPieChart("Pie Chart", dataset, true, true, false);
        return new ChartPanel(chart);
    }

    // Area chart (category dataset)
    public ChartPanel areaChart(String collection, String xField, String yField) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        MongoCollection<Document> col = db.getCollection(collection);

        for (Document d : col.find()) {
            Object x = d.get(xField);
            Object y = d.get(yField);
            if (x != null && y instanceof Number) {
                dataset.addValue(((Number) y).doubleValue(), yField, x.toString());
            }
        }

        JFreeChart chart = ChartFactory.createAreaChart(
                "Area Chart", xField, yField, dataset,
                PlotOrientation.VERTICAL, false, true, false
        );

        return new ChartPanel(chart);
    }

    // Line chart
    public ChartPanel lineChart(String collection, String xField, String yField) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        MongoCollection<Document> col = db.getCollection(collection);

        for (Document d : col.find()) {
            Object x = d.get(xField);
            Object y = d.get(yField);
            if (x != null && y instanceof Number) {
                dataset.addValue(((Number) y).doubleValue(), yField, x.toString());
            }
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Line Chart", xField, yField, dataset,
                PlotOrientation.VERTICAL, false, true, false
        );

        return new ChartPanel(chart);
    }

    // Histogram
    public ChartPanel histogramChart(String collection, String field) {
        HistogramDataset dataset = new HistogramDataset();
        MongoCollection<Document> col = db.getCollection(collection);

        // collect values
        java.util.List<Double> values = new java.util.ArrayList<>();
        for (Document d : col.find()) {
            Object v = d.get(field);
            if (v instanceof Number) values.add(((Number) v).doubleValue());
        }

        double[] arr = values.stream().mapToDouble(Double::doubleValue).toArray();
        dataset.addSeries(field, arr, 10); // 10 bins

        JFreeChart chart = ChartFactory.createHistogram(
                "Histogram", field, "Frequency", dataset,
                PlotOrientation.VERTICAL, false, true, false
        );

        return new ChartPanel(chart);
    }

    // Scatter chart
    public ChartPanel scatterChart(String collection, String xField, String yField) {
        XYSeries series = new XYSeries(yField + " vs " + xField);
        MongoCollection<Document> col = db.getCollection(collection);

        for (Document d : col.find()) {
            Object x = d.get(xField);
            Object y = d.get(yField);
            if (x instanceof Number && y instanceof Number) {
                series.add(((Number) x).doubleValue(), ((Number) y).doubleValue());
            }
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(series);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Scatter Chart", xField, yField, dataset,
                PlotOrientation.VERTICAL, false, true, false
        );

        return new ChartPanel(chart);
    }
}
