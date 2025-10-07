package com.cerner.fsi.oen.plugin.connection.file;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

@TypeDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.event.nofileexception.display")
@TypeDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.event.nofileexception.description")
public class NoFileException extends PrepareConnectionException
{
   private static final long serialVersionUID = -4533177733065940735L;

   public NoFileException(OenContext oenContext)
   {
      super(oenContext);
   }

   public NoFileException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public NoFileException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }
}
