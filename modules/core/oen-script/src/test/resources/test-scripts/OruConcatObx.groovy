package com.cerner.fsi.groovy;

import com.cerner.hl7.esi.types.FT;

iResSize = oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList.size()
assert iResSize > 0

for (iResIdx in 0 .. iResSize - 1) 
{
	currIdx = 0
	iCnt = oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList.size()				
	
	for (idx in 1 .. iCnt - 1) 
	{
		if ((oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.valueType.value == "FT") &&
		(oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationIdentifier.identifier.value == 
		 oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx + 1].OBX.observationIdentifier.identifier.value) &&
		(oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationIdentifier.text.value == 
		 oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx + 1].OBX.observationIdentifier.text.value) &&
		(oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationIdentifier.nameofCodingSystem.value == 
		 oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx + 1].OBX.observationIdentifier.nameofCodingSystem.value) &&
		(oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationIdentifier.alternateIdentifier.value == 
		 oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx + 1].OBX.observationIdentifier.alternateIdentifier.value) &&
		(oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationIdentifier.alternateText.value == 
		 oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx + 1].OBX.observationIdentifier.alternateText.value) &&
		(oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationIdentifier.nameofAlternateCodingSystem.value == 
		 oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx + 1].OBX.observationIdentifier.nameofAlternateCodingSystem.value) &&
		(oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationSubID.value == 
		 oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx + 1].OBX.observationSubID.value)) 
		{				
			if (oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx + 1].OBX.observationValueList.size() > 0) 
			{
				if (oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationValueList.size() == 0) 
				{ 	
					oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.addObservationValueField(FT.class)
				}
				
				oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationValueList[0].setValue(
						oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx].OBX.observationValueList[0].value 
						+ "\n" + oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList[currIdx + 1].OBX.observationValueList[0].value)	
			}
			
			oen_reply.out_msg.ORU_R01_PATIENT_RESULTList[0].ORU_R01_ORDER_OBSERVATIONList[iResIdx].GENERIC_OBSERVATIONList.remove(currIdx + 1)	
		}
		else 
		{
			
			currIdx = currIdx + 1
		}
	}
}
