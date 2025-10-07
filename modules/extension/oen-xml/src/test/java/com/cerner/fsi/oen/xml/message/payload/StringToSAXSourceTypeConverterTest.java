
package com.cerner.fsi.oen.xml.message.payload;

import javax.xml.transform.sax.SAXSource;

import org.junit.Assert;

import org.junit.Test;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;

import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;

public class StringToSAXSourceTypeConverterTest
{
   @Test
   public void test() throws UnsupportedTypeConversionException, SAXNotRecognizedException, SAXNotSupportedException
   {
      String feature1 = "http://xml.org/sax/features/external-general-entities";
      String feature2 = "http://xml.org/sax/features/external-parameter-entities";
      
      StringToSAXSourceTypeConverter testConverter = new StringToSAXSourceTypeConverter();
      
      SAXSource saxSource = testConverter.convert("<?xml version=\"1.0\" encoding=\"UTF-8\"?><!DOCTYPE foo [<!ELEMENT foo ANY ><!ENTITY xxe SYSTEM \"file:///dev/not/a/real/place.txt\" >]><foo>&xxe;</foo>");
      
      Assert.assertFalse(saxSource.getXMLReader().getFeature(feature1));
      Assert.assertFalse(saxSource.getXMLReader().getFeature(feature2));
   }
}
