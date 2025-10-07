package com.cerner.fsi.oen.plugin.connection.file;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

@TypeDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.event.startfilenotfoundexception.display")
@TypeDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.event.startfilenotfoundexception.description")
public class StartFileNotFoundException extends PrepareConnectionException
{
   private static final long serialVersionUID = 8333473541728987678L;

   public StartFileNotFoundException(OenContext oenContext)
   {
      super(oenContext);
   }

   public StartFileNotFoundException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public StartFileNotFoundException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }
}
