package com.cerner.fsi.oen.millennium.msgview;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.framework.logger.OenEventLogger;
import com.cerner.fsi.oen.model.event.test.ChannelTestEvent;
import com.cerner.fsi.oen.model.event.test.ProcessTestException;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/internal/oen-millennium-msgview-test.xml")
public class MsgviewOenEventLoggerTest
{
   private OenEventLogger oenEventLogger;

   private ClassMappings classMappings;

   private MsgviewInvocationHook msgview;

   private OenContext oenContext;

   @Before
   public void setUp()
   {
      SystemOutMsgviewInvocationHook systemOutMsgview = new SystemOutMsgviewInvocationHook();
      msgview = Mockito.spy(systemOutMsgview);

      oenEventLogger = new MsgviewOenEventLogger(classMappings, msgview);
   }

   @Test
   public void testProcessEvent()
   {
      ProcessTestException exception = new ProcessTestException(new MessageContextTestHelper.FlowMessageContextBuilder().comChannel(
            new ComChannelTestHelper.ComChannelBuilder().oenContext(oenContext).build()).
            build());

      oenEventLogger.logEvent(exception);
   }

   @Autowired
   public void setClassMappings(ClassMappings classMappings)
   {
      this.classMappings = classMappings;
   }

   @Autowired
   public void setOenContext(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }

}
