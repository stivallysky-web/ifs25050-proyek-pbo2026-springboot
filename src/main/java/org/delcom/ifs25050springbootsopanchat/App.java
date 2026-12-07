package org.delcom.ifs25050springbootsopanchat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Path;

@SpringBootApplication
public class App {
    public static void main(String[] args) {
        DotEnv.load(Path.of(".env"));
        SpringApplication.run(App.class, args);
    }
}
