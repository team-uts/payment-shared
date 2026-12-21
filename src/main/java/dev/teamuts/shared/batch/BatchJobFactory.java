package dev.teamuts.shared.batch;

import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.ChunkOrientedStepBuilder;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.builder.TaskletStepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.transaction.PlatformTransactionManager;

public class BatchJobFactory {
  private final JobRepository jobRepository;
  private final PlatformTransactionManager transactionManager;

  public BatchJobFactory(
      JobRepository jobRepository, PlatformTransactionManager transactionManager) {
    this.jobRepository = jobRepository;
    this.transactionManager = transactionManager;
  }

  public JobBuilder job(String jobName) {
    return new JobBuilder(jobName, jobRepository);
  }

  public TaskletStepBuilder tasklet(String stepName, Tasklet tasklet) {
    return new StepBuilder(stepName, jobRepository).tasklet(tasklet, transactionManager);
  }

  public <I, O> ChunkOrientedStepBuilder<I, O> chunk(String stepName, int chunkSize) {
    return new StepBuilder(stepName, jobRepository)
        .<I, O>chunk(chunkSize)
        .transactionManager(transactionManager);
  }
}
