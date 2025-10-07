package com.cerner.fsi.oen.test.xds.service;

import ihe.iti.xds_b._2007.DocumentRepositoryPortType;
import ihe.iti.xds_b._2007.ProvideAndRegisterDocumentSetRequestType;
import ihe.iti.xds_b._2007.RetrieveDocumentSetRequestType;
import ihe.iti.xds_b._2007.RetrieveDocumentSetResponseType;

import javax.xml.ws.soap.Addressing;

import oasis.names.tc.ebxml_regrep.xsd.rs._3.RegistryResponseType;

@Addressing
public class DocumentRepositoryServiceImpl implements DocumentRepositoryPortType
{
   private static DocumentRepositoryPortType mockService;

   public RegistryResponseType documentRepositoryProvideAndRegisterDocumentSetB(ProvideAndRegisterDocumentSetRequestType body)
   {
      System.out.println("[ProvideAndRegisterDocumentSetRequestType = " + body + "]");

      return mockService.documentRepositoryProvideAndRegisterDocumentSetB(body);
   }

   public RetrieveDocumentSetResponseType documentRepositoryRetrieveDocumentSet(RetrieveDocumentSetRequestType body)
   {
      System.out.println("[RetrieveDocumentSetRequestType = " + body + "]");

      return mockService.documentRepositoryRetrieveDocumentSet(body);
   }

   public static DocumentRepositoryPortType getMockService()
   {
      return mockService;
   }

   public static void setMockService(DocumentRepositoryPortType mockService)
   {
      DocumentRepositoryServiceImpl.mockService = mockService;
   }
}
