package com.cerner.fsi.oen.dao;

import javax.sql.DataSource;

import org.springframework.batch.item.database.support.DataFieldMaxValueIncrementerFactory;
import org.springframework.batch.item.database.support.DefaultDataFieldMaxValueIncrementerFactory;
import org.springframework.jdbc.support.incrementer.DataFieldMaxValueIncrementer;

public class OenIncrementerFactoryImpl implements OenIncrementerFactory
{
   private static final String TYPE_NONE = "NONE";

   private String incrementerType;

   private DataFieldMaxValueIncrementerFactory factory;

   public OenIncrementerFactoryImpl(DataSource dataSource, String incrementerType)
   {
      this.incrementerType = incrementerType;
      factory = new DefaultDataFieldMaxValueIncrementerFactory(dataSource)
      {
         public DataFieldMaxValueIncrementer getIncrementer(String incrementerType, String incrementerName)
         {
            return TYPE_NONE.equalsIgnoreCase(incrementerType) ? null : super.getIncrementer(incrementerType, incrementerName);
         }

         public boolean isSupportedIncrementerType(String incrementerType)
         {
            return TYPE_NONE.equalsIgnoreCase(incrementerType) || super.isSupportedIncrementerType(incrementerType);
         }

         public String[] getSupportedIncrementerTypes()
         {
            String[] types = super.getSupportedIncrementerTypes();
            String[] newTypes = new String[types.length + 1];
            newTypes[0] = TYPE_NONE;
            for (int i = 1; i < newTypes.length; i++)
            {
               newTypes[i] = types[i - 1];
            }

            return newTypes;
         }
      };

   }

   public Incrementer createIncrementer(String incrementerName)
   {
      return new Incrementer(factory.getIncrementer(incrementerType, incrementerName), incrementerType, incrementerName);
   }
}
