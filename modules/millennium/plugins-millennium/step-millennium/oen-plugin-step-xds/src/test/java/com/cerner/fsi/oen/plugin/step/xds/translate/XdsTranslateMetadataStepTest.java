package com.cerner.fsi.oen.plugin.step.xds.translate;

import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBElement;
import javax.xml.namespace.QName;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.plugin.step.xds.metadata.XdsTranslateMetadataException;
import oasis.names.tc.ebxml_regrep.xsd.query._3.AdhocQueryQueryType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.AdhocQueryType;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.event.BaseMessageLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.metadata.XdsTranslateMetadataStep;
import com.cerner.fsi.oen.plugin.step.xds.protocol.XdsProtocol;
import com.cerner.fsi.oen.xml.bind.JaxbUtils;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-xds-test.xml")
@Ignore
public class XdsTranslateMetadataStepTest extends XdsTranslateMetadataStep
{
   private XdsTranslateMetadataStep xdsTranslateMetadataStep;

   private JAXBElement<?> ebXml;

   @Rule
   public ExpectedException expectedException = ExpectedException.none();

   @Before
   public void setUp() throws Exception
   {
      xdsTranslateMetadataStep = new XdsTranslateMetadataStep();

      ebXml = JaxbUtils.convertObjectToJaxbElement(JaxbUtils.loadXmlFile(XdsProtocol.DEFAULT_ELEMENT_PACKAGES,
            getClass().getClassLoader().getResource("RegistryStoredQueryResponse.xml"), false,
            getClass().getClassLoader().getResource("schema/ebRS/query.xsd")));
   }

   @Test
   public void testTransform() throws Exception
   {
      Map<String, Object> headers = new HashMap<String, Object>();
      headers.put(XdsMessageHeaderConstants.MESSAGE_HEADER_XDS_AFFINITY_DOMAIN_OID, "1.2.3");
      headers.put(XdsMessageHeaderConstants.MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE, 123L);

      xdsTranslateMetadataStep.handle(new BaseMessageLevelEvent(
            new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers).payload(ebXml).build())
      {
      });
   }

   @Test
   public void testTranslateNullEbXmlThrowsException() throws OpenEngineException, InterruptedException
   {
      expectedException.expect(XdsTranslateMetadataException.class);
      expectedException.expectMessage("JAXB object value of null does not represent valid EBXML for XDS translation.");

      handleEvent(new BaseMessageLevelEvent(new MessageContextTestHelper.FlowMessageContextBuilder().build()){});
   }

   @Test
   public void testTranslateNullEbXmlValueThrowsException() throws OpenEngineException, InterruptedException
   {
      expectedException.expect(XdsTranslateMetadataException.class);
      expectedException.expectMessage("JAXB object value of null does not represent valid EBXML for XDS translation.");

      JAXBElement<?> ebXmlNullValue = new JAXBElement<>(new QName("test"), AdhocQueryType.class, null);
      handleEvent(new BaseMessageLevelEvent(new MessageContextTestHelper.FlowMessageContextBuilder().payload(ebXmlNullValue).build()){});
   }

   @Test
   public void testTranslateAdHodQueryTypeEbXmlThrowsException() throws OpenEngineException, InterruptedException
   {
      JAXBElement<?> ebXmlNullValue = new JAXBElement<AdhocQueryType>(new QName("test"), AdhocQueryType.class, new AdhocQueryType());

      expectedException.expect(XdsTranslateMetadataException.class);
      expectedException.expectMessage("JAXB object value of " + ebXmlNullValue.getValue() + " does not represent valid EBXML for XDS translation.");

      handleEvent(new BaseMessageLevelEvent(new MessageContextTestHelper.FlowMessageContextBuilder().payload(ebXmlNullValue).build()){});
   }
}