package com.cerner.fsi.oen.plugin.connection.file.pointer.dao.data;

import java.math.BigDecimal;

public class FilePointerDo
{
   public static final String SEQUENCE_NAME = "reference_seq";

   private Long id;

   private BigDecimal propertySetId;

   private String file;

   private long position;

   private String endpointName;

   public FilePointerDo(String file, long position, String endpointName)
   {
      this.file = file;
      this.position = position;
      this.endpointName = endpointName;
   }

   public FilePointerDo()
   {
   }

   public Long getId()
   {
      return id;
   }

   public void setId(Long id)
   {
      this.id = id;
   }

   public BigDecimal getPropertySetId()
   {
      return propertySetId;
   }

   public void setPropertySetId(BigDecimal propertySetId)
   {
      this.propertySetId = propertySetId;
   }

   public String getFile()
   {
      return file;
   }

   public void setFile(String file)
   {
      this.file = file;
   }

   public long getPosition()
   {
      return position;
   }

   public void setPosition(long position)
   {
      this.position = position;
   }

   public String getEndpointName()
   {
      return endpointName;
   }

   public void setEndpointName(String endpointName)
   {
      this.endpointName = endpointName;
   }

   @Override
   public String toString()
   {
      return "[id = " + id + ", propertySetId = " + propertySetId + ", file = " + file + ", position = " + position + "]";
   }
}
