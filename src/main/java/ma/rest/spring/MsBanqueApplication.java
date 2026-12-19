package ma.rest.spring;

import ma.rest.spring.entities.Compte;
import ma.rest.spring.entities.TypeCompte;
import ma.rest.spring.repositories.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.util.Date;
import java.util.List;

@SpringBootApplication
public class MsBanqueApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsBanqueApplication.class, args);
    }

    @Bean
    CommandLineRunner start(CompteRepository compteRepository) {
        return args -> {
            if (compteRepository.count() == 0) {
                compteRepository.saveAll(List.of(
                    new Compte(null, Math.random() * 9000, new Date(), TypeCompte.EPARGNE),
                    new Compte(null, Math.random() * 9000, new Date(), TypeCompte.COURANT),
                    new Compte(null, Math.random() * 9000, new Date(), TypeCompte.EPARGNE)
                ));
            }
            compteRepository.findAll().forEach(System.out::println);
        };
    }
}
