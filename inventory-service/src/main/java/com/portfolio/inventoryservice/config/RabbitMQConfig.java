package com.portfolio.inventoryservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.order.queue}")
    private String orderQueue;

    @Value("${rabbitmq.order.routing-key}")
    private String orderRoutingKey;

    @Value("${rabbitmq.inventory.queue}")
    private String inventoryQueue;

    @Value("${rabbitmq.inventory.routing-key}")
    private String inventoryRoutingKey;

    @Bean
    public TopicExchange ecommerceExchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue orderCreatedQueue() {
        return new Queue(orderQueue, true);
    }

    @Bean
    public Queue inventoryUpdatedQueue() {
        return new Queue(inventoryQueue, true);
    }

    @Bean
    public Binding orderBinding(Queue orderCreatedQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder
                .bind(orderCreatedQueue)
                .to(ecommerceExchange)
                .with(orderRoutingKey);
    }

    @Bean
    public Binding inventoryBinding(Queue inventoryUpdatedQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder
                .bind(inventoryUpdatedQueue)
                .to(ecommerceExchange)
                .with(inventoryRoutingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        // Prevents container from stopping fatally if queue is missing on startup
        factory.setMissingQueuesFatal(false);
        return factory;
    }
}
