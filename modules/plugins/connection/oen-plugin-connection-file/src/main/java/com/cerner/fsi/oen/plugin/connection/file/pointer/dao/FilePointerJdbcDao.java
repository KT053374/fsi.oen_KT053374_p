package com.cerner.fsi.oen.plugin.connection.file.pointer.dao;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.core.support.JdbcDaoSupport;

import com.cerner.fsi.oen.dao.Incrementer;
import com.cerner.fsi.oen.dao.OenIncrementerFactory;
import com.cerner.fsi.oen.plugin.connection.file.pointer.BaseFilePointer;
import com.cerner.fsi.oen.plugin.connection.file.pointer.dao.data.FilePointerDo;

public class FilePointerJdbcDao extends JdbcDaoSupport implements FilePointerDao
{
   private static final Logger log = LoggerFactory.getLogger(FilePointerJdbcDao.class);
   
   private static final String PROPERTY_NAME = "__filePointer";

   private static final String SQL_FIND_FILE_POINTER_BY_ENDPOINT_NAME =
      "select " +
         "p2.si_oen_property_id," +
         "p1.si_oen_property_id," +
         "p2.property_value_txt " +
      "from si_oen_endpoint e " +
      "join si_oen_property p1 on e.connection_property_id = p1.si_oen_property_id " +
      "left outer join si_oen_property p2 on p1.si_oen_property_id = p2.property_set_id " +
         "and p2.property_name = '" + PROPERTY_NAME + "' " +
      "where e.endpoint_name = ?";
   
   private static final String SQL_UPDATE_FILE_POINTER_BY_PROPERTY_ID =
      "update si_oen_property set property_value_txt = ? where si_oen_property_id = ?";
   
   private static final String SQL_DELETE_FILE_POINTER_BY_PROPERTY_ID =
      "delete from si_oen_property where si_oen_property_id = ?";
   
   private SimpleJdbcInsert insertFilePointer;
   
   private OenIncrementerFactory oenIncrementerFactory;
   
   private Incrementer incrementer;
   
   protected void initDao() throws Exception
   {
      insertFilePointer = new SimpleJdbcInsert(getDataSource())
         .withTableName("si_oen_property");
      
      incrementer = oenIncrementerFactory.createIncrementer(FilePointerDo.SEQUENCE_NAME);
   }

   public FilePointerDo find(String endpointName)
   {
      FilePointerDo filePointerDo;
      try
      {
         filePointerDo = (FilePointerDo) getJdbcTemplate().queryForObject(
            SQL_FIND_FILE_POINTER_BY_ENDPOINT_NAME,
            new Object[] { endpointName },
            new int[] { Types.VARCHAR }, 
            new FilePointerRowMapper(endpointName));
      }
      catch(EmptyResultDataAccessException erdae)
      {
         filePointerDo = null;
      }
      
      if (log.isDebugEnabled())
      {
         log.debug("[filePointerDo = " + filePointerDo + "]");
      }

      return filePointerDo;
   }

   public Number add(FilePointerDo filePointerDo)
   {
      Number propertyId = incrementer.executeInsert(insertFilePointer, "si_oen_property_id", new MapSqlParameterSource()
         .addValue("property_type", "entry")
         .addValue("property_set_id", filePointerDo.getPropertySetId())
         .addValue("property_name", PROPERTY_NAME)
         .addValue("property_value_txt", constructFilePointerInfo(filePointerDo)));
      
      filePointerDo.setId(propertyId.longValue());
      
      return propertyId;      
   }
   
   public void update(FilePointerDo filePointerDo)
   {
      getJdbcTemplate().update(
            SQL_UPDATE_FILE_POINTER_BY_PROPERTY_ID,
            new Object[] {
                  constructFilePointerInfo(filePointerDo),
                  //where
                  filePointerDo.getId()});
   }
   
   public void delete(FilePointerDo filePointerDo)
   {
      getJdbcTemplate().update(
            SQL_DELETE_FILE_POINTER_BY_PROPERTY_ID,
            new Object[] { filePointerDo.getId() });
   }
            
   private static String constructFilePointerInfo(FilePointerDo filePointerDo)
   {
      String file = filePointerDo.getFile();
      String position = String.valueOf(filePointerDo.getPosition());
      
      StringBuilder filePointerInfo = new StringBuilder(file.length() + position.length() + 1);
      filePointerInfo.append(file).append(BaseFilePointer.PART_DELIMITER).append(position);
      
      return filePointerInfo.toString();
   }
   
   private static class FilePointerRowMapper implements RowMapper
   {
      String endpointName;
      
      FilePointerRowMapper(String endpointName)
      {
         this.endpointName = endpointName;
      }
      
      public FilePointerDo mapRow(ResultSet rs, int rowNum) throws SQLException
      {
         FilePointerDo filePointerDo = new FilePointerDo();
         filePointerDo.setId((Long) rs.getObject(1));         
         filePointerDo.setPropertySetId((BigDecimal) rs.getObject(2));
         filePointerDo.setEndpointName(endpointName);
         
         // May not exist; outer-joined.
         String filePointerInfo = rs.getString(3);
         if (filePointerInfo != null)
         {
            // Parse the file pointer info string.
            String[] filePointerParts = filePointerInfo.split(BaseFilePointer.PART_DELIMITER);

            // Must consist of two parts, file and position.
            if (filePointerParts.length != 2)
            {
               throw new IllegalStateException();
            }

            String filePart = filePointerParts[0];
            String positionPart = filePointerParts[1];
            
            filePointerDo.setFile(filePart);
            filePointerDo.setPosition(Long.valueOf(positionPart));
         }

         return filePointerDo;
      }
   }
   
   public void setOenIncrementerFactory(OenIncrementerFactory oenIncrementerFactory)
   {
      this.oenIncrementerFactory = oenIncrementerFactory;
   }
}
