package com.aitrain.platform.common.infrastructure.config;

import com.aitrain.platform.common.infrastructure.event.RabbitDomainEventPublisher;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 交换机声明。
 */
@Configuration
@ConditionalOnClass(name = "org.springframework.amqp.rabbit.core.RabbitTemplate")
public class RabbitExchangeConfig {

    @Bean
    public TopicExchange platformEventExchange() {
        return new TopicExchange(RabbitDomainEventPublisher.EXCHANGE, true, false);
    }
}
