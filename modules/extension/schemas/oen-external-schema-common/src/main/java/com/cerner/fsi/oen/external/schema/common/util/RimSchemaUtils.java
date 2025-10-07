package com.cerner.fsi.oen.external.schema.common.util;

import java.util.List;
import java.util.Locale;

import oasis.names.tc.ebxml_regrep.xsd.rim._3.AssociationType1;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ClassificationType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ExternalIdentifierType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.IdentifiableType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.InternationalStringType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.LocalizedStringType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.SlotType1;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ValueListType;

public class RimSchemaUtils
{
   public static ClassificationType createClassificationType(String id, String scheme, String object)
   {
      return createClassificationType(id, scheme, object, null, null);
   }

   public static ClassificationType createClassificationType(String id, String scheme, String object, String nodeRepresentation)
   {
      return createClassificationType(id, scheme, object, nodeRepresentation, null);
   }

   public static ClassificationType createClassificationType(String id, String scheme, String object, String nodeRepresentation,
         String classificationNode)
   {
      ClassificationType classification = new ClassificationType();
      classification.setId(id);
      classification.setClassificationScheme(scheme);
      classification.setClassifiedObject(object);
      classification.setNodeRepresentation(nodeRepresentation);
      classification.setClassificationNode(classificationNode);

      return classification;
   }

   public static ExternalIdentifierType createExternalIdentifierType(String id, String scheme, String object, String value)
   {
      ExternalIdentifierType externalIdentifier = new ExternalIdentifierType();
      externalIdentifier.setId(id);
      externalIdentifier.setIdentificationScheme(scheme);
      externalIdentifier.setRegistryObject(object);
      externalIdentifier.setValue(value);

      return externalIdentifier;
   }

   public static AssociationType1 createAssociationType(String id, String associationType, String sourceObject, String targetObject)
   {
      AssociationType1 association = new AssociationType1();
      association.setId(id);
      association.setAssociationType(associationType);
      association.setSourceObject(sourceObject);
      association.setTargetObject(targetObject);

      return association;
   }

   public static SlotType1 createSlot(String slotName, String slotValue)
   {
      SlotType1 slot = new SlotType1();
      slot.setName(slotName);

      slot.setValueList(new ValueListType());

      if (slotValue != null)
      {
         slot.getValueList().getValue().add(slotValue);
      }

      return slot;
   }

   public static SlotType1 createSlot(String slotName, List<String> slotValues)
   {
      SlotType1 slot = new SlotType1();
      slot.setName(slotName);

      slot.setValueList(new ValueListType());

      if (slotValues != null)
      {
         for (String slotValue : slotValues)
         {
            if (slotValue != null)
            {
               slot.getValueList().getValue().add(slotValue);
            }
         }
      }

      return slot;
   }

   public static SlotType1 getSlot(IdentifiableType obj, String name)
   {
      for (SlotType1 s : obj.getSlot())
      {
         if (s.getName() != null && s.getName().equals(name))
         {
            return s;
         }
      }

      return null;
   }

   public static String getInternationalStringValue(InternationalStringType internationalString, String language)
   {
      return getInternationalStringValue(internationalString, convertRfc3066LanguageToLocale(language));
   }

   public static String getInternationalStringValue(InternationalStringType internationalString)
   {
      return getInternationalStringValue(internationalString, Locale.getDefault());
   }

   public static String getInternationalStringValue(InternationalStringType internationalString, Locale locale)
   {
      if (internationalString != null)
      {
         if (locale != null)
         {
            // Find the value matching the locale.
            for (LocalizedStringType localizedString : internationalString.getLocalizedString())
            {
               if (locale.equals(convertRfc3066LanguageToLocale(localizedString.getLang())))
               {
                  return localizedString.getValue();
               }
            }
         }

         // Otherwise default to the first localized string.
         if (internationalString.getLocalizedString().size() > 0)
         {
            return internationalString.getLocalizedString().get(0).getValue();
         }
      }

      return null;
   }

   public static InternationalStringType toInternationalStringType(String value)
   {
      return toInternationalStringType(value, null);
   }

   public static InternationalStringType toInternationalStringType(String value, String lang)
   {
      InternationalStringType internationalString = new InternationalStringType();
      LocalizedStringType localizedString = new LocalizedStringType();
      localizedString.setValue(value);
      localizedString.setLang(lang);
      internationalString.getLocalizedString().add(localizedString);

      return internationalString;
   }

   /**
    * Convert IETF RFC 3066 language/country code into Locale object.
    * 
    * @param languageCode
    *           language code to convert
    * @return the equivalent Locale object
    */
   private static Locale convertRfc3066LanguageToLocale(String languageCode)
   {
      if (languageCode == null)
      {
         return null;
      }

      String[] lang = languageCode.split("-");

      return lang.length == 1 ? new Locale(lang[0]) : lang.length == 2 ? new Locale(lang[0], lang[1]) : null;
   }
}
