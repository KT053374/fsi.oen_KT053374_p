package com.cerner.fsi.oen.test.core;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class OenCoreMultipleMessagesTest extends BaseOenCoreTest
{
   protected static int DEFAULT_NUMBER_OF_MESSAGES = 5;

   @Override
   protected int getNumberOfCountDownMessages()
   {
      return DEFAULT_NUMBER_OF_MESSAGES;
   }

   @Before
   @Override
   public void setUp() throws Exception
   {
      super.setUp();
   }

   @Override
   @After
   public void tearDown() throws Exception
   {
      super.tearDown();

      countDownLatch = null;
   }

   @Test
   public void testMultipleMessagesNoAcksTransactionsDisabled() throws Exception
   {
      testMessages(false, false);

      assertMessages();
   }

   @Test
   public void testMultipleMessagesWithAcksTransactionsDisabled() throws Exception
   {
      testMessages(true, false);

      assertMessages();
      assertAcks(sourceConnection1);
      assertAcks(destinationConnection1);
   }

   @Test
   public void testMultipleMessagesNoAcksTransactionsEnabled() throws Exception
   {
      testMessages(false, true);

      assertMessages();
   }

   @Test
   public void testMultipleMessagesWithAcksTransactionsEnabled() throws Exception
   {
      testMessages(true, true);

      assertMessages();
      assertAcks(sourceConnection1);
      assertAcks(destinationConnection1);
   }

   protected void testMessages(final boolean acksEnabled, final boolean transactionsEnabled) throws Exception
   {
      sourceEndpoint1.getEndpointProperties().setAcknowledgmentDriven(acksEnabled);
      destinationEndpoint1.getEndpointProperties().setAcknowledgmentDriven(acksEnabled);

      sourceConnection1.getConnectionProperties().setTransactionsEnabled(transactionsEnabled);
      destinationConnection1.getConnectionProperties().setTransactionsEnabled(transactionsEnabled);

      countDownMessages();
   }
}
