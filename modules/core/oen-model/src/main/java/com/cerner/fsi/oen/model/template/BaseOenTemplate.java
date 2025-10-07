package com.cerner.fsi.oen.model.template;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.concurrent.Callable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.context.OenGlobalContext;
import com.cerner.fsi.oen.model.OenModuleBoundary;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.template.definition.RootTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.model.template.definition.loader.TemplateDefinitionLoaderFactory;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public abstract class BaseOenTemplate extends RootTemplateDefinition implements OenTemplate
{
   protected static final Logger log = LoggerFactory.getLogger(OenTemplate.class);

   protected final URI templateUri;

   public BaseOenTemplate() throws TemplateException
   {
      setName(initName());

      this.templateUri = getTemplateUri();

      try
      {
         OenModuleBoundary.execute(new Callable<Object>()
         {
            public Object call() throws Exception
            {
               load();
               return null;
            }
         }, getClass().getClassLoader());
      }
      catch (TemplateException e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenModelI18n.get("oen.template.err.problem_create", getName()), e);
         }

         throw new TemplateException(OenModelI18n.get("oen.template.err.problem_create", getName()), e);
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenModelI18n.get("oen.template.err.problem_create", getName()), e);
         }

         throw new TemplateException(OenModelI18n.get("oen.template.err.problem_create", getName()), e);
      }
   }

   private String initName()
   {
      String className = getClass().getSimpleName();
      return className.endsWith("Template") ? className.substring(0, (className.length() - "Template".length())) : className;
   }

   protected void load() throws TemplateException
   {
      TemplateDefinitionLoaderFactory templateDefinitionLoaderFactory = OenGlobalContext.get().getObject(
            TemplateDefinitionLoaderFactory.class, TemplateDefinitionLoaderFactory.NAME);
      if (templateDefinitionLoaderFactory == null)
      {
         throw new NullPointerException("[templateDefinitionLoaderFactory = null]");
      }

      if (templateUri == null)
      {
         throw new NullPointerException("[templateUri = null]");
      }

      RootTemplateDefinition templateDefinition = templateDefinitionLoaderFactory.createTemplateDefinitionLoader()
            .loadTemplateDefinition(templateUri);
      if (templateDefinition == null)
      {
         throw new TemplateException(OenModelI18n.get("oen.template.err.problem_load", templateUri));
      }

      setComChannelTemplate(templateDefinition.getComChannelTemplate());
   }

   protected URI getTemplateUri()
   {
      if (templateUri != null)
      {
         return templateUri;
      }

      URI templateUri = null;

      final String templateUriString = getTemplateUriString(getEntityName());

      if (templateUriString != null)
      {
         try
         {
            templateUri = new URI(templateUriString);
         }
         catch (URISyntaxException e)
         {
            throw new IllegalStateException(e);
         }
      }

      return templateUri;
   }

   protected String getTemplateUriString(String entityName)
   {
      if (entityName == null)
      {
         return null;
      }

      String templateUriString = null;

      final String templateUriPropertiesFile = getClass().getPackage().getName().replace(".", "/") + entityName + ".properties";

      final URL templateUriPropertiesUrl = getClass().getClassLoader().getResource(templateUriPropertiesFile);

      final java.util.Properties templateUriProperties = readTemplateUriPropertiesFile(templateUriPropertiesUrl);
      if (templateUriProperties != null)
      {
         if (templateUriProperties.size() != 1)
         {
            throw new IllegalStateException(OenModelI18n.get("oen.template.err.uri_properties_size", templateUriPropertiesFile,
                  String.valueOf(templateUriProperties.size())));
         }

         templateUriString = (String) templateUriProperties.keySet().iterator().next();
      }

      return templateUriString;
   }

   protected String getEntityName()
   {
      return getClass().getName();
   }

   private static java.util.Properties readTemplateUriPropertiesFile(final URL url)
   {
      if (url == null)
      {
         return null;
      }

      java.util.Properties properties = new java.util.Properties();

      try
      {
         InputStream input = null;
         try
         {
            input = url.openStream();
            properties.load(input);
         }
         finally
         {
            if (input != null)
            {
               try
               {
                  input.close();
               }
               finally
               {
                  // oh well
               }
            }
         }
      }
      catch (IOException e)
      {
         throw new IllegalStateException(e);
      }

      return properties;
   }
}
