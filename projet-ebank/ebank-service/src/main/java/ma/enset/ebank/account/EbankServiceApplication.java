package ma.enset.ebank.account;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableFeignClients
@SpringBootApplication
public class EbankServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EbankServiceApplication.class, args);
    }
}
