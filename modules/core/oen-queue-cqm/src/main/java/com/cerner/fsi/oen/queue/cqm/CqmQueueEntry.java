package com.cerner.fsi.oen.queue.cqm;

import com.cerner.fsi.oen.queue.model.BaseQueueEntry;

public class CqmQueueEntry extends BaseQueueEntry
{
   private static final long serialVersionUID = 3772546931522307076L;

   private long createTime;

   private String queueClass;

   private String queueType;

   private String queueSubtype;

   private String queueSubtypeDetail;

   private int splitIndex;

   private int splitCount;

   private String contributorRefNum;
   
   private long dequeueTime;

   public CqmQueueEntry()
   {
   }

   public byte[] getPayloadBytes()
   {
      return (byte[]) getPayload();
   }

   public long getCreateTime()
   {
      return createTime;
   }
   
   public void setCreateTime(long createTime)
   {
      this.createTime = createTime;
   }

   public String getQueueClass()
   {
      return queueClass;
   }

   public void setQueueClass(String queueClass)
   {
      this.queueClass = queueClass;
   }

   public String getQueueType()
   {
      return queueType;
   }

   public void setQueueType(String queueType)
   {
      this.queueType = queueType;
   }

   public String getQueueSubtype()
   {
      return queueSubtype;
   }

   public void setQueueSubtype(String queueSubtype)
   {
      this.queueSubtype = queueSubtype;
   }

   public String getQueueSubtypeDetail()
   {
      return queueSubtypeDetail;
   }

   public void setQueueSubtypeDetail(String queueSubtypeDetail)
   {
      this.queueSubtypeDetail = queueSubtypeDetail;
   }

   public int getSplitIndex()
   {
      return splitIndex;
   }

   public void setSplitIndex(int splitIndex)
   {
      this.splitIndex = splitIndex;
   }

   public int getSplitCount()
   {
      return splitCount;
   }

   public void setSplitCount(int splitCount)
   {
      this.splitCount = splitCount;
   }

   public String getContributorRefNum()
   {
      return contributorRefNum;
   }

   public void setContributorRefNum(String contributorRefNum)
   {
      this.contributorRefNum = contributorRefNum;
   }
   
   public long getDequeueTime()
   {
      return this.dequeueTime;
   }
   
   public void setDequeueTime(long dequeueTime)
   {
      this.dequeueTime = dequeueTime;
   }
}
