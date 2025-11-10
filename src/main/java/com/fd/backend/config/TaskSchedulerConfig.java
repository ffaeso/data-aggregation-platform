package com.fd.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

@Configuration
@EnableScheduling
public class TaskSchedulerConfig implements SchedulingConfigurer {

  @Override
  public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
    ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();

    // thread pool configuration
    scheduler.setPoolSize(1);
    scheduler.setThreadNamePrefix("scheduled-task-");

    // graceful shutdown (allow background tasks to finish)
    // wait up to 5 minutes for tasks to complete
    scheduler.setWaitForTasksToCompleteOnShutdown(true);
    scheduler.setAwaitTerminationSeconds(300);

    scheduler.initialize();
    taskRegistrar.setTaskScheduler(scheduler);
  }
}
