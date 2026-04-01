package com.vagnerhuzalo.goldenraspberry.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import com.vagnerhuzalo.goldenraspberry.api.service.CsvMovieImportService;

@Configuration
public class ApplicationConfig {

    @Bean
    public ApplicationRunner csvImporter(
        CsvMovieImportService csvMovieImportService,
        ApplicationArguments appArgs,
        @Value("${app.import.csv-location:classpath:Movielist.csv}") String defaultCsvLocation,
        ResourceLoader resourceLoader
    ) {
        return args -> {
            String csvLocation = defaultCsvLocation;
            if (appArgs.containsOption("csv-path")) {
                csvLocation = appArgs.getOptionValues("csv-path").get(0);
            }
            Resource csvResource = resourceLoader.getResource(csvLocation);
            csvMovieImportService.importCsv(csvResource);
        };
    }

    @Bean
    public OpenAPI goldenRaspberryOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("Golden Raspberry Awards API")
                .description("REST API for querying the minimum and maximum intervals between consecutive producer wins.")
                .version("v1")
                .contact(new Contact().name("Vagner Huzalo").email("vhuzalo@gmail.com")));
    }
}