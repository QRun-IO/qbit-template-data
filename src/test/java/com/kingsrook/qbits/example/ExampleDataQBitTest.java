/*
 * Copyright (c) 2022-2025 QRunIO, LLC
 * SPDX-License-Identifier: Apache-2.0
 */

package com.kingsrook.qbits.example;


import com.kingsrook.qqq.backend.core.actions.customizers.QCodeLoader;
import com.kingsrook.qqq.backend.core.actions.processes.BackendStep;
import com.kingsrook.qqq.backend.core.context.QContext;
import com.kingsrook.qqq.backend.core.exceptions.QException;
import com.kingsrook.qqq.backend.core.instances.QInstanceValidator;
import com.kingsrook.qqq.backend.core.model.actions.processes.RunBackendStepInput;
import com.kingsrook.qqq.backend.core.model.actions.processes.RunBackendStepOutput;
import com.kingsrook.qqq.backend.core.model.metadata.QAuthenticationType;
import com.kingsrook.qqq.backend.core.model.metadata.QInstance;
import com.kingsrook.qqq.backend.core.model.metadata.authentication.QAuthenticationMetaData;
import com.kingsrook.qqq.backend.core.model.session.QSession;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


/*******************************************************************************
 ** Exercise the example as a host application would.
 *******************************************************************************/
class ExampleDataQBitTest
{
   /*******************************************************************************
    ** Register the example and verify the version reported to the host.
    *******************************************************************************/
   @Test
   void registersWithHost() throws Exception
   {
      QInstance instance = new QInstance().withInstanceDefaultAuthentication(
         new QAuthenticationMetaData().withName("test").withType(QAuthenticationType.FULLY_ANONYMOUS));
      instance.addBackend(new com.kingsrook.qqq.backend.core.model.metadata.QBackendMetaData()
         .withName("test").withBackendType(com.kingsrook.qqq.backend.core.modules.backend.implementations.memory.MemoryBackendModule.class));
      var config = new ExampleDataQBitConfig().withBackendName("test");
      new ExampleDataQBitProducer().withConfig(config).produce(instance, "demo");
      new QInstanceValidator().validate(instance);
      assertThat(instance.getQBits()).hasSize(1);
      var identity = instance.getQBits().values().iterator().next();
      assertThat(identity.getVersion()).isNotBlank().isEqualTo(System.getProperty("qbit.artifactVersion"));
      assertThat(instance.getTable("exampleEntity").getBackendName()).isEqualTo("test");
      assertThat(instance.getTable("exampleChildEntity").getBackendName()).isEqualTo("test");
   }


   /*******************************************************************************
    ** Invalid configuration must not leave a partially installed QBit.
    *******************************************************************************/
   @Test
   void rejectsInvalidConfiguration()
   {
      QInstance instance = new QInstance();
      var producer = new ExampleDataQBitProducer().withConfig(new ExampleDataQBitConfig());
      assertThatThrownBy(() -> producer.produce(instance, "demo")).isInstanceOf(QException.class);
      assertThat(instance.getQBits()).isEmpty();
   }


   /*******************************************************************************
    ** Prefix both the table and its lookup. Disabled entities must register neither.
    *******************************************************************************/
   @Test
   void scopesTableAndLookupTogether() throws Exception
   {
      QInstance instance = new QInstance().withInstanceDefaultAuthentication(
         new QAuthenticationMetaData().withName("test").withType(QAuthenticationType.FULLY_ANONYMOUS));
      instance.addBackend(new com.kingsrook.qqq.backend.core.model.metadata.QBackendMetaData()
         .withName("test").withBackendType(com.kingsrook.qqq.backend.core.modules.backend.implementations.memory.MemoryBackendModule.class));
      var config = new ExampleDataQBitConfig().withBackendName("test").withTableNamePrefix("demo").withEnableExampleChildEntity(false);
      new ExampleDataQBitProducer().withConfig(config).produce(instance, "demo");
      new QInstanceValidator().validate(instance);
      assertThat(instance.getTable("demo_exampleEntity")).isNotNull();
      assertThat(instance.getPossibleValueSource("demo_exampleEntity").getTableName()).isEqualTo("demo_exampleEntity");
      assertThat(instance.getTable("demo_exampleChildEntity")).isNull();
      assertThat(instance.getPossibleValueSource("demo_exampleChildEntity")).isNull();
      assertThat(instance.getTable("exampleEntity")).isNull();
   }


   /*******************************************************************************
    ** Execute the step selected by the registered process on a prefixed table.
    *******************************************************************************/
   @Test
   void runRegisteredStep() throws Exception
   {
      QInstance instance = new QInstance().withInstanceDefaultAuthentication(
         new QAuthenticationMetaData().withName("test").withType(QAuthenticationType.FULLY_ANONYMOUS));
      instance.addBackend(new com.kingsrook.qqq.backend.core.model.metadata.QBackendMetaData()
         .withName("test").withBackendType(com.kingsrook.qqq.backend.core.modules.backend.implementations.memory.MemoryBackendModule.class));
      var config = new ExampleDataQBitConfig().withBackendName("test").withTableNamePrefix("demo").withEnableExampleChildEntity(false);
      new ExampleDataQBitProducer().withConfig(config).produce(instance, "demo");
      new QInstanceValidator().validate(instance);
      QContext.init(instance, new QSession());
      try
      {
         var process = instance.getProcess("exampleDataSyncProcess");
         assertThat(process.getTableName()).isEqualTo("demo_exampleEntity");
         var step = QCodeLoader.getAdHoc(BackendStep.class, process.getBackendStep("sync").getCode());
         for(int attempt = 0; attempt < 2; attempt++)
         {
            step.run(new RunBackendStepInput().withProcessName(process.getName()), new RunBackendStepOutput());
            var query = new com.kingsrook.qqq.backend.core.model.actions.tables.query.QueryInput(process.getTableName());
            var rows = new com.kingsrook.qqq.backend.core.actions.tables.QueryAction().execute(query).getRecords();
            assertThat(rows).extracting(row -> row.getValueString("code")).containsExactlyInAnyOrder("EX1", "EX2", "EX3");
         }
      }
      finally
      {
         QContext.clear();
      }
   }
}
