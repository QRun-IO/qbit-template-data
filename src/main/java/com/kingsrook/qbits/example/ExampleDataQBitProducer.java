/*
 * Copyright (c) 2022-2025 QRunIO, LLC
 * SPDX-License-Identifier: Apache-2.0
 */

package com.kingsrook.qbits.example;

import java.util.List;
import com.kingsrook.qqq.backend.core.exceptions.QException;
import com.kingsrook.qqq.backend.core.model.metadata.MetaDataProducerHelper;
import com.kingsrook.qqq.backend.core.model.metadata.MetaDataProducerInterface;
import com.kingsrook.qqq.backend.core.model.metadata.MetaDataProducerOutput;
import com.kingsrook.qqq.backend.core.model.metadata.QInstance;
import com.kingsrook.qqq.backend.core.model.metadata.qbits.QBitMetaData;
import com.kingsrook.qqq.backend.core.model.metadata.qbits.QBitProducer;
import com.kingsrook.qqq.backend.core.model.metadata.qbits.SourceQBitAware;
import com.kingsrook.qqq.backend.core.model.metadata.tables.QTableMetaData;


/*******************************************************************************
 ** Producer class for the Example Data QBit.
 **
 ** Handles table prefixing and scope tracking for multi-instance support.
 *******************************************************************************/
public class ExampleDataQBitProducer implements QBitProducer
{
   public static final String GROUP_ID    = "com.kingsrook.qbits";
   public static final String ARTIFACT_ID = "qbit-example-data";
   public static final String VERSION     = loadVersion();

   /*******************************************************************************
    ** Keep the installed version consistent with the Maven project.
    *******************************************************************************/
   private static String loadVersion()
   {
      try(var input = ExampleDataQBitProducer.class.getResourceAsStream("/example-data.properties"))
      {
         if(input == null)
         {
            throw new IllegalStateException("Missing example-data.properties. Build the template with Maven.");
         }
         var properties = new java.util.Properties();
         properties.load(input);
         String version = properties.getProperty("version");
         if(version == null || version.isBlank() || version.contains("${"))
         {
            throw new IllegalStateException("Missing or unfiltered Maven version");
         }
         return (version);
      }
      catch(java.io.IOException e)
      {
         throw new IllegalStateException("Cannot read example-data.properties", e);
      }
   }


   private ExampleDataQBitConfig config;



   /*******************************************************************************
    ** Produce this QBit into the given QInstance.
    *******************************************************************************/
   @Override
   public void produce(QInstance qInstance, String namespace) throws QException
   {
      if(config == null)
      {
         throw new QException("Supply an ExampleDataQBitConfig using withConfig");
      }
      var errors = new java.util.ArrayList<String>();
      config.validate(qInstance, errors);
      if(!errors.isEmpty())
      {
         throw new QException("Configuration errors: " + String.join(", ", errors));
      }

      QBitMetaData qBitMetaData = new QBitMetaData()
         .withGroupId(GROUP_ID)
         .withArtifactId(ARTIFACT_ID)
         .withVersion(VERSION)
         .withNamespace(namespace)
         .withConfig(config);

      qInstance.addQBit(qBitMetaData);

      ///////////////////////////////////////////
      // Discover producers in this package   //
      ///////////////////////////////////////////
      List<MetaDataProducerInterface<?>> producers =
         MetaDataProducerHelper.findProducers(getClass().getPackageName());

      ///////////////////////////////////////////
      // Produce each with prefix and scope   //
      ///////////////////////////////////////////
      for(MetaDataProducerInterface<?> producer : producers)
      {
         Class<?> source = producer.getSourceClass();
         if((source == com.kingsrook.qbits.example.model.ExampleEntity.class && !Boolean.TRUE.equals(config.getEnableExampleEntity()))
            || (source == com.kingsrook.qbits.example.model.ExampleChildEntity.class && !Boolean.TRUE.equals(config.getEnableExampleChildEntity())))
         {
            continue;
         }
         MetaDataProducerOutput output = producer.produce(qInstance);

         // Apply prefix to table names
         if(output instanceof QTableMetaData table)
         {
            String prefixedName = config.applyPrefix(table.getName());
            table.setName(prefixedName);
            table.setBackendName(config.getBackendName());
         }
         else if(output instanceof com.kingsrook.qqq.backend.core.model.metadata.possiblevalues.QPossibleValueSource choices
            && choices.getTableName() != null && choices.getTableName().equals(choices.getName()))
         {
            String tableName = config.applyPrefix(choices.getTableName());
            choices.setName(tableName);
            choices.setTableName(tableName);
         }

         if(output instanceof com.kingsrook.qqq.backend.core.model.metadata.processes.QProcessMetaData process
            && process.getTableName() != null)
         {
            if(!config.getEnabledTableNames().contains(process.getTableName()))
            {
               continue;
            }
            process.setTableName(config.applyPrefix(process.getTableName()));
         }

         // Mark scope
         if(output instanceof SourceQBitAware sqa)
         {
            sqa.setSourceQBitName(qBitMetaData.getName());
         }

         output.addSelfToInstance(qInstance);
      }
   }



   /*******************************************************************************
    ** Fluent setter for config
    *******************************************************************************/
   public ExampleDataQBitProducer withConfig(ExampleDataQBitConfig config)
   {
      this.config = config;
      return this;
   }
}
