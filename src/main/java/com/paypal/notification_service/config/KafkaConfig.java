package com.paypal.notification_service.config;


import com.paypal.commonlib.dto.TransactionEvent;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

   /* @Bean
    public DefaultErrorHandler defaultErrorHandler(KafkaTemplate<String,Object> kafkaTemplate){
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,(record,ex)->{
          return   new TopicPartition(record.topic()+".DLT", record.partition());
        });
        FixedBackOff backOff = new FixedBackOff(2000L,3);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(backOff);
        errorHandler.setCommitRecovered(true);
        return errorHandler;
    }*/

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, TransactionEvent> kafkaListenerContainerFactory(ConsumerFactory<String,TransactionEvent> consumerFactory){
        ConcurrentKafkaListenerContainerFactory factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);

        FixedBackOff backOff = new FixedBackOff(2000L,2);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(backOff);
        errorHandler.setCommitRecovered(false);
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

}
