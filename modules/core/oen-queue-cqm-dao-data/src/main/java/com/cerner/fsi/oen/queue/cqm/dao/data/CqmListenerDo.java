package com.cerner.fsi.oen.queue.cqm.dao.data;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.cerner.fsi.oen.common.util.LaunchParametersUtil;
import com.cerner.fsi.oen.queue.dao.data.ListenerDo;

@Entity(name = "CqmListener")
@Table(name = "cqm_listener_config")
@NamedQueries(@NamedQuery(name = "findCqmListenerByAlias", query = "select l from CqmListener l where l.listenerAlias = :alias and l.applicationName = :applicationName"))
@Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
public class CqmListenerDo implements ListenerDo
{
   public static final String SEQUENCE_NAME = "cqm_listener_id_seq";

   private static final String LISTENER_PROPERTY_COMPRESSION_CHUNK_SIZE = "chunk";

   private static final String LISTENER_PROPERTY_COMPRESSION_LEVEL = "level";

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = SEQUENCE_NAME)
   @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
   @Column(name = "listener_id")
   private long listenerId;

   @Column(name = "application_name")
   private String applicationName;

   @Column(name = "listener_alias")
   private String listenerAlias;

   @Column(name = "listener_trigger_table_ext")
   private String listenerTriggerTableExt;

   @Column(name = "listener_image_name")
   private String listenerImageName;

   @Column(name = "listener_image_options")
   private String listenerImageOptions;

   @Transient
   private final Map<String, String> listenerImageOptionsMap = new HashMap<String, String>(3);

   @Column(name = "comm_params")
   private String commParams;

   @Column(name = "create_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar createDtTm;

   @Column(name = "updt_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar updtDtTm;

   @Column(name = "updt_id")
   private long updtId;

   @Column(name = "updt_task")
   private int updtTask;

   @Column(name = "updt_cnt")
   private int updtCnt;

   @Column(name = "updt_applctx")
   private long updtApplctx;

   @Override
   public long getListenerId()
   {
      return listenerId;
   }

   @Override
   public void setListenerId(long listenerId)
   {
      this.listenerId = listenerId;
   }

   public String getApplicationName()
   {
      return applicationName;
   }

   public void setApplicationName(String applicationName)
   {
      this.applicationName = applicationName;
   }

   @Override
   public String getListenerAlias()
   {
      return listenerAlias;
   }

   @Override
   public void setListenerAlias(String listenerAlias)
   {
      this.listenerAlias = listenerAlias;
   }

   public String getListenerTriggerTableExt()
   {
      return listenerTriggerTableExt;
   }

   public void setListenerTriggerTableExt(String listenerTriggerTableExt)
   {
      this.listenerTriggerTableExt = listenerTriggerTableExt;
   }

   public String getListenerImageName()
   {
      return listenerImageName;
   }

   public void setListenerImageName(String listenerImageName)
   {
      this.listenerImageName = listenerImageName;
   }

   public String getListenerImageOptions()
   {
      if (listenerImageOptions == null)
      {
         listenerImageOptions = LaunchParametersUtil.toString(listenerImageOptionsMap);
      }
      return listenerImageOptions;
   }

   public void setListenerImageOptions(String listenerImageOptions)
   {
      this.listenerImageOptions = listenerImageOptions;
      listenerImageOptionsMap.clear();
      listenerImageOptionsMap.putAll(LaunchParametersUtil.toMap(listenerImageOptions));
   }

   public String getCommParams()
   {
      return commParams;
   }

   public void setCommParams(String commParams)
   {
      this.commParams = commParams;
   }

   public Calendar getCreateDtTm()
   {
      return createDtTm;
   }

   public void setCreateDtTm(Calendar createDtTm)
   {
      this.createDtTm = createDtTm;
   }

   public Calendar getUpdtDtTm()
   {
      return updtDtTm;
   }

   public void setUpdtDtTm(Calendar updtDtTm)
   {
      this.updtDtTm = updtDtTm;
   }

   public long getUpdtId()
   {
      return updtId;
   }

   public void setUpdtId(long updtId)
   {
      this.updtId = updtId;
   }

   public int getUpdtTask()
   {
      return updtTask;
   }

   public void setUpdtTask(int updtTask)
   {
      this.updtTask = updtTask;
   }

   public int getUpdtCnt()
   {
      return updtCnt;
   }

   public void setUpdtCnt(int updtCnt)
   {
      this.updtCnt = updtCnt;
   }

   public long getUpdtApplCtx()
   {
      return updtApplctx;
   }

   public void setUpdtApplCtx(long updtApplCtx)
   {
      this.updtApplctx = updtApplCtx;
   }

   @Override
   public int getCompressionLevel()
   {
      String compressionLevel = listenerImageOptionsMap.get(LISTENER_PROPERTY_COMPRESSION_LEVEL);
      if (compressionLevel != null)
      {
         try
         {
            return Integer.parseInt(compressionLevel);
         }
         catch (NumberFormatException e)
         {
         }
      }
      return -1;
   }

   @Override
   public void setCompressionLevel(int compressionLevel)
   {
      listenerImageOptionsMap.put(LISTENER_PROPERTY_COMPRESSION_LEVEL, String.valueOf(compressionLevel));
      listenerImageOptions = null;
   }

   @Override
   public int getChunkSize()
   {
      String chunkSize = listenerImageOptionsMap.get(LISTENER_PROPERTY_COMPRESSION_CHUNK_SIZE);
      if (chunkSize != null)
      {
         try
         {
            return Integer.parseInt(chunkSize);
         }
         catch (NumberFormatException e)
         {
         }
      }
      return -1;
   }

   @Override
   public void setChunkSize(int chunkSize)
   {
      listenerImageOptionsMap.put(LISTENER_PROPERTY_COMPRESSION_CHUNK_SIZE, String.valueOf(chunkSize));
      listenerImageOptions = null;
   }

   @Override
   public String getListenerProperty(String key)
   {
      return listenerImageOptionsMap.get(key);
   }

   @Override
   public void setListenerProperty(String key, String value)
   {
      listenerImageOptions = null;
      listenerImageOptionsMap.put(key, value);
   }

   @Override
   public String toString()
   {
      return "CqmListenerDo [listenerId=" + listenerId + ", applicationName=" + applicationName + ", listenerAlias="
            + listenerAlias + ", listenerTriggerTableExt=" + listenerTriggerTableExt + ", listenerImageName=" + listenerImageName
            + ", listenerImageOptions=" + listenerImageOptions + ", listenerImageOptionsMap=" + listenerImageOptionsMap
            + ", commParams=" + commParams + ", createDtTm=" + createDtTm + ", updtDtTm=" + updtDtTm + ", updtId=" + updtId
            + ", updtTask=" + updtTask + ", updtCnt=" + updtCnt + ", updtApplctx=" + updtApplctx + "]";
   }

}
