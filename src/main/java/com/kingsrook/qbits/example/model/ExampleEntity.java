/*
 * Copyright (c) 2022-2025 QRunIO, LLC
 * SPDX-License-Identifier: Apache-2.0
 */

package com.kingsrook.qbits.example.model;

import com.kingsrook.qqq.backend.core.model.data.QField;
import com.kingsrook.qqq.backend.core.model.data.QRecordEntity;
import com.kingsrook.qqq.backend.core.model.metadata.producers.annotations.QMetaDataProducingEntity;


/*******************************************************************************
 ** Example entity demonstrating Data QBit patterns.
 **
 ** Key features:
 ** - Natural key field (code) for upsert matching
 ** - isActive field for soft deletes during sync
 ** - PossibleValueSource auto-generation
 *******************************************************************************/
@QMetaDataProducingEntity(produceTableMetaData = true, producePossibleValueSource = true)
public class ExampleEntity extends QRecordEntity
{
   public static final String TABLE_NAME = "exampleEntity";

   @QField(isPrimaryKey = true)
   private Integer id;

   @QField(isRequired = true, maxLength = 10)
   private String code;  // Natural key for upsert

   @QField(isRequired = true, maxLength = 100)
   private String name;

   @QField(maxLength = 500)
   private String description;

   @QField
   private Boolean isActive = true;  // Soft delete flag



   /*******************************************************************************
    ** Getter for id
    *******************************************************************************/
   public Integer getId()
   {
      return id;
   }

   /*******************************************************************************
    ** Set the id value when QQQ populates the record.
    *******************************************************************************/
   public void setId(Integer id)
   {
      this.id = id;
   }



   /*******************************************************************************
    ** Fluent setter for id
    *******************************************************************************/
   public ExampleEntity withId(Integer id)
   {
      this.id = id;
      return this;
   }



   /*******************************************************************************
    ** Getter for code
    *******************************************************************************/
   public String getCode()
   {
      return code;
   }

   /*******************************************************************************
    ** Set the code value when QQQ populates the record.
    *******************************************************************************/
   public void setCode(String code)
   {
      this.code = code;
   }



   /*******************************************************************************
    ** Fluent setter for code
    *******************************************************************************/
   public ExampleEntity withCode(String code)
   {
      this.code = code;
      return this;
   }



   /*******************************************************************************
    ** Getter for name
    *******************************************************************************/
   public String getName()
   {
      return name;
   }

   /*******************************************************************************
    ** Set the name value when QQQ populates the record.
    *******************************************************************************/
   public void setName(String name)
   {
      this.name = name;
   }



   /*******************************************************************************
    ** Fluent setter for name
    *******************************************************************************/
   public ExampleEntity withName(String name)
   {
      this.name = name;
      return this;
   }



   /*******************************************************************************
    ** Getter for description
    *******************************************************************************/
   public String getDescription()
   {
      return description;
   }

   /*******************************************************************************
    ** Set the description value when QQQ populates the record.
    *******************************************************************************/
   public void setDescription(String description)
   {
      this.description = description;
   }



   /*******************************************************************************
    ** Fluent setter for description
    *******************************************************************************/
   public ExampleEntity withDescription(String description)
   {
      this.description = description;
      return this;
   }



   /*******************************************************************************
    ** Getter for isActive
    *******************************************************************************/
   public Boolean getIsActive()
   {
      return isActive;
   }

   /*******************************************************************************
    ** Set the isActive value when QQQ populates the record.
    *******************************************************************************/
   public void setIsActive(Boolean isActive)
   {
      this.isActive = isActive;
   }



   /*******************************************************************************
    ** Fluent setter for isActive
    *******************************************************************************/
   public ExampleEntity withIsActive(Boolean isActive)
   {
      this.isActive = isActive;
      return this;
   }
}
