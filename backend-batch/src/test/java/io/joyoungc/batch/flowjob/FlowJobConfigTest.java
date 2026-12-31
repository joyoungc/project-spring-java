package io.joyoungc.batch.flowjob;

import io.joyoungc.batch.ServerBatchIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;


@SpringJUnitConfig(FlowJobConfig.class)
class FlowJobConfigTest extends ServerBatchIntegrationTest {

    @Autowired
    JobOperatorTestUtils jobOperatorTestUtils;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void execute_FlowJob_with_JobStop_is_false() throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("isJobStop", Boolean.FALSE.toString())
                .toJobParameters();
        JobExecution jobExecution = jobOperatorTestUtils.startJob(jobParameters);
        assertThat(jobExecution.getExitStatus()).isEqualTo(ExitStatus.COMPLETED);
        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
    }

    @Test
    void execute_FlowJob_with_JobStop_is_true() throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("isJobStop", Boolean.TRUE.toString())
                .toJobParameters();
        JobExecution jobExecution = jobOperatorTestUtils.startJob(jobParameters);
        assertThat(jobExecution.getExitStatus()).isEqualTo(ExitStatus.STOPPED);
        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.STOPPED);
    }

    @Test
    void execution_history_is_stored_in_database() throws Exception {
        JobExecution jobExecution = jobOperatorTestUtils.startJob(new JobParametersBuilder()
                .addString("isJobStop", Boolean.FALSE.toString())
                .addString("testCase", "history")
                .toJobParameters());

        String status = jdbcTemplate.queryForObject(
                "select status from BATCH_JOB_EXECUTION where job_execution_id = ?", String.class, jobExecution.getId());
        assertThat(status).isEqualTo(BatchStatus.COMPLETED.name());
    }

}
