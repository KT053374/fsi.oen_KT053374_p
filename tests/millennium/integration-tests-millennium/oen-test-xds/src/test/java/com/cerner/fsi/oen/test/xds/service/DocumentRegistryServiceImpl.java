package com.cerner.fsi.oen.test.xds.service;

import ihe.iti.xds_b._2007.DocumentRegistryPortType;

import javax.xml.ws.soap.Addressing;

import oasis.names.tc.ebxml_regrep.xsd.lcm._3.SubmitObjectsRequest;
import oasis.names.tc.ebxml_regrep.xsd.query._3.AdhocQueryRequest;
import oasis.names.tc.ebxml_regrep.xsd.query._3.AdhocQueryResponse;
import oasis.names.tc.ebxml_regrep.xsd.rs._3.RegistryResponseType;

import org.hl7.v3.MCCIIN000002UV01;
import org.hl7.v3.PRPAIN201301UV02;
import org.hl7.v3.PRPAIN201302UV02;
import org.hl7.v3.PRPAIN201304UV02;

@Addressing
public class DocumentRegistryServiceImpl implements DocumentRegistryPortType
{
   private static DocumentRegistryPortType mockService;
   
   public RegistryResponseType documentRegistryRegisterDocumentSetB(SubmitObjectsRequest body)
   {
      System.out.println(body);
      return mockService.documentRegistryRegisterDocumentSetB(body);
   }

   public MCCIIN000002UV01 documentRegistryPRPAIN201304UV02(PRPAIN201304UV02 body)
   {
      System.out.println(body);
      return mockService.documentRegistryPRPAIN201304UV02(body);
   }

   public MCCIIN000002UV01 documentRegistryPRPAIN201302UV02(PRPAIN201302UV02 body)
   {
      System.out.println(body);
      return mockService.documentRegistryPRPAIN201302UV02(body);
   }

   public AdhocQueryResponse documentRegistryRegistryStoredQuery(AdhocQueryRequest body)
   {
      System.out.println(body);
      return mockService.documentRegistryRegistryStoredQuery(body);
   }

   public MCCIIN000002UV01 documentRegistryPRPAIN201301UV02(PRPAIN201301UV02 body)
   {
      System.out.println(body);
      return documentRegistryPRPAIN201301UV02(body);
   }
   
   public static DocumentRegistryPortType getMockService()
   {
      return mockService;
   }
   
   public static void setMockService(DocumentRegistryPortType mockService)
   {
      DocumentRegistryServiceImpl.mockService = mockService;
   }
}
