/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.test.xds.service;

import ihe.iti.pixv3._2007.PIXManagerPortType;

import org.hl7.v3.MCCIIN000002UV01;
import org.hl7.v3.PRPAIN201301UV02;
import org.hl7.v3.PRPAIN201302UV02;
import org.hl7.v3.PRPAIN201304UV02;
import org.hl7.v3.PRPAIN201309UV02;
import org.hl7.v3.PRPAIN201310UV02;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class PIXManagerServiceImpl implements PIXManagerPortType
{
   private static PIXManagerPortType mockService;

   public MCCIIN000002UV01 pixManagerPRPAIN201302UV02(PRPAIN201302UV02 body)
   {
      System.out.println(body);
      return mockService.pixManagerPRPAIN201302UV02(body);
   }

   public PRPAIN201310UV02 pixManagerPRPAIN201309UV02(PRPAIN201309UV02 body)
   {
      System.out.println(body);
      return mockService.pixManagerPRPAIN201309UV02(body);
   }

   public MCCIIN000002UV01 pixManagerPRPAIN201304UV02(PRPAIN201304UV02 body)
   {
      System.out.println(body);
      return mockService.pixManagerPRPAIN201304UV02(body);
   }

   public MCCIIN000002UV01 pixManagerPRPAIN201301UV02(PRPAIN201301UV02 body)
   {
      System.out.println(body);
      return mockService.pixManagerPRPAIN201301UV02(body);
   }

   public static PIXManagerPortType getMockService()
   {
      return mockService;
   }

   public static void setMockService(PIXManagerPortType mockService)
   {
      PIXManagerServiceImpl.mockService = mockService;
   }
}
