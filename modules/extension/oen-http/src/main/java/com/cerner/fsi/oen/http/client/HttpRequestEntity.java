package com.cerner.fsi.oen.http.client;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

public class HttpRequestEntity implements HttpEntity
{
   public final static String MIME_TYPE_URL_ENCODED_FORM = "application/x-www-form-urlencoded";

   public final static String MIME_TYPE_MULTIPART_FORM_DATA = "multipart/form-data";

   public final static String MIME_TYPE_XML = "application/xml";

   public final static String MIME_TYPE_OCTET_STREAM = "application/octet-stream";

   private InputStream content;

   private long length;

   private String mimeType;

   private String charset;

   private Map<String, Object> formParameters;

   public InputStream getContent()
   {
      return content;
   }

   public void setContent(InputStream content)
   {
      this.content = content;
   }

   public long getLength()
   {
      return length;
   }

   public void setLength(long length)
   {
      this.length = length;
   }

   public String getMimeType()
   {
      //If the formParameters variable is populated, determine which MIME type to return.
      //Either application/x-www-form-urlencoded or multipart/form-data will be used.
      if (formParameters != null)
      {
         //If the MIME is application/x-www-form-urlencoded or multipart/form-data, just return
         //the existing MIME type.
         if (MIME_TYPE_URL_ENCODED_FORM.equals(mimeType))
         {
            return MIME_TYPE_URL_ENCODED_FORM;
         }
         else if (MIME_TYPE_MULTIPART_FORM_DATA.equals(mimeType))
         {
            return MIME_TYPE_MULTIPART_FORM_DATA;
         }

         //If mimeType is not either of these two values, then "application/x-www-form-urlencoded"  
         //will be returned if all formParameter values are Strings, and "multipart/form-data" if any 
         //one of the values are non-string.         
         boolean isApplicationFormUrlencoded = true;

         for (Object value : formParameters.values())
         {
            //If value is not a string, then the MIME type needs to be set to multipart/form-data.
            if (!(value instanceof String))
            {
               isApplicationFormUrlencoded = false;
               break;
            }
         }
         
         //If all of the form parameter values are strings return "application/x-www-form-urlencoded" 
         //otherwise return  "multipart/form-data".
         if (isApplicationFormUrlencoded)
         {
            return MIME_TYPE_URL_ENCODED_FORM;            
         }
         else
         {
            return MIME_TYPE_MULTIPART_FORM_DATA;
         }
      }
      else
      {
         //If the MIME type is null, check to see if the character set is valued. If the
         //character set is valued use application/xml, otherwise use application/octet-stream.
         if (mimeType == null)
         {
            return charset != null ? MIME_TYPE_XML : MIME_TYPE_OCTET_STREAM;
         }

         return mimeType;
      }
   }

   public void setMimeType(String mimeType)
   {
      this.mimeType = mimeType;
   }

   public String getCharset()
   {
      return charset;
   }

   public void setCharset(String charset)
   {
      this.charset = charset;
   }

   public Map<String, Object> getFormParameters()
   {
      return formParameters;
   }

   public void setFormParameters(Map<String, Object> formParameters)
   {
      this.formParameters = formParameters;
   }

   public void addFormParameter(String parameter, Object value)
   {
      if (StringUtils.isNotBlank(parameter) && value != null)
      {
         if (formParameters == null)
         {
            formParameters = new HashMap<String, Object>();
         }

         formParameters.put(parameter, value);
      }
   }

   public void addFormParameters(Map<String, String> formParameters)
   {
      if (formParameters != null && !formParameters.isEmpty())
      {
         if (this.formParameters == null)
         {
            this.formParameters = new HashMap<String, Object>();
         }

         this.formParameters.putAll(formParameters);
      }
   }

}
