/*
 *  ---------------------------------------------------------------------------------------------
 *  Script Name:  oru_to_mdm_orig
 *  Description:  convert an ORU message to a MDM message
 *  Type:  Open Engine Modify Original Script
 *  ---------------------------------------------------------------------------------------------
 *  Author:  SS6485
 *  Domain:  SOLUTION_ALPHA
 *  Creation Date:  9/23/2005 9:20:22 AM
 *  ---------------------------------------------------------------------------------------------
 */

class CCLRec 
{
	def txa_qual = []
	
	class Txa 
	{
		def order_qual = []		
		def obr_qual = []
		def nte_qual = []
		def zds_qual = []
		def obx_qual = []
		
		class Obr 
		{
			def obr_fields = new String[36]
			
			Obr() 
			{
				for (i in 0..35)
				{
					obr_fields[i] = ""
				}
			}
		}
		
		class Obx 
		{
			def obx_segment = ""
			def nte_qual = []
			def zds_qual = []
		}
	}
}

sls_work = new CCLRec()
iIgnoreSegs     = 0
iObxFound       = 1
cSegDelim       = "\r"
cFieldDelim     = "|"
cRepeatDelim    = "~"
cComponentDelim = "^"
cSubCompDelim   = "&"
cEscape         = "\\"
iBegSeg         = 0
iBegResSegs     = 0
iMshEnd         = 0
iTxaCount       = 0
iObrCount       = 0
iObxCount       = 0
iZdsCount       = 0
iNteCount       = 0
iIsMammo        = 0
iIgnoreObx      = 0
strObx3         = "READ"

iMsgSize = oen_request.org_msg.length()
assert iMsgSize > 0

while ( iBegSeg < iMsgSize ) 
{
	iEndSeg = oen_request.org_msg.indexOf(cSegDelim, iBegSeg)
	if ( iEndSeg == -1 ) 
	{
		iEndSeg = iMsgSize
	}
	
	assert (iBegSeg + 3) < iEndSeg
	switch (oen_request.org_msg.substring(iBegSeg, iBegSeg + 3)) 
	{
		case "MSH":
			iMshEnd = iEndSeg
			break
		case "ORC":
			if ( iObxFound == 1 ) 
			{
				iObxFound = 0
				iTxaCount = iTxaCount + 1
				sls_work.txa_qual.add(new CCLRec.Txa())
			}
		
			iIgnoreSegs = 1
			break
		case "OBR":
			if ( iObxFound == 1 ) 
			{
				iObxFound = 0
				iTxaCount = iTxaCount + 1
				sls_work.txa_qual.add(new CCLRec.Txa())
			}
		
			iIgnoreSegs = 1
		
			ProcessObr( iBegSeg, iEndSeg ) 
			break
		case "ZDS":
			if ( iIgnoreSegs == 1 ) 
			{
				if ( iObxFound == 0 ) 
				{
					sls_work.txa_qual[iTxaCount-1].zds_qual.add(oen_request.org_msg.substring(iBegSeg, iEndSeg))
				}			   
				else if ( iIgnoreObx == 0 ) 
				{
					sls_work.txa_qual[iTxaCount-1].obx_qual[iObxCount-1].zds_qual.add(oen_request.org_msg.substring(iBegSeg, iEndSeg))				
				}
			}
		
			break
		case "NTE":
			if ( iIgnoreSegs == 1 )
			{
				if ( iObxFound == 0 ) 
				{
					sls_work.txa_qual[iTxaCount-1].nte_qual.add(oen_request.org_msg.substring(iBegSeg, iEndSeg))
				}
				else if ( iIgnoreObx == 0 ) 
				{
					sls_work.txa_qual[iTxaCount-1].obx_qual[iObxCount-1].nte_qual.add(oen_request.org_msg.substring(iBegSeg, iEndSeg))
				}
			}
		
			break
		case "OBX":
			if ( iIgnoreSegs == 1 ) 
			{
				iObxFound = 1
				iIgnoreObx = ProcessObx( iBegSeg, iEndSeg )
			}
	}
	
	if (iIgnoreSegs == 1 && iBegResSegs == 0) 
	{
		iBegResSegs = iBegSeg - 1
	}
	
	iBegSeg = iEndSeg + 1
}

// begin building the transaction
oen_reply.out_msg = oen_request.org_msg.substring(0, iBegResSegs).trim()

for ( iTxaIdx in 0..<iTxaCount )
{
	oen_reply.out_msg = oen_reply.out_msg + cSegDelim + BuildTxaSegment( iTxaIdx )  
	
	iNteCount = sls_work.txa_qual[iTxaIdx].nte_qual.size()
	for ( iNteIdx in 0..< iNteCount ) 
	{
		oen_reply.out_msg = oen_reply.out_msg + cSegDelim + sls_work.txa_qual[iTxaIdx].nte_qual[iNteIdx].trim()
	}
	
	iZdsCount = sls_work.txa_qual[iTxaIdx].zds_qual.size()
	for( iZdsIdx in 0..< iZdsCount ) 
	{
		oen_reply.out_msg = oen_reply.out_msg + cSegDelim + sls_work.txa_qual[iTxaIdx].zds_qual[iZdsIdx].trim()
	}
	
	iObxCount = sls_work.txa_qual[iTxaIdx].obx_qual.size()
	for( iObxIdx in 0..<iObxCount ) 
	{
		oen_reply.out_msg = oen_reply.out_msg + cSegDelim + sls_work.txa_qual[iTxaIdx].obx_qual[iObxIdx].obx_segment.replace("\\.br\\", "\n").trim() 
		
		iNteCount = sls_work.txa_qual[iTxaIdx].obx_qual[iObxIdx].nte_qual.size()
		for ( iNteIdx in 0 ..< iNteCount ) 
		{
			oen_reply.out_msg = oen_reply.out_msg + cSegDelim + sls_work.txa_qual[iTxaIdx].obx_qual[iObxIdx].nte_qual[iNteIdx].trim()
		}
		
		iZdsCount = sls_work.txa_qual[iTxaIdx].obx_qual[iObxIdx].zds_qual.size()
		for( iZdsIdx in 0..<iZdsCount ) 
		{
			oen_reply.out_msg = oen_reply.out_msg + cSegDelim + sls_work.txa_qual[iTxaIdx].obx_qual[iObxIdx].zds_qual[iZdsIdx].trim()
		}
	}
}

oen_reply.out_msg = ChangeComponent( oen_reply.out_msg, "MDM^T02", 9, cFieldDelim )

if ( iIsMammo == 1 ) 
{
	oen_reply.out_msg = ChangeComponent( oen_reply.out_msg, "MAMMO", 5,  cFieldDelim )
}


def ProcessObx( s_iBegSeg, s_iEndSeg ) 
{
	assert s_iBegSeg > 0 && s_iEndSeg > 0 && s_iBegSeg < s_iEndSeg && s_iEndSeg <= oen_request.org_msg.length()
	
	s_strObxSeg = oen_request.org_msg.substring( s_iBegSeg, s_iEndSeg )
	if ( FindComponent( 3, s_strObxSeg, cFieldDelim ).toUpperCase() == "CE" ) 
	{
		if ( iIsMammo == 1 ) 
		{
			BuildBiradObx( s_strObxSeg )
		}
		
		return (1) 
	}
	else
	{
		iObxCount = sls_work.txa_qual[iTxaCount - 1].obx_qual.size() + 1
		sls_work.txa_qual[iTxaCount - 1].obx_qual.add(new CCLRec.Txa.Obx())
	
		s_strObxSeg = ChangeComponent( s_strObxSeg, " ", 17, cFieldDelim )
		sls_work.txa_qual[iTxaCount - 1].obx_qual[iObxCount - 1].obx_segment = ChangeComponent( s_strObxSeg, strObx3, 4, cFieldDelim )

		return (0)
	}
}

def ProcessObr( s_iBegSeg, s_iEndSeg ) 
{
	assert s_iBegSeg > 0 && s_iEndSeg > 0 && s_iBegSeg < s_iEndSeg && s_iEndSeg <= oen_request.org_msg.length()

    s_iBegField = s_iBegSeg + 4
    assert s_iBegField < s_iEndSeg
	
	strObx3 = "READ"
	sls_work.txa_qual[iTxaCount - 1].obr_qual.add(new CCLRec.Txa.Obr())
	iObrCount = iObrCount + 1
	
	s_iObrField = 0
	while ( s_iBegField < s_iEndSeg && s_iObrField < 36 ) 
	{
		s_iEndField = oen_request.org_msg.indexOf(cFieldDelim, s_iBegField)
		
		if ( s_iEndField == -1 || s_iEndField > s_iEndSeg ) 
		{
			s_iEndField = s_iEndSeg
		}
		
		if ( s_iBegField < s_iEndField ) 
		{
			sls_work.txa_qual[iTxaCount - 1].obr_qual[iObrCount - 1].obr_fields[s_iObrField] = 
					oen_request.org_msg.substring(s_iBegField, s_iEndField)
		}
		else 
		{		
			sls_work.txa_qual[iTxaCount - 1].obr_qual[iObrCount - 1].obr_fields[s_iObrField] =  ""
		}
		
		if ( s_iObrField == 2 ) 
		{
			s_strComp = FindComponent(1, sls_work.txa_qual[iTxaCount - 1].obr_qual[iObrCount - 1].obr_fields[s_iObrField], cComponentDelim)			
			s_iFound = 0
			s_idx = 0
			s_iCnt = sls_work.txa_qual[iTxaCount - 1].order_qual.size()
			
			while ( s_iFound == 0 && s_idx < s_iCnt ) 
			{
				if ( sls_work.txa_qual[iTxaCount - 1].order_qual[s_idx] == s_strComp ) 
				{
					s_iFound = 1
				}
				
				s_idx = s_idx + 1
			}
			
			if ( s_iFound == 0 ) 
			{
				s_iCnt = s_iCnt + 1
				sls_work.txa_qual[iTxaCount - 1].order_qual.add(s_strComp)	
			}
		}
		
		s_iBegField = s_iEndField + 1
		s_iObrField = s_iObrField + 1
	}
	
	if ( sls_work.txa_qual[iTxaCount - 1].obr_qual[iObrCount - 1].obr_fields[19].toUpperCase().indexOf("MA") != -1 ) 
	{
		iIsMammo = 1
	}
	
	if ( sls_work.txa_qual[iTxaCount - 1].obr_qual[iObrCount - 1].obr_fields[24].indexOf("C") == 0 ) 
	{
		strObx3 = "ADDENDUM"
	}	
}

def BuildTxaSegment( s_iTxaIdx ) 
{
	assert s_iTxaIdx >= 0
	
	s_strTxa = "TXA|" + (s_iTxaIdx + 1) + "|" 
	s_strTxa = s_strTxa + sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[3].trim() + "|TX|" 
	s_strTxa = s_strTxa + sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[6].trim() + "||" 
	
	s_strTxa = s_strTxa + FindComponent( 3, sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[21], cComponentDelim ).trim() + "|||"
	s_strTxa = s_strTxa + FindComponent( 1, sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[21], cComponentDelim ).trim() + "|" 
	s_strTxa = s_strTxa + FindComponent( 1, sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[31], cComponentDelim ).trim() + "|" 
	
	s_strTxa = s_strTxa + FindComponent( 1, sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[34], cComponentDelim ).trim() + "|" 
	s_strTxa = s_strTxa + sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[2].trim() + "||" 
	
	s_iCnt = sls_work.txa_qual[s_iTxaIdx].order_qual.size()
	for ( s_idx in 0..< s_iCnt ) 
	{
		if ( s_idx < s_iCnt - 1 ) 
		{
			s_strTxa = s_strTxa + sls_work.txa_qual[s_iTxaIdx].order_qual[s_idx].trim() + "~" 
		}
		else 
		{
			s_strTxa = s_strTxa + sls_work.txa_qual[s_iTxaIdx].order_qual[s_idx].trim() + "|" 
		}
	}
	
	s_strTxa = s_strTxa + FindComponent( 3, sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[19], cRepeatDelim ).trim() + "|" 
	s_strTxa = s_strTxa + "|"  // unique file name...how should I fill it out
	s_strTxa = s_strTxa + sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[24].trim() + "|||||" 
	s_strTxa = s_strTxa + sls_work.txa_qual[s_iTxaIdx].obr_qual[0].obr_fields[32].trim() + "|" 
	
	return ( s_strTxa )	
}

def FindComponent( s_iComponent, s_strField, s_cDelim ) 
{
	assert s_iComponent > 0 && s_strField != null && s_cDelim != null
	
	s_strCompValue = ""
	s_iCurrComp    = 0
	s_iBegComp     = 0
	s_iDone        = 0
	
	while ( s_iDone == 0 ) 
	{
		s_iEndComp = s_strField.indexOf(s_cDelim, s_iBegComp)
		s_iCurrComp = s_iCurrComp + 1 
		
		if ( s_iEndComp > 0 && s_iCurrComp < s_iComponent ) 
		{
			s_iBegComp = s_iEndComp + 1
		}
		else 
		{
			s_iDone = 1
		}
	}      
	
	if ( s_iCurrComp == s_iComponent ) 
	{
		if ( s_iEndComp == -1 ) 
		{
			s_strCompValue = s_strField.substring(s_iBegComp)
		}
		else 
		{
			s_strCompValue = s_strField.substring(s_iBegComp, s_iEndComp)
		}	
	}
	
	return ( s_strCompValue )	
}

def ChangeComponent( s_strOrigComp, s_strNewValue, s_iComponent, s_cDelim ) 
{
	assert s_iComponent > 0 && s_strOrigComp != null && s_strNewValue != null && s_cDelim != null
	
	s_strNewComp = ""
	s_iCurrComp  = 0
	s_iBegComp = 0
	s_iDone = 0
	
	while ( s_iDone == 0 ) 
	{
		s_iEndComp = s_strOrigComp.indexOf(s_cDelim, s_iBegComp)
		s_iCurrComp = s_iCurrComp + 1 
		
		if ( s_iEndComp > 0 && s_iCurrComp < s_iComponent ) 
		{
			s_iBegComp = s_iEndComp + 1
		}
		else 
		{
			s_iDone = 1
		}
	}      
		
	if ( s_iCurrComp == s_iComponent ) 
	{		
		s_strNewComp = s_strOrigComp.substring(0, s_iBegComp) + s_strNewValue  
		
		if ( s_iEndComp != -1 ) 
		{			
			s_strNewComp = s_strNewComp.trim() + s_strOrigComp.substring(s_iEndComp) 
		}
	}
	else 
	{
		s_strNewComp = s_strOrigComp
	}
	
	return ( s_strNewComp )
}

def BuildBiradObx( s_strObx ) 
{
	s_strObsValue = FindComponent( 6, s_strObx, cFieldDelim )
	s_iObsBeg = 0
	
	while( s_iObsBeg < s_strObsValue.length() ) 
	{ 
		obxType = ""
		
		s_iObsEnd = s_strObsValue.indexOf(cRepeatDelim, s_iObsBeg )
        if ( s_iObsEnd == -1 ) 
		{
			s_iObsEnd = s_strObsValue.length()
		}
		
		s_strValue = s_strObsValue.substring(s_iObsBeg, s_iObsEnd)
        if (s_strValue.length() > 0)
		{
			obxType = s_strValue.substring(0, 1)
		}
		
		iObxCount = sls_work.txa_qual[iTxaCount - 1].obx_qual.size() + 1
        sls_work.txa_qual[iTxaCount - 1].obx_qual.add(new CCLRec.Txa.Obx())

		switch ( obxType ) 
		{			
			// This is a letter
			case "L":
				sls_work.txa_qual[iTxaCount - 1].obx_qual[iObxCount - 1].obx_segment = "OBX||CE|NOTIFY||" + s_strValue.trim() + "||||||||BIRAD" 
				break
			// This is a letter
			case "B":
				sls_work.txa_qual[iTxaCount - 1].obx_qual[iObxCount - 1].obx_segment = "OBX||CE|ASSESSMENT||" + s_strValue.trim() + "||||||||BIRAD" 
				break
			// this is a recall interval
			case "R":
				sls_work.txa_qual[iTxaCount - 1].obx_qual[iObxCount - 1].obx_segment = "OBX||NM|RECALLINTERVAL||" + s_strValue.substring(3).trim() + "||||||||BIRAD"  
				break
		    // this is a recommendation
			default:
				sls_work.txa_qual[iTxaCount - 1].obx_qual[iObxCount - 1].obx_segment = "OBX||CE|RECOMMEND||" + s_strValue.trim() + "||||||||BIRAD" 
		}
		
		s_iObsBeg = s_iObsEnd + 1
	}
}
