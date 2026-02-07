package com.michalrys.wc.task;

import com.michalrys.wc.task.dto.HourlyData;
import com.michalrys.wc.task.dto.MeteosourceResponse;
import com.michalrys.wc.task.graph.TemperatureGraphGenerator;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * This class was generated only for quick check how to test WebClient using mockserver.
 */
public final class TaskJob {

    private static final DateTimeFormatter API_DATE_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter FILE_DATE_HOUR = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH");

    private final MeteosourceClient client;

    public TaskJob(MeteosourceClient client) {
        this.client = client;
    }

    /** Runs once and returns the generated PNG path. Throws if response is invalid. */
    public Path runOnce() throws Exception {
        MeteosourceResponse response = client.fetch();
        if (response == null || response.hourly() == null || response.hourly().data() == null) {
            throw new IllegalStateException("No hourly data in response.");
        }

        List<HourlyData> data = response.hourly().data();
        if (data.isEmpty()) {
            throw new IllegalStateException("Hourly data array is empty.");
        }

        HourlyData first = data.get(0);
        System.out.printf("date=%s%ntemperature=%s%n", first.date(), first.temperature());

        LocalDateTime dt = LocalDateTime.parse(first.date(), API_DATE_TIME);
        String fileName = FILE_DATE_HOUR.format(dt) + "-temperatures-krakow.png";

        Path outDir = Path.of("out", "temperature-graph");
        Path outputFile = outDir.resolve(fileName);

        TemperatureGraphGenerator.generateHourlyTemperatureChart(data, outputFile);
        return outputFile;
    }
}
