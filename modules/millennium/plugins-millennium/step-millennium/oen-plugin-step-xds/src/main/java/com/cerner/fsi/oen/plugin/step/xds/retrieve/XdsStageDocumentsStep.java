package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlAcknowledgmentReceivedEvent;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocumentManager;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocumentManagerFactory;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;

@HandledEventTypes({XdsDocumentArchivedEvent.class})
public class XdsStageDocumentsStep extends BaseStep
{
    private volatile XDSDocumentManager xdsDocumentManager;

    private synchronized XDSDocumentManager getXDSDocumentManager(OpenEngineEvent event)
    {
        if (xdsDocumentManager == null)
        {
            XDSDocumentManagerFactory factory = event.getOenContext().getObject(XDSDocumentManagerFactory.class,
                    "xdsDocumentManagerFactory");

            if (factory == null)
            {
                throw new IllegalStateException("[factory = null]");
            }

            xdsDocumentManager = factory.createXDSDocumentManager();
        }
        return xdsDocumentManager;
    }

    @Override
    protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
    {
        MessageContext messageContext = event.getMessageContext();

        XDSRetrieveDocumentSet retrieveDocumentSet;
        try
        {
            retrieveDocumentSet = (XDSRetrieveDocumentSet) MessageContextUtils.getFlowMessage(messageContext)
                    .getMessagePayload()
                    .getContent(XDSValueObject.class);
        }
        catch (UnsupportedTypeConversionException e)
        {
            throw new GeneralMessageLevelTypeConversionException(e, messageContext);
        }

        xdsDocumentManager = getXDSDocumentManager(event);
        for (XDSDocument document : retrieveDocumentSet.getDocumentSet())
        {
            if(document instanceof XDSOnDemandDocument)
            {
                xdsDocumentManager.stageRetrievedDocument((XDSOnDemandDocument) document);
            }
            else
            {
                xdsDocumentManager.stageRetrievedDocument(document);
            }
        }
    }
}
