package com.cerner.fsi.oen.plugin.connection.file;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

@TypeDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.event.createfileexception.display")
@TypeDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.event.createfileexception.description")
public class CreateFileException extends PrepareConnectionException
{
   private static final long serialVersionUID = 3615801754032531628L;

   public CreateFileException(OenContext oenContext)
   {
      super(oenContext);
   }

   public CreateFileException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public CreateFileException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }
}
