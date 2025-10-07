package com.cerner.fsi.oen.model.connection;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseConnectionLevelException;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.disconnectexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.disconnectexception.description")
public class DisconnectException extends BaseConnectionLevelException implements CascadingException<CloseConversationException>
{
   private static final long serialVersionUID = -9163124728434912872L;

   private Set<CloseConversationException> closeConversationExceptions = new HashSet<CloseConversationException>();

   public DisconnectException(OenContext oenContext)
   {
      super(oenContext);
   }

   public DisconnectException(Exception parentException, Connection<?> connection)
   {
      super(parentException, connection);
   }

   public DisconnectException(String message, Connection<?> connection)
   {
      super(message, connection);
   }

   public DisconnectException(Connection<?> connection)
   {
      super(connection);
   }

   public Collection<CloseConversationException> getExceptionCascade()
   {
      return closeConversationExceptions;
   }
}