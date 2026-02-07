package com.michalrys.wc.task;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class TaskJobTest {

    private MockWebServer server;

    @BeforeEach
    void setUp() throws Exception {
        server = new MockWebServer();
        server.start();

        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody(MOCK_RESPONSE_JSON)
        );
    }

    @AfterEach
    void tearDown() throws Exception {
        server.shutdown();
    }

    @Test
    void shouldPrintFirstHourlyDateAndTemperatureAndCreatePngWhenRunOnceIsCalled() throws Exception {
        // Arrange: WebClient hits mock server
        String url = server.url("/api").toString();

        MeteosourceClient client = new MeteosourceClient(WebClient.builder(), url);
        TaskJob job = new TaskJob(client);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8));

        try {
            // Act
            Path png = job.runOnce();

            // Assert stdout
            String out = baos.toString(StandardCharsets.UTF_8);
            assertThat(out).contains("date=2021-02-07T04:00:00");
            assertThat(out).contains("temperature=0.5");

            // Assert file exists
            assertThat(png.getFileName().toString())
                    .isEqualTo("2021-02-07-04-temperatures-krakow.png");
            assertThat(Files.exists(png)).isTrue();
            assertThat(Files.size(png)).isGreaterThan(0);

            // Assert server got exactly one request
            assertThat(server.getRequestCount()).isEqualTo(1);
        } finally {
            System.setOut(originalOut);
        }
    }

    // You can paste your full JSON here; unit test only needs the parts you read.
    private static final String MOCK_RESPONSE_JSON = """
                   {
                     "hourly": {
                         "data": [
                                    {
                                        "date": "2021-02-07T04:00:00",
                                        "weather": "fog",
                                        "icon": 9,
                                        "summary": "Fog",
                                        "temperature": 0.5,
                                        "wind": {
                                            "speed": 0.8,
                                            "dir": "W",
                                            "angle": 262
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T05:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 0.5,
                                        "wind": {
                                            "speed": 1.0,
                                            "dir": "WSW",
                                            "angle": 252
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T06:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 0.5,
                                        "wind": {
                                            "speed": 1.0,
                                            "dir": "WSW",
                                            "angle": 250
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T07:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 0.8,
                                        "wind": {
                                            "speed": 1.1,
                                            "dir": "WSW",
                                            "angle": 254
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T08:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.0,
                                        "wind": {
                                            "speed": 1.5,
                                            "dir": "W",
                                            "angle": 260
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T09:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.2,
                                        "wind": {
                                            "speed": 1.6,
                                            "dir": "W",
                                            "angle": 259
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T10:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 2.0,
                                        "wind": {
                                            "speed": 1.6,
                                            "dir": "WSW",
                                            "angle": 256
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T11:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 2.2,
                                        "wind": {
                                            "speed": 1.6,
                                            "dir": "WSW",
                                            "angle": 258
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T12:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 2.5,
                                        "wind": {
                                            "speed": 1.7,
                                            "dir": "W",
                                            "angle": 262
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T13:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 2.5,
                                        "wind": {
                                            "speed": 1.7,
                                            "dir": "W",
                                            "angle": 268
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T14:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 2.2,
                                        "wind": {
                                            "speed": 1.7,
                                            "dir": "W",
                                            "angle": 274
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T15:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 2.0,
                                        "wind": {
                                            "speed": 1.7,
                                            "dir": "W",
                                            "angle": 273
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T16:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.8,
                                        "wind": {
                                            "speed": 1.5,
                                            "dir": "W",
                                            "angle": 272
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T17:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.5,
                                        "wind": {
                                            "speed": 1.3,
                                            "dir": "W",
                                            "angle": 279
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T18:00:00",
                                        "weather": "fog",
                                        "icon": 9,
                                        "summary": "Fog",
                                        "temperature": 1.5,
                                        "wind": {
                                            "speed": 0.9,
                                            "dir": "WNW",
                                            "angle": 292
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T19:00:00",
                                        "weather": "fog",
                                        "icon": 9,
                                        "summary": "Fog",
                                        "temperature": 1.5,
                                        "wind": {
                                            "speed": 0.9,
                                            "dir": "WNW",
                                            "angle": 302
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T20:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.2,
                                        "wind": {
                                            "speed": 1.0,
                                            "dir": "NW",
                                            "angle": 304
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T21:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.2,
                                        "wind": {
                                            "speed": 1.0,
                                            "dir": "NW",
                                            "angle": 320
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T22:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.2,
                                        "wind": {
                                            "speed": 1.0,
                                            "dir": "NNW",
                                            "angle": 348
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-07T23:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.2,
                                        "wind": {
                                            "speed": 0.9,
                                            "dir": "N",
                                            "angle": 354
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-08T00:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.0,
                                        "wind": {
                                            "speed": 0.7,
                                            "dir": "NNW",
                                            "angle": 346
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-08T01:00:00",
                                        "weather": "light_rain",
                                        "icon": 10,
                                        "summary": "Light rain",
                                        "temperature": 1.0,
                                        "wind": {
                                            "speed": 0.7,
                                            "dir": "NNW",
                                            "angle": 340
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.2,
                                            "type": "rain"
                                        }
                                    },
                                    {
                                        "date": "2021-02-08T02:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.0,
                                        "wind": {
                                            "speed": 0.8,
                                            "dir": "NNW",
                                            "angle": 344
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    },
                                    {
                                        "date": "2021-02-08T03:00:00",
                                        "weather": "overcast",
                                        "icon": 7,
                                        "summary": "Overcast",
                                        "temperature": 1.0,
                                        "wind": {
                                            "speed": 0.8,
                                            "dir": "N",
                                            "angle": 359
                                        },
                                        "cloud_cover": {
                                            "total": 100
                                        },
                                        "precipitation": {
                                            "total": 0.0,
                                            "type": "none"
                                        }
                                    }
                                ]
                     }
                   }
            """;
}
