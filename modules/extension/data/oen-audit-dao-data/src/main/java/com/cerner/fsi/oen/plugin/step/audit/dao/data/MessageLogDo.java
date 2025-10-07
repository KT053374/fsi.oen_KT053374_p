package com.cerner.fsi.oen.plugin.step.audit.dao.data;

import java.io.Serializable;
import java.util.Calendar;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity(name = "MessageLog")
@Table(name = "si_message_log")
public class MessageLogDo implements Serializable
{
   public static final String SEQUENCE_NAME = "reference_seq";

   private static final long serialVersionUID = 2104476979560277443L;

   public MessageLogDo()
   {
   }

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = SEQUENCE_NAME)
   @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
   @Column(name = "si_message_log_id")
   private long messageLogId;

   // Identifier of interface inserting message.
   @Column(name = "interfaceid")
   private long interfaceid;

   // System generated message identifier
   @Column(name = "internal_message_ident")
   private String internalMessageIdent;

   // Indicates weather message body has been compressed.
   @Column(name = "compressing_ind")
   private short compressingInd;

   // Direction of message in relation to the interface inserting row.
   // 0 - not set
   // 1 - Inbound message
   // 2 - Outbound message
   @Column(name = "message_direction_flag")
   private Short messageDirectionFlag;

   // Message identifier from message body
   @Column(name = "message_ident")
   private String messageIdent;

   // Sequence of message in conversation
   @Column(name = "message_sequence")
   private long messageSequence;

   // Size of message as stored on this table
   @Column(name = "message_size")
   private long messageSize;

   // Message that was sent/received
   @Lob
   @Column(name = "message_text")
   @Basic(fetch = FetchType.EAGER)
   private byte[] messageText;

   @Column(name = "updt_id")
   private long updtID;

   @Column(name = "updt_dt_tm")
   private Calendar updtDtTm;

   @Column(name = "updt_task")
   private long updtTask;

   @Column(name = "updt_applctx")
   private long updtApplctx;

   @Column(name = "updt_cnt")
   private long updtCnt;

   @Column(name = "application_name")
   private String applicationName;

   @Column(name = "ack_sequence")
   private int ackSequence;

   @Column(name = "endpoint_uri")
   private String endpointUri;

   public long getMessageLogId()
   {
      return messageLogId;
   }

   public void setMessageLogId(long messageLogId)
   {
      this.messageLogId = messageLogId;
   }

   public long getInterfaceid()
   {
      return interfaceid;
   }

   public void setInterfaceid(long interfaceid)
   {
      this.interfaceid = interfaceid;
   }

   public String getInternalMessageIdent()
   {
      return internalMessageIdent;
   }

   public void setInternalMessageIdent(String internalMessageIdent)
   {
      this.internalMessageIdent = internalMessageIdent;
   }

   public short getMessageDirectionFlag()
   {
      return messageDirectionFlag;
   }

   public void setMessageDirectionFlag(short messageDirectionFlag)
   {
      this.messageDirectionFlag = messageDirectionFlag;
   }

   public String getMessageIdent()
   {
      return messageIdent;
   }

   public void setMessageIdent(String messageIdent)
   {
      this.messageIdent = messageIdent;
   }

   public long getMessageSequence()
   {
      return messageSequence;
   }

   public void setMessageSequence(long messageSequence)
   {
      this.messageSequence = messageSequence;
   }

   public long getMessageSize()
   {
      return messageSize;
   }

   public void setMessageSize(long messageSize)
   {
      this.messageSize = messageSize;
   }

   public byte[] getMessageText()
   {
      return messageText;
   }

   public void setMessageText(byte[] messageText)
   {
      this.messageText = messageText;
   }

   public short getCompressingInd()
   {
      return compressingInd;
   }

   public void setCompressingInd(short compressingInd)
   {
      this.compressingInd = compressingInd;
   }

   public Calendar getUpdtDtTm()
   {
      return updtDtTm;
   }

   public void setUpdtDtTm(Calendar updtDtTm)
   {
      this.updtDtTm = updtDtTm;
   }

   public long getUpdtID()
   {
      return updtID;
   }

   public void setUpdtID(long updtID)
   {
      this.updtID = updtID;
   }

   public long getUpdtTask()
   {
      return updtTask;
   }

   public void setUpdtTask(long updtTask)
   {
      this.updtTask = updtTask;
   }

   public long getUpdtApplctx()
   {
      return updtApplctx;
   }

   public void setUpdtApplctx(long updtApplctx)
   {
      this.updtApplctx = updtApplctx;
   }

   public long getUpdtCnt()
   {
      return updtCnt;
   }

   public void setUpdtCnt(long updtCnt)
   {
      this.updtCnt = updtCnt;
   }

   public String getApplicationName()
   {
      return applicationName;
   }

   public void setApplicationName(String applicationName)
   {
      this.applicationName = applicationName;
   }

   public int getAckSequence()
   {
      return ackSequence;
   }

   public void setAckSequence(int ackSequence)
   {
      this.ackSequence = ackSequence;
   }

   public String getEndpointUri()
   {
      return endpointUri;
   }

   public void setEndpointUri(String endpointUri)
   {
      this.endpointUri = endpointUri;
   }
}