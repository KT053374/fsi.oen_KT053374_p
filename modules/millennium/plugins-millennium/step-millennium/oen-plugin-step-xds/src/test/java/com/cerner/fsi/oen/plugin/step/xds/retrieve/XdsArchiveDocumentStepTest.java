package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.millennium.common.MillenniumInfoImpl;
import com.cerner.system.transaction.TransactionException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.controller.MockOenContext;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class XdsArchiveDocumentStepTest
{
   @Rule
   public ExpectedException expectedException = ExpectedException.none();
   @Mock
   private XdsDocumentTranslatedEvent messageLevelEvent;
   @Mock
   private XDSDocument mockDocument;

   @Test
   public void testArchiveDocument() throws OpenEngineException, InterruptedException
   {
      expectedException.expect(TransactionException.class);
      expectedException.expectMessage("No TransactionManager implementations found");

      XdsArchiveDocumentStep xdsArchiveDocumentStep = new XdsArchiveDocumentStep();
      OenContext mockOenContext = new MockOenContext("test", "test", 0L, "test.net")
      {
         @Override
         public <T> T getObject(Class<T> expectedClass, String name)
         {
            Map<String, String> infoMap = new HashMap<>();
            infoMap.put("domain", "provide");
            MillenniumInfoImpl millenniumInfo = new MillenniumInfoImpl();
            millenniumInfo.setMillenniumInfoMap(infoMap);
            return (T) millenniumInfo;
         }
      };

      when(messageLevelEvent.getDocument()).thenReturn(mockDocument);
      when(mockDocument.getState()).thenReturn(XDSDocument.DocumentState.TRANSLATED);
      when(messageLevelEvent.getOenContext()).thenReturn(mockOenContext);
      when(mockDocument.getDocument()).thenReturn(new byte[] { 1, 2, 3, 4, 5, 6, 7 });

      xdsArchiveDocumentStep.handleEvent(messageLevelEvent);
   }

}
