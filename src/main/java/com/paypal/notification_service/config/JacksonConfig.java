package com.paypal.notification_service.config;



import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paypal.commonlib.dto.TransactionEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;


@Configuration
public class JacksonConfig {

    public ObjectMapper objectMapper(){
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModules(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    @Configuration
    public class KafkaConsumerConfig {

        @Bean
        public ConcurrentKafkaListenerContainerFactory<String, TransactionEvent> kafkaListenerContainerFactory(
                ConsumerFactory<String, TransactionEvent> consumerFactory) {

            ConcurrentKafkaListenerContainerFactory<String, TransactionEvent> factory =
                    new ConcurrentKafkaListenerContainerFactory<>();
            factory.setConsumerFactory(consumerFactory);

            // Retry 2 times with 2 seconds delay
            FixedBackOff backOff = new FixedBackOff(2000L, 2);

            // DefaultErrorHandler with no Dead Letter publishing
            DefaultErrorHandler errorHandler = new DefaultErrorHandler(backOff);

            // Do NOT commit offset for failed messages
            errorHandler.setCommitRecovered(false);

            factory.setCommonErrorHandler(errorHandler);

            return factory;
        }
    }

}
