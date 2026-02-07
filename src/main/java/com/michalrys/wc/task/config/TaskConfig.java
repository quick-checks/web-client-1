package com.michalrys.wc.task.config;

import com.michalrys.wc.task.MeteosourceClient;
import com.michalrys.wc.task.dto.HourlyData;
import com.michalrys.wc.task.dto.MeteosourceResponse;
import com.michalrys.wc.task.graph.TemperatureGraphGenerator;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


@Configuration
public class TaskConfig {
    private static final DateTimeFormatter API_DATE_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter FILE_DATE_HOUR = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH");

    @Bean
    ApplicationRunner taskRunner(MeteosourceClient client, ApplicationContext ctx) {
        return arts -> {
            MeteosourceResponse response = client.fetch();

            if (response == null
                    || response.hourly() == null
                    || response.hourly().data() == null) {
                System.out.println("No hourly date in response.");
                exit(ctx, 1);
                return;
            }

            List<HourlyData> data = response.hourly().data();
            if (data.isEmpty()) {
                System.out.println("Hourly date array is empty.");
                exit(ctx, 1);
                return;
            }

            HourlyData first = data.get(0);
            System.out.printf("date=%s\ntemperature=%s\n", first.date(), first.temperature());

            // Filename: DATE-HOUR-temperatures-krakow.png based on the first hourly element
            LocalDateTime dt = LocalDateTime.parse(first.date(), API_DATE_TIME);
            String fileBaseName = FILE_DATE_HOUR.format(dt) + "-temperatures-krakow.png";

            Path outDir = Path.of("out", "temperature-graph");
            Path outputFile = outDir.resolve(fileBaseName);

            TemperatureGraphGenerator.generateHourlyTemperatureChart(data, outputFile);
            System.out.println("Saved temperature graph to: " + outputFile.toAbsolutePath());


            exit(ctx, 0);
        };
    }

    private void exit(ApplicationContext ctx, int code) {
        int exitCode = SpringApplication.exit(ctx, () -> code);
        System.exit(exitCode);
    }
}
