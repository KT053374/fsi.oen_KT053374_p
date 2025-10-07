package com.cerner.fsi.oen.plugin.step.xds.transform;

import com.cerner.fsi.oen.common.util.SerializationUtils;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTemplate;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.plugin.step.xds.protocol.XdsRetrieveProtocol;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.junit.Assert.assertThat;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-xds-test.xml")
public class XdsRetrieveDocumentSetTransformerTest
{
    @Test
    public void testTransformer_noDocuments() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();

        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 1, protocol, new HashSet<String>());
    }

    @Test
    public void testTransform_singleStableDocument() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        documentList.add(getStableDocumentWithSize(1000000));
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();

        Set<String> documentIds = getDocumentIds(documentList);

        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 1, protocol, documentIds);
    }

    @Test
    public void testTransform_multipleStableDocuments_defaults() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            documentList.add(getStableDocumentWithSize(1000000));
        }
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 10, protocol, documentIds);
    }

    @Test
    public void testTransform_multipleStableDocuments_largerBatchSize() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            documentList.add(getStableDocumentWithSize(1000000));
        }
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        protocol.setMaxDocumentBytes(20000000);

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 5, protocol, documentIds);
    }

    @Test
    public void testTransform_multipleStableDocuments_binPackingImplementation() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();

        // Without bin packing this would create sets of {1, 2} {3, 4}, and {5}
        // With bin packing this should create sets of {1, 2, 5} {3, 4}
        documentList.add(getStableDocumentWithSize(2500000));
        documentList.add(getStableDocumentWithSize(5000000));
        documentList.add(getStableDocumentWithSize(5000000));
        documentList.add(getStableDocumentWithSize(5000000));
        documentList.add(getStableDocumentWithSize(2500000));

        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();

        Set<String> documentIds = getDocumentIds(documentList);

        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 2, protocol, documentIds);
    }

    @Test
    public void testTransform_singleOnDemandDocument() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        documentList.add(getOnDemandDocument());
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 1, protocol, documentIds);
    }

    @Test
    public void testTransform_multipleOnDemandDocuments_defaults() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            documentList.add(getOnDemandDocument());
        }
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 10, protocol, documentIds);
    }

    @Test
    public void testTransform_multipleOnDemandDocuments_splitOnDemandEnabled() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            documentList.add(getOnDemandDocument());
        }
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        protocol.setSplitOnDemand(true);

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 100, protocol, documentIds);
    }

    @Test
    public void testTransform_multipleOnDemandDocuments_smallerBatchSize() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            documentList.add(getOnDemandDocument());
        }
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        protocol.setMaxDocumentBytes(5000000);

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 20, protocol, documentIds);
    }

    @Test
    public void testTransform_multipleOnDemandDocuments_largerBatchSize() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            documentList.add(getOnDemandDocument());
        }
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        protocol.setMaxDocumentBytes(20000000);

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 5, protocol, documentIds);
    }

    @Test
    public void testTransform_multipleOnDemandDocuments_largerEstimatedOnDemandSize() throws Exception
    {
        List<XDSDocument> documentList = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            documentList.add(getOnDemandDocument());
        }
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        protocol.setEstimatedOnDemandSize(5000000);

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 50, protocol, documentIds);
    }

    @Test
    public void testTransform_complexDocumentSet_defaults() throws Exception
    {
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        List<XDSDocument> documentList = getComplexDocumentSet();

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 5, protocol, documentIds);
    }

    @Test
    public void testTransform_complexDocumentSet_splitOnDemand() throws Exception
    {
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        protocol.setSplitOnDemand(true);

        List<XDSDocument> documentList = getComplexDocumentSet();

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 11, protocol, documentIds);
    }

    @Test
    public void testTransform_complexDocumentSet_smallerBatchSize() throws Exception
    {
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        protocol.setMaxDocumentBytes(5000000);

        List<XDSDocument> documentList = getComplexDocumentSet();

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 9, protocol, documentIds);
    }

    @Test
    public void testTransform_complexDocumentSet_largerBatchSize() throws Exception
    {
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        protocol.setMaxDocumentBytes(20000000);

        List<XDSDocument> documentList = getComplexDocumentSet();

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 3, protocol, documentIds);
    }

    @Test
    public void testTransform_complexDocumentSet_largerEstimatedOnDemandSize() throws Exception
    {
        XdsRetrieveProtocol protocol = new XdsRetrieveProtocol();
        protocol.setEstimatedOnDemandSize(5000000);

        List<XDSDocument> documentList = getComplexDocumentSet();

        Set<String> documentIds = getDocumentIds(documentList);
        
        List<FlowMessageContext> results = transformDocumentSet(documentList, protocol);

        verifyExpectedResults(results, 8, protocol, documentIds);
    }

    private void verifyExpectedResults(List<FlowMessageContext> contexts, int expectedContexts,
                                       XdsRetrieveProtocol protocol, Set<String> documentIds) throws Exception
    {
        // Verify that we have as many contexts in the list as expected
        assertThat(contexts.size(), is(expectedContexts));

        Set<String> finalDocumentIds = new HashSet<>();
        for (FlowMessageContext context : contexts)
        {
            XDSRetrieveDocumentSet newDocumentSet = (XDSRetrieveDocumentSet) context.getMessagePayload().getContent(XDSValueObject.class);

            List<XDSDocument> newDocumentList = newDocumentSet.getDocumentSet();

            int totalDocumentBytes = 0;
            for(XDSDocument document: newDocumentList)
            {
                // Verify that the document was not already in another set
                assertThat(finalDocumentIds.add(document.getUniqueId()), is(true));

                totalDocumentBytes += getSize(document, protocol);
            }

            // Verify that the documents are
            assertThat(totalDocumentBytes, is(lessThanOrEqualTo(protocol.getMaxDocumentBytes())));
        }

        // Verify that all of the documents that were in the initial set are contained within the split sets
        assertThat(finalDocumentIds, is(documentIds));
    }

    private List<FlowMessageContext> transformDocumentSet(List<XDSDocument> documents, XdsRetrieveProtocol protocol)
    {
        XDSRetrieveDocumentSet documentSet = new XDSRetrieveDocumentSet();
        documentSet.setDocumentSet(documents);

        FlowMessageContext flowMessageContext;
        try
        {
            flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder()
                    .payload(SerializationUtils.serialize(documentSet)).build();
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Document set created from document list could not be serialized.", e);
        }

        MessageContextTemplate messageContextTemplate = new MessageContextTemplate(flowMessageContext);

        XdsRetrieveDocumentSetTransformer transformerSpy = Mockito.spy(new XdsRetrieveDocumentSetTransformer(documentSet));
        Mockito.doReturn(protocol).when(transformerSpy).getProtocol(messageContextTemplate);

        transformerSpy.doTransform(messageContextTemplate);

        return transformerSpy.doSplits(messageContextTemplate);
    }

    private long getSize(XDSDocument document, XdsRetrieveProtocol protocol)
    {
        return document instanceof XDSOnDemandDocument ? protocol.getEstimatedOnDemandSize() : document.getSize();
    }

    private Set<String> getDocumentIds(List<XDSDocument> documentList)
    {
        Set<String> documentIds = new HashSet<>();
        for(XDSDocument document: documentList)
        {
            assertThat(documentIds.add(document.getUniqueId()), is(true));
        }
        return documentIds;
    }

    private XDSDocument getStableDocumentWithSize(int size)
    {
        XDSDocument doc = new XDSDocument();
        doc.setSize(size);
        doc.setUniqueId(UUID.randomUUID().toString());
        return doc;
    }

    private XDSOnDemandDocument getOnDemandDocument()
    {
        XDSOnDemandDocument doc = new XDSOnDemandDocument();
        doc.setUniqueId(UUID.randomUUID().toString());
        return doc;
    }

    private List<XDSDocument> getComplexDocumentSet()
    {
        List<XDSDocument> documentSet = new ArrayList<>();
        // Set contains 9 stable docs of size 4MB and 6 on demand documents
        documentSet.add(getStableDocumentWithSize(4000000));
        documentSet.add(getOnDemandDocument());
        documentSet.add(getStableDocumentWithSize(4000000));
        documentSet.add(getStableDocumentWithSize(4000000));
        documentSet.add(getOnDemandDocument());
        documentSet.add(getOnDemandDocument());
        documentSet.add(getStableDocumentWithSize(4000000));
        documentSet.add(getStableDocumentWithSize(4000000));
        documentSet.add(getStableDocumentWithSize(4000000));
        documentSet.add(getOnDemandDocument());
        documentSet.add(getOnDemandDocument());
        documentSet.add(getStableDocumentWithSize(4000000));
        documentSet.add(getStableDocumentWithSize(4000000));
        documentSet.add(getOnDemandDocument());
        documentSet.add(getStableDocumentWithSize(4000000));

        return documentSet;
    }
}
