package com.gyro.api.subscription.application

import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import java.util.function.Supplier
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SubscriptionPriceActivationJobTest {
    private val priceManagement = mock(SubscriptionPriceManagementService::class.java)
    private val contextRunner = ApplicationContextRunner()
        .withBean(SubscriptionPriceManagementService::class.java, Supplier { priceManagement })
        .withUserConfiguration(SubscriptionPriceActivationJob::class.java)

    @Test
    fun `price activation scheduler is absent when explicitly disabled`() {
        contextRunner.withPropertyValues("app.billing.price-activation-enabled=false").run { context ->
            assertFalse(context.containsBean("subscriptionPriceActivationJob"))
        }
    }

    @Test
    fun `price activation scheduler is enabled by default and delegates to the service`() {
        contextRunner.run { context ->
            assertTrue(context.containsBean("subscriptionPriceActivationJob"))
            context.getBean(SubscriptionPriceActivationJob::class.java).run()
            verify(priceManagement).activateScheduledPrices()
        }
    }
}
