package com.example.order_orchestrator.config;

import com.example.order_orchestrator.activity.OrderActivitiesImpl;
import com.example.order_orchestrator.workflow.OrderWorkflow;
import com.example.order_orchestrator.workflow.OrderWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TemporalConfig {
    private final OrderActivitiesImpl orderActivities;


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
        WorkerFactory factory = WorkerFactory.newInstance(client);
        Worker worker = factory.newWorker("ORDER_TASK_QUEUE");
        worker.registerActivitiesImplementations(orderActivities);
        worker.registerWorkflowImplementationTypes(OrderWorkflowImpl.class);
        factory.start();
        return factory;
    }
}
