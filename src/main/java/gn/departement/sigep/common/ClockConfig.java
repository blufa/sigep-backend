package gn.departement.sigep.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Horloge injectable (plutôt que {@code Instant.now()} en dur) — permet aux tests de fixer une
 * date/heure précise (ex. un jour ouvrable connu) sans dépendre du jour réel d'exécution. */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Africa/Conakry"));
    }
}
