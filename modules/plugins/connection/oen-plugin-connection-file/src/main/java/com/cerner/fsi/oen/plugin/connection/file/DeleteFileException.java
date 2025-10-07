package com.cerner.fsi.oen.plugin.connection.file;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

@TypeDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.event.deletefileexception.display")
@TypeDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.event.deletefileexception.description")
public class DeleteFileException extends OpenEngineException
{
   private static final long serialVersionUID = 587582187079879748L;

   public DeleteFileException(OenContext oenContext)
   {
      super(oenContext);
   }

   public DeleteFileException(Exception parentException, OenContext oenContext)
   {
      super(parentException, oenContext);
   }

   public DeleteFileException(String message, OenContext oenContext)
   {
      super(message, oenContext);
   }
}
