package com.cerner.fsi.oen.common.i18n;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseOenI18nFactory
{
   public static final String SYSTEM_PROPERTY_LOG_I18N_ERRORS = "oen.common.i18n.log_errors";

   private static final Logger log = LoggerFactory.getLogger(BaseOenI18nFactory.class);

   private static boolean LOG_I18N_ERRORS = "true".equalsIgnoreCase(System.getProperty(SYSTEM_PROPERTY_LOG_I18N_ERRORS));

   protected final ResourceBundle resourceBundle;

   protected final Locale locale = Locale.getDefault();

   public BaseOenI18nFactory()
   {
      Class<?> clazz = getClass();
      this.resourceBundle = ResourceBundle.getBundle(clazz.getPackage().getName() + ".i18n", locale, clazz.getClassLoader());
   }

   protected static synchronized String get(ResourceBundle resourceBundle, String key, Object... arguments)
   {
      try
      {
         return MessageFormat.format(resourceBundle.getString(key), arguments);
      }
      catch (MissingResourceException mre)
      {
         if (LOG_I18N_ERRORS && log.isErrorEnabled())
         {
            log.error("", mre);
         }
         else
         {
            log.trace("Could not find i18n: " + mre.getMessage());
         }

         return null;
      }
   }
}
