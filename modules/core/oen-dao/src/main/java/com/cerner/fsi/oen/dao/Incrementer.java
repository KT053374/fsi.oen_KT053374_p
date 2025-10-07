package com.cerner.fsi.oen.dao;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.support.incrementer.DataFieldMaxValueIncrementer;

public class Incrementer
{
   private final String incrementerType;

   private final String incrementerName;

   private final DataFieldMaxValueIncrementer incrementer;

   protected Incrementer(DataFieldMaxValueIncrementer incrementer, String incrementerType, String incrementerName)
   {
      this.incrementerType = incrementerType;
      this.incrementerName = incrementerName;
      this.incrementer = incrementer;
   }

   public Number executeInsert(SimpleJdbcInsert insertStatement, String primaryKeyColumn, MapSqlParameterSource parameterSource)
   {
      Number id = increment();

      if (id != null)
      {
         parameterSource.addValue(primaryKeyColumn, id);
         insertStatement.execute(parameterSource);
      }
      else
      {
         if (!insertStatement.isCompiled())
         {
            insertStatement.usingGeneratedKeyColumns(primaryKeyColumn);
         }

         id = insertStatement.executeAndReturnKey(parameterSource);
      }

      return id;
   }

   public Number increment()
   {
      return incrementer != null ? incrementer.nextLongValue() : null;
   }

   public String getIncrementerType()
   {
      return incrementerType;
   }

   public String getIncrementerName()
   {
      return incrementerName;
   }
}
