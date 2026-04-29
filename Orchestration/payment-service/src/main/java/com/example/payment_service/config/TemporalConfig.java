package com.example.payment_service.config;

import com.example.payment_service.activity.PaymentActivitiesImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class TemporalConfig {
    private final PaymentActivitiesImpl paymentActivities;

    @Bean
    public WorkflowServiceStubs workflowServiceStubs(){
        return WorkflowServiceStubs.newLocalServiceStubs();
    }

    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs serviceStubs){
        return WorkflowClient.newInstance(serviceStubs);
    }

    @Bean
    public WorkerFactory workerFactory(WorkflowClient workflowClient){
        WorkerFactory workerFactory=WorkerFactory.newInstance(workflowClient);
        Worker worker = workerFactory.newWorker("PAYMENT_TASK_QUEUE");
        worker.registerActivitiesImplementations(paymentActivities);

        workerFactory.start();
        return workerFactory;
    }

}
