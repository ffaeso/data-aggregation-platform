package com.fd.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.SimpleAsyncTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

@Configuration
@EnableScheduling
public class TaskSchedulerConfig implements SchedulingConfigurer {

  @Override
  public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
    SimpleAsyncTaskScheduler scheduler = new SimpleAsyncTaskScheduler();

    // thread pool configuration
    scheduler.setVirtualThreads(true);
    scheduler.setThreadNamePrefix("scheduled-task-");

    // graceful shutdown (allow background tasks to finish)
    // wait up to 5 minutes for tasks to complete
    // 5 minutes in milliseconds
    scheduler.setTaskTerminationTimeout(300_000);

    taskRegistrar.setTaskScheduler(scheduler);
  }
}
