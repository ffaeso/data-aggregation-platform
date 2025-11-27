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
    scheduler.setVirtualThreads(true);
    scheduler.setPoolSize(4);
    scheduler.setThreadNamePrefix("bg-task-");

    // graceful shutdown
    scheduler.setAwaitTerminationSeconds(300);
    scheduler.setWaitForTasksToCompleteOnShutdown(true);

    scheduler.initialize();

    taskRegistrar.setTaskScheduler(scheduler);
  }
}
