package com.cerner.fsi.oen.xml.bind;

import java.io.IOException;
import java.net.URL;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.annotation.XmlRootElement;

import org.junit.Assert;
import org.junit.Test;
import org.xml.sax.SAXException;

// FIXME use OEN not DQR XML to test
//import com.cerner.fsi.interop.jaxb.dqr.nuance.importdetail.ProcessDocument;


public class JaxbUtilsTest
{
//   @Test
//   public void testLoadXmlFileNormalFlow() throws IOException, JAXBException, SAXException
//   {
//      JAXBContext context = JAXBContext.newInstance(ProcessDocument.class);
//      URL inputUrl = new URL("file", "", "./src/test/resources/test-data/jaxbUtils-test-input.xml");
//      
//      URL schemaUrl = new URL("file", "", "");
//
//      ProcessDocument result = (ProcessDocument) JaxbUtils.loadXmlFile(context, inputUrl, false, schemaUrl);
//      
//      Assert.assertNotNull(result);
//      
//      Assert.assertTrue( result.getDocumentMetadataDetail() != null && ByteArrayDataSource.class.isInstance(result.getDocumentMetadataDetail().getDataSource()));
//      Assert.assertTrue( result.getDocumentText() != null && ByteArrayDataSource.class.isInstance(result.getDocumentText().getDataSource()));
//   }

   @Test
   public void testLoadXmlFileExternalEntityInjection() throws IOException, JAXBException, SAXException
   {
      JAXBContext context = JAXBContext.newInstance(JaxbUtilsExternalEntityModel.class);
      URL inputUrl = new URL("file", "", "./src/test/resources/test-data/external-entity-injection-test.xml");
      
      URL schemaUrl = new URL("file", "", "");

      JaxbUtilsExternalEntityModel result =  (JaxbUtilsExternalEntityModel) JaxbUtils.loadXmlFile(context, inputUrl, false, schemaUrl);
      
      Assert.assertNotNull(result);
      Assert.assertEquals("this is valid entity", result.getValidEntity());
      Assert.assertNull(result.getExternalEntity());
   }
   
   @XmlRootElement
   public static class JaxbUtilsExternalEntityModel
   {
      String externalEntity;
      String validEntity;

      public String getValidEntity()
      {
         return validEntity;
      }

      public void setValidEntity(String validEntity)
      {
         this.validEntity = validEntity;
      }

      public Object getExternalEntity()
      {
         return externalEntity;
      }

      public void setExternalEntity(String externalEntity)
      {
         this.externalEntity = externalEntity;
      }

      public JaxbUtilsExternalEntityModel()
      {
      }
   }
}
