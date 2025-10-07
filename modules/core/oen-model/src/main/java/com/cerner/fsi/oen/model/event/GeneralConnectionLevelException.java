package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalconnectionlevelexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalconnectionlevelexception.description")
public class GeneralConnectionLevelException extends BaseConnectionLevelException
{
   private static final long serialVersionUID = -3016364726307094725L;

   public GeneralConnectionLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public GeneralConnectionLevelException(Exception parentException, Connection connection)
   {
      super(parentException, connection);
   }

   public GeneralConnectionLevelException(Connection connection)
   {
      super(connection);
   }

   public GeneralConnectionLevelException(String message, Connection connection)
   {
      super(message, connection);
   }
}
