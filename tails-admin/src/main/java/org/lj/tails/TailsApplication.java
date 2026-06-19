package org.lj.tails;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

@ServletComponentScan//开启springBoot组件对Servrlt的支持
@SpringBootApplication
public class TailsApplication {

    public static void main(String[] args) {
        SpringApplication.run(TailsApplication.class, args);
    }

}
