package com.cerner.fsi.oen.stats.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import org.junit.Assert;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.cerner.fsi.oen.common.property.DescribedProperties.PropertyRange;
import com.cerner.fsi.oen.common.util.ClassMapper;
import com.cerner.fsi.oen.stats.descriptor.Descriptor;
import com.cerner.fsi.oen.stats.descriptor.PropertyDescriptor;
import com.cerner.fsi.oen.stats.descriptor.TypeDescriptor;
import com.cerner.fsi.oen.stats.i18n.OenStatsI18n;

public class TypeDescriptorConverterTest
{
   private TypeDescriptorConverter typeDescriptorConverter;

   private static ClassMapper classMapper;

   @BeforeClass
   public static void setUpClass() throws URISyntaxException
   {
      classMapper = new ClassMapper();
      classMapper.createCategory(DescribedTypeTestMock.class);
      classMapper.load("describedTypeTestMock", DescribedTypeTestMock.class, new URI("urn:oen:stats:test"));
   }

   @Before
   public void setUp()
   {
      typeDescriptorConverter = new TypeDescriptorConverter();
   }

   @Test
   public void testConvertDescribedType()
   {
      TypeDescriptor typeDescriptor = typeDescriptorConverter.convertDescribedType(DescribedTypeTestMock.class, classMapper);

      Assert.assertEquals(classMapper.get(DescribedTypeTestMock.class), typeDescriptor.getName());

      List<Descriptor> children = typeDescriptor.getChildren();
      Assert.assertEquals(DescribedPropertiesTestMock.PROPERTIES_COUNT, children.size());

      PropertyDescriptor booleanProperty = null;
      PropertyDescriptor intProperty = null;

      for (Descriptor d : children)
      {
         if ("booleanValue".equals(d.getName()))
         {
            booleanProperty = (PropertyDescriptor) d;
         }
         else if ("intValue".equals(d.getName()))
         {
            intProperty = (PropertyDescriptor) d;
         }
      }

      Assert.assertNotNull(booleanProperty);
      Assert.assertEquals(OenStatsI18n.get("oen.test.stats.properties.boolean"), booleanProperty.getDisplay());
      Assert.assertTrue(booleanProperty.isRequired());

      Assert.assertNotNull(intProperty);
      Assert.assertEquals(0, intProperty.getRangeLow().intValue());
      Assert.assertEquals(PropertyRange.UNDEFINED, intProperty.getRangeHigh().intValue());
   }
}
