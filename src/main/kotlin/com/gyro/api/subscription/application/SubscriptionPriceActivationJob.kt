package com.gyro.api.subscription.application

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(prefix = "app.billing", name = ["price-activation-enabled"], havingValue = "true", matchIfMissing = true)
class SubscriptionPriceActivationJob(private val priceManagement: SubscriptionPriceManagementService) {
    @Scheduled(fixedDelayString = "\${app.billing.price-activation-delay:60000}")
    fun run() = priceManagement.activateScheduledPrices()
}
