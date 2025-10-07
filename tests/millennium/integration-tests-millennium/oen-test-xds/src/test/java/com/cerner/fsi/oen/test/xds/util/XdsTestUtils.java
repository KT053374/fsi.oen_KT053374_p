package com.cerner.fsi.oen.test.xds.util;

import ihe.iti.xds_b._2007.RetrieveDocumentSetResponseType;
import ihe.iti.xds_b._2007.RetrieveDocumentSetResponseType.DocumentResponse;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;

import oasis.names.tc.ebxml_regrep.xsd.query._3.AdhocQueryResponse;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ExtrinsicObjectType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ObjectRefType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.RegistryObjectListType;
import oasis.names.tc.ebxml_regrep.xsd.rs._3.RegistryError;
import oasis.names.tc.ebxml_regrep.xsd.rs._3.RegistryErrorList;
import oasis.names.tc.ebxml_regrep.xsd.rs._3.RegistryResponseType;

import org.apache.commons.lang.math.RandomUtils;
import org.hl7.v3.PRPAIN201310UV02;

import com.cerner.fsi.oen.plugin.step.xds.schema.XdsSchemaUtils;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlSchemaConstants;
import com.cerner.fsi.oen.test.xds.XdsRetrieveDocumentSetTest;
import com.cerner.fsi.oen.test.xds.XdsTestConstants;
import com.cerner.fsi.xds.common.metadata.XDSDocumentEntry;
import com.cerner.fsi.xds.common.metadata.XDSMetaDataTestHelper;

import edu.emory.mathcs.backport.java.util.Arrays;

public class XdsTestUtils implements XdsTestConstants
{
   private static final oasis.names.tc.ebxml_regrep.xsd.rim._3.ObjectFactory rimObjectFactory = new oasis.names.tc.ebxml_regrep.xsd.rim._3.ObjectFactory();

   private static final org.hl7.v3.ObjectFactory hl7v3ObjectFactory = new org.hl7.v3.ObjectFactory();

   public static final String PIX_RESPONSE_PATIENT_ROOT = "1.2.840.114350.1.13.99998.8734";

   public static final String PIX_RESPONSE_PATIENT_EXTENSION = "34827G409";

   public static AdhocQueryResponse createFindDocumentsQueryResponse(int numDocuments, int numCommunities)
   {
      AdhocQueryResponse response = new AdhocQueryResponse();
      response.setStatus(EbXmlSchemaConstants.RESPONSE_STATUS_TYPE_SUCCESS);

      RegistryObjectListType registryObjectList = new RegistryObjectListType();
      response.setRegistryObjectList(registryObjectList);

      for (int i = 0; i < numDocuments; i++)
      {
         ObjectRefType objectRef = new ObjectRefType();
         registryObjectList.getIdentifiable().add(rimObjectFactory.createObjectRef(objectRef));

         objectRef.setId(String.valueOf(i));
         objectRef.setHome(String.valueOf((i + 1) % numCommunities));
      }

      return response;
   }

   public static AdhocQueryResponse createGetDocumentsAndAssociationsQueryResponse(int[] documentIds, int homeCommunityId)
   {
      return createGetDocumentsAndAssociationsQueryResponse(documentIds, homeCommunityId,
            EbXmlSchemaConstants.RESPONSE_STATUS_TYPE_SUCCESS, null);
   }

   public static AdhocQueryResponse createGetDocumentsAndAssociationsQueryResponse(XDSDocumentEntry... documentEntries)
   {
      return createGetDocumentsAndAssociationsQueryResponse(documentEntries, EbXmlSchemaConstants.RESPONSE_STATUS_TYPE_SUCCESS,
            null);
   }

   public static AdhocQueryResponse createGetDocumentsAndAssociationsQueryResponse(int[] documentIds, int homeCommunityId,
         String responseStatusType, String errorCodes)
   {
      AdhocQueryResponse response = new AdhocQueryResponse();
      populateFailedRegistryResponse(response, responseStatusType, errorCodes);

      RegistryObjectListType registryObjectList = new RegistryObjectListType();
      response.setRegistryObjectList(registryObjectList);

      int numDocuments = documentIds.length;

      for (int i = 0; i < numDocuments; i++)
      {
         JAXBElement<ExtrinsicObjectType> extrinsicObject = rimObjectFactory.createExtrinsicObject(createExtrinsicObjectType(String.valueOf(documentIds[i])));
         registryObjectList.getIdentifiable().add(extrinsicObject);

         extrinsicObject.getValue().setHome(String.valueOf(homeCommunityId));
      }

      return response;
   }

   public static AdhocQueryResponse createGetDocumentsAndAssociationsQueryResponse(XDSDocumentEntry[] documentEntries,
         String responseStatusType, String errorCodes)
   {
      AdhocQueryResponse response = new AdhocQueryResponse();
      populateFailedRegistryResponse(response, responseStatusType, errorCodes);

      RegistryObjectListType registryObjectList = new RegistryObjectListType();
      response.setRegistryObjectList(registryObjectList);

      int numDocuments = documentEntries.length;

      for (int i = 0; i < numDocuments; i++)
      {
         JAXBElement<ExtrinsicObjectType> extrinsicObject = rimObjectFactory.createExtrinsicObject(createExtrinsicObject(documentEntries[i]));
         registryObjectList.getIdentifiable().add(extrinsicObject);
      }

      return response;
   }

   public static ExtrinsicObjectType createExtrinsicObjectType(String id)
   {
      XDSDocumentEntry documentEntry = XDSMetaDataTestHelper.createXDSDocumentEntry(null);
      documentEntry.setUniqueId(id);
      documentEntry.setEntryUUID(id);

      documentEntry.getFormatCode().setExternalCode(XDS_FORMATCODE_IHE);
      documentEntry.getFormatCode().setExternalCodeScheme(OID_IHE);

      documentEntry.getTypeCode().setExternalCode(XDS_TYPECODE_LOINC);
      documentEntry.getTypeCode().setExternalCodeScheme(OID_LOINC);

      ExtrinsicObjectType extrinsicObjectType = createExtrinsicObject(documentEntry);

      return extrinsicObjectType;
   }

   public static ExtrinsicObjectType createExtrinsicObject(XDSDocumentEntry documentEntry)
   {
      ExtrinsicObjectType extrinsicObjectType = XdsSchemaUtils.createExtrinsicObjectType(0, documentEntry, null);

      return extrinsicObjectType;
   }

   public static RegistryResponseType createSuccessfulRegistryResponse()
   {
      RegistryResponseType response = new RegistryResponseType();
      response.setStatus(EbXmlSchemaConstants.RESPONSE_STATUS_TYPE_SUCCESS);

      return response;
   }

   public static RegistryResponseType createFailedRegistryResponse(String... errorCodes)
   {
      RegistryResponseType response = new RegistryResponseType();
      populateFailedRegistryResponse(response, EbXmlSchemaConstants.RESPONSE_STATUS_TYPE_FAILURE, errorCodes);

      return response;
   }

   public static AdhocQueryResponse createFailedRegistryQueryResponse(String... errorCodes)
   {
      AdhocQueryResponse response = new AdhocQueryResponse();
      populateFailedRegistryResponse(response, EbXmlSchemaConstants.RESPONSE_STATUS_TYPE_FAILURE, errorCodes);

      return response;
   }

   public static RetrieveDocumentSetResponseType createSuccessfulRetrieveDocumentSetResponseType(int[] uniqueIds,
         int homeCommunityId, int repoUniqueId, String mimeType, String attachmentName)
   {
      String[] attachmentNames = new String[uniqueIds.length];
      Arrays.fill(attachmentNames, attachmentName);

      return createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId, mimeType, attachmentNames);
   }

   public static RetrieveDocumentSetResponseType createSuccessfulRetrieveDocumentSetResponseType(int[] uniqueIds,
         int homeCommunityId, int repoUniqueId, String mimeType, String[] attachmentNames)
   {
      int[] homeCommunityIds = new int[uniqueIds.length];
      Arrays.fill(homeCommunityIds, homeCommunityId);

      int[] repoUniqueIds = new int[uniqueIds.length];
      Arrays.fill(repoUniqueIds, repoUniqueId);

      return createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityIds, repoUniqueIds, mimeType, attachmentNames);
   }

   public static RetrieveDocumentSetResponseType createSuccessfulRetrieveDocumentSetResponseType(int[] uniqueIds,
         int homeCommunityIds[], int repoUniqueIds[], String mimeType, String[] attachmentNames)
   {
      return createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityIds, repoUniqueIds, null, null, mimeType,
            attachmentNames);
   }

   public static RetrieveDocumentSetResponseType createSuccessfulRetrieveDocumentSetResponseType(int[] uniqueIds,
         int homeCommunityId, int repoUniqueId, int[] newUniqueIds, int newRepoUniqueIds[], String mimeType,
         String[] attachmentNames)
   {
      int[] homeCommunityIds = new int[uniqueIds.length];
      Arrays.fill(homeCommunityIds, homeCommunityId);

      int[] repoUniqueIds = new int[uniqueIds.length];
      Arrays.fill(repoUniqueIds, repoUniqueId);

      return createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityIds, repoUniqueIds, newUniqueIds,
            newRepoUniqueIds, mimeType, attachmentNames);
   }

   public static RetrieveDocumentSetResponseType createSuccessfulRetrieveDocumentSetResponseType(int[] uniqueIds,
         int homeCommunityIds[], int repoUniqueIds[], int[] newUniqueIds, int newRepoUniqueIds[], String mimeType,
         String[] attachmentNames)
   {
      RetrieveDocumentSetResponseType response = new RetrieveDocumentSetResponseType();
      response.setRegistryResponse(createSuccessfulRegistryResponse());

      int numDocuments = uniqueIds.length;
      assert numDocuments == homeCommunityIds.length;
      assert numDocuments == repoUniqueIds.length;
      assert numDocuments == newUniqueIds.length;
      assert numDocuments == newRepoUniqueIds.length;
      assert numDocuments == attachmentNames.length;

      for (int i = 0; i < numDocuments; i++)
      {
         DocumentResponse documentResponse = new DocumentResponse();
         documentResponse.setDocument(getAttachmentBytes(attachmentNames[i]));
         documentResponse.setMimeType(mimeType);
         documentResponse.setDocumentUniqueId(String.valueOf(uniqueIds[i]));
         documentResponse.setRepositoryUniqueId(String.valueOf(repoUniqueIds[i]));
         documentResponse.setHomeCommunityId(String.valueOf(homeCommunityIds[i]));

         // On-demand
         if (newUniqueIds != null && newUniqueIds[i] > -1)
         {
            documentResponse.setNewDocumentUniqueId(String.valueOf(newUniqueId(newUniqueIds[i])));
         }
         if (newRepoUniqueIds != null && newRepoUniqueIds[i] > -1)
         {
            documentResponse.setNewRepositoryUniqueId(String.valueOf(newRepoUniqueIds[i]));
         }

         response.getDocumentResponse().add(documentResponse);
      }

      return response;
   }

   private static int newUniqueId(int newUniqueId)
   {
      return Integer.valueOf(RandomUtils.nextInt(1000) + "0" + newUniqueId);
   }

   public static byte[] getAttachmentBytes(String attachmentName)
   {
      try
      {
         URL fileURL = XdsTestUtils.class.getResource(attachmentName);
         File aFile = new File(new URI(fileURL.toString()));
         long fileSize = aFile.length();

         byte[] attachmentBytes = new byte[(int) fileSize];

         InputStream in = fileURL.openStream();
         int len = in.read(attachmentBytes);
         while (len < fileSize)
         {
            len += in.read(attachmentBytes, len, (int) (fileSize - len));
         }

         if (XdsRetrieveDocumentSetTest.CDA_CORRUPT_ATTACHMENT_NAME.equals(attachmentName))
         {
            corruptDocument(attachmentBytes);
         }

         return attachmentBytes;
      }
      catch (Exception e)
      {
         e.printStackTrace();
         return null;
      }
   }

   public static void corruptDocument(byte[] attachmentBytes)
   {
      attachmentBytes[attachmentBytes.length - 1] = 9;
   }

   public static RetrieveDocumentSetResponseType createFailedRetrieveDocumentSetResponse(String... errorCodes)
   {
      RetrieveDocumentSetResponseType response = new RetrieveDocumentSetResponseType();
      RegistryResponseType registryResponse = new RegistryResponseType();
      response.setRegistryResponse(registryResponse);

      populateFailedRegistryResponse(registryResponse, EbXmlSchemaConstants.RESPONSE_STATUS_TYPE_FAILURE, errorCodes);

      return response;
   }

   private static void populateFailedRegistryResponse(RegistryResponseType response, String status, String... errorCodes)
   {
      response.setStatus(status);

      if (errorCodes != null)
      {
         RegistryErrorList registryErrorList = new RegistryErrorList();
         response.setRegistryErrorList(registryErrorList);

         for (String errorCode : errorCodes)
         {
            RegistryError registryError = new RegistryError();
            registryError.setErrorCode(errorCode);
            registryErrorList.getRegistryError().add(registryError);
         }
      }
   }

   public static PRPAIN201310UV02 createSuccessfulPixManagerQueryResponse()
   {
      final PRPAIN201310UV02 response;
      try
      {
         response = (PRPAIN201310UV02) JAXBContext.newInstance(hl7v3ObjectFactory.getClass())
               .createUnmarshaller()
               .unmarshal(XdsTestUtils.class.getClassLoader().getResource("./pix-manager-query-response-success.xml"));
      }
      catch (Exception e)
      {
         e.printStackTrace();
         return null;
      }

      return response;
   }

   public static PRPAIN201310UV02 createFailedPixManagerQueryResponse()
   {
      final PRPAIN201310UV02 response;
      try
      {
         response = (PRPAIN201310UV02) JAXBContext.newInstance(hl7v3ObjectFactory.getClass())
               .createUnmarshaller()
               .unmarshal(XdsTestUtils.class.getClassLoader().getResource("./pix-manager-query-response-success.xml"));

         response.getAcknowledgement().get(0).getTypeCode().setCode("AE");
      }
      catch (Exception e)
      {
         e.printStackTrace();
         return null;
      }

      return response;
   }
}
