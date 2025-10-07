package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseConnectionLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.connectexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.connectexception.description")
public class ConnectException extends BaseConnectionLevelException
{
   private static final long serialVersionUID = -8843525955618155820L;

   public ConnectException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ConnectException(Exception parentException, Connection<?> connection)
   {
      super(parentException, connection);
   }

   public ConnectException(String message, Connection<?> connection)
   {
      super(message, connection);
   }

   public ConnectException(Connection<?> connection)
   {
      super(connection);
   }
}
