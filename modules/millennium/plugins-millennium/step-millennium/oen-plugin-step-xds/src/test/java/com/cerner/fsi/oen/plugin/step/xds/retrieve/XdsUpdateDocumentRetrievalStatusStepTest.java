package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.document.metadata.SiXDocMetadataDataAccessManager;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-xds-test.xml")
@Ignore
public class XdsUpdateDocumentRetrievalStatusStepTest
{
   private XdsUpdateDocumentRetrievalStatusStep xdsUpdateDocumentRetrievalStatusStep;

   private SiXDocMetadataDataAccessManager siXdocMetadataDataAccessManager;

   @Before public void setUp()
   {
      xdsUpdateDocumentRetrievalStatusStep = new XdsUpdateDocumentRetrievalStatusStep();

      siXdocMetadataDataAccessManager = Mockito.mock(SiXDocMetadataDataAccessManager.class);

      // TODO use Mockito.spy to override the package-access method, getSiXDocMetadataDataAccessManager(String domain) and return the mock.
   }

   /**
    * Submit an {@link XdsProcessEvent} to the {@link XdsUpdateDocumentRetrievalStatusStep} when
    * document retrieval statuses are in a purged state, and the indicator to ignore purged is
    * false. {@link XDSDocument} objects will be refreshed to
    * {@link XDSDocument.DocumentState#PURGED} state.
    *
    * @throws Exception
    */
   @Test public void testUpdateRetrievalStatus_XdsProcessEvent_Purged_NoIgnore() throws Exception
   {
      // TODO Have the mock manager return documents in a purged state.

      XDSRetrieveDocumentSet xdsRetrieveDocumentSet = new XDSRetrieveDocumentSet();
      // TODO add XDSDocument objects to the set; be sure that documents on the set have no state.

      xdsUpdateDocumentRetrievalStatusStep.handle(
            new XdsProcessEvent(new MessageContextTestHelper.FlowMessageContextBuilder().build(), xdsRetrieveDocumentSet));

      // TODO assert the state of the XDSDocument objects was refreshed accordingly.
   }

   /**
    * Submit an {@link XdsProcessEvent} to the {@link XdsUpdateDocumentRetrievalStatusStep} when
    * document retrieval statuses are in a purged state, and the indicator to ignore purged is true.
    * {@link XDSDocument} objects will be refreshed to {@link XDSDocument.DocumentState#QUERIED}
    * state.
    *
    * @throws Exception
    */
   @Test public void testUpdateRetrievalStatus_XdsProcessEvent_Purged_Ignore() throws Exception
   {
      // TODO
   }

   /**
    * Submit an {@link XdsProcessLevelDocumentEvent} to the
    * {@link XdsUpdateDocumentRetrievalStatusStep} when document retrieval statuses are in a purged
    * state, and the indicator to ignore purged is false. {@link XDSDocument} objects will be
    * refreshed to {@link XDSDocument.DocumentState#PURGED} state.
    *
    * @throws Exception
    */
   @Test public void testUpdateRetrievalStatus_XdsProcessLevelDocumentEvent_Purged_NoIgnore() throws Exception
   {
      // TODO
      // for the XdsProcessLevelDocumentEvent, instantiate an anonymous inner class object that implements the interface.
   }

   /**
    * Submit an {@link XdsProcessLevelDocumentEvent} to the
    * {@link XdsUpdateDocumentRetrievalStatusStep} when document retrieval statuses are in a purged
    * state, and the indicator to ignore purged is true. {@link XDSDocument} objects will be
    * refreshed to {@link XDSDocument.DocumentState#QUERIED} state.
    *
    * @throws Exception
    */
   @Test public void testUpdateRetrievalStatus_XdsProcessLevelDocumentEvent_Purged_Ignore() throws Exception
   {
      // TODO
      // for the XdsProcessLevelDocumentEvent, instantiate an anonymous inner class object that implements the interface.
   }

   /**
    * Submit an {@link XdsDocumentEvent} to the {@link XdsUpdateDocumentRetrievalStatusStep} when
    * document retrieval statuses are in a purged state, and the indicator to ignore purged is
    * false. {@link XDSDocument} objects will still be refreshed to
    * {@link XDSDocument.DocumentState#QUERIED} state regardless of the purged indicator, as it
    * shouldn't have an effect on this level of step processing.
    *
    * @throws Exception
    */
   @Test public void testUpdateRetrievalStatus_XdsDocumentEvent_Purged() throws Exception
   {
      // TODO
      // for the XdsDocumentEvent, instantiate an anonymous inner class object that implements the interface.
   }

}
