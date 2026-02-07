package com.michalrys.wc.task;

import com.michalrys.wc.task.dto.HourlyData;
import com.michalrys.wc.task.dto.MeteosourceResponse;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.task.configuration.EnableTask;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

import java.util.List;

@EnableTask
@SpringBootApplication
public class MeteosourceTaskApplication {
    public static void main(String[] args) {
        SpringApplication.run(MeteosourceTaskApplication.class, args);
    }

    @Bean
    ApplicationRunner taskRunner(MetoosourceClient client, ApplicationContext ctx) {
        return arts -> {
            MeteosourceResponse response = client.fetch();

            if (response == null
                    || response.hourly() == null
                    || response.hourly().data() == null) {
                System.out.println("No hourly data in response.");
                exit(ctx, 1);
                return;
            }

            List<HourlyData> data = response.hourly().data();
            if (data.isEmpty()) {
                System.out.println("Hourly data array is empty.");
                exit(ctx, 1);
                return;
            }

            HourlyData first = data.get(0);
            System.out.printf("data=%s\ntemperature=%s\n", first.data(), first.temperature());

            exit(ctx, 0);
        };
    }

    private void exit(ApplicationContext ctx, int code) {
        int exitCode = SpringApplication.exit(ctx, () -> code);
        System.exit(exitCode);
    }
}
