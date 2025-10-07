package com.cerner.fsi.oen.millennium.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.system.code.CodeDirectory;
import com.cerner.system.code.CodeSet;
import com.cerner.system.code.CodeSystem;

public class MillenniumSupport
{
   private static final Logger log = LoggerFactory.getLogger(MillenniumSupport.class);

   private volatile String domain;

   private volatile CodeSystem codeSystem;

   public CodeSet getCodeSet(OenContext oenContext, long codeSet)
   {
      CodeSet cs = getCodeSystem(oenContext).getCodeSet(codeSet);

      if (log.isTraceEnabled())
      {
         log.trace("[codeSet = " + cs + " (" + codeSet + ")]");
      }

      return cs;
   }

   public CodeSystem getCodeSystem(OenContext oenContext)
   {
      if (codeSystem == null)
      {
         codeSystem = CodeDirectory.getDirectory().getCodeSystem(getDomain(oenContext));
      }

      if (log.isTraceEnabled())
      {
         log.trace("[codeSystem = " + codeSystem + "]");
      }

      if (codeSystem == null)
      {
         throw new NullPointerException("codeSystem");
      }

      return codeSystem;
   }

   public String getDomain(OenContext oenContext)
   {
      if (domain == null)
      {
         MillenniumInfo millenniumInfo = oenContext.getObject(MillenniumInfo.class, MillenniumInfo.MILLENNIUM_INFO_OBJECT_NAME);
         domain = millenniumInfo.getValueForKey(MillenniumInfo.MILLENNIUM_DOMAIN_NAME);
      }

      if (log.isTraceEnabled())
      {
         log.trace("[domain = " + domain + "]");
      }

      if (domain == null)
      {
         throw new NullPointerException("domain");
      }

      return domain;
   }

}
