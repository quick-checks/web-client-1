package com.michalrys.wc.task;

import com.michalrys.wc.task.dto.HourlyData;
import com.michalrys.wc.task.dto.MeteosourceResponse;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.cloud.task.configuration.EnableTask;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

import java.util.List;

@EnableTask
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        DataSourceTransactionManagerAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class
})
public class MeteosourceTaskApplication {
    public static void main(String[] args) {
        SpringApplication.run(MeteosourceTaskApplication.class, args);
    }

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

            exit(ctx, 0);
        };
    }

    private void exit(ApplicationContext ctx, int code) {
        int exitCode = SpringApplication.exit(ctx, () -> code);
        System.exit(exitCode);
    }
}
