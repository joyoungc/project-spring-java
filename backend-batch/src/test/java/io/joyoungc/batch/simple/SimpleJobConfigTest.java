package io.joyoungc.batch.simple;

import io.joyoungc.batch.ServerBatchIntegrationTest;
import io.joyoungc.batch.simplejob.SimpleJobConfig;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;


@SpringJUnitConfig(SimpleJobConfig.class)
class SimpleJobConfigTest extends ServerBatchIntegrationTest {

    @Autowired
    JobOperatorTestUtils jobOperatorTestUtils;

    @Test
    void execute_SimpleJob() throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("name", "it's me")
                .addLong("age", 40L)
                .toJobParameters();
        jobOperatorTestUtils.startJob(jobParameters);
    }

}