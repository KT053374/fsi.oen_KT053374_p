package com.cerner.fsi.oen.plugin.connection.file.pointer;

import com.cerner.fsi.oen.model.endpoint.Endpoint;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FileFilePointerTest
{
   @Mock
   private Endpoint endpoint;
   @Mock
   private File workingDir;
   private File pointerFile;

   @Test
   public void constructorCloseResourceTest() throws IOException
   {
      pointerFile = new File(".oenpointer");
      pointerFile.createNewFile();
      when(workingDir.listFiles()).thenReturn(new File[] { pointerFile });
      new FileFilePointer(endpoint, workingDir);

      assertTrue(pointerFile.delete());
   }
}
