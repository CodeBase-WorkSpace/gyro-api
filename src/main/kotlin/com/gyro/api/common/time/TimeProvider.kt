package com.gyro.api.common.time

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Configuration
class TimeConfiguration {
    // PostgreSQL stores timestamps with microsecond precision. Linux clocks give nanoseconds,
    // so a value read back from the database would differ from the value that was written.
    @Bean
    fun clock(): Clock {
        return Clock.tick(Clock.systemUTC(), Duration.ofNanos(1_000))
    }
}

@Component
class TimeProvider(
    private val clock: Clock,
) {
    fun now(): Instant {
        return Instant.now(clock)
    }

    fun today(zoneId: ZoneId): LocalDate {
        return LocalDate.now(clock.withZone(zoneId))
    }

    fun toUserDate(
        instant: Instant,
        zoneId: ZoneId,
    ): LocalDate {
        return instant.atZone(zoneId).toLocalDate()
    }
}
