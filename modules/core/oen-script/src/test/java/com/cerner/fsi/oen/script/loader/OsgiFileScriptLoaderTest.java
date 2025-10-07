package com.cerner.fsi.oen.script.loader;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.common.util.ResourceDiscoverer;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/internal/oen-script-osgi-test.xml")
public class OsgiFileScriptLoaderTest extends BaseScriptLoaderTest
{
   @Before
   public void setUp()
   {
      super.setUp();

      OsgiFileScriptLoader scriptLoader = (OsgiFileScriptLoader) this.scriptLoader;
      ResourceDiscoverer mockResourceDiscoverer = createMockResourceDiscoverer();
      scriptLoader.setResourceDiscoverer(mockResourceDiscoverer);
   }

   private static ResourceDiscoverer createMockResourceDiscoverer()
   {
      ResourceDiscoverer mockResourceDiscoverer = Mockito.mock(ResourceDiscoverer.class);
      Mockito.when(mockResourceDiscoverer.getWorkDirLocation()).thenReturn(
            OsgiFileScriptLoader.class.getClassLoader().getResource("."));

      return mockResourceDiscoverer;
   }
}
