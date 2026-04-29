package com.example.inventory_service.config;

import com.example.inventory_service.activity.InventoryActivitiesImpl;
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
    private final InventoryActivitiesImpl inventoryActivities;
    @Bean
    public WorkflowServiceStubs workflowServiceStubs(){
        return WorkflowServiceStubs.newLocalServiceStubs();
    }

    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs serviceStubs){
        return WorkflowClient.newInstance(serviceStubs);
    }

    @Bean
    public WorkerFactory workerFactory(WorkflowClient client){
        WorkerFactory factory=WorkerFactory.newInstance(client);
        Worker worker = factory.newWorker("INVENTORY_TASK_QUEUE");
        worker.registerActivitiesImplementations(inventoryActivities);
        factory.start();
        return factory;
    }
}
