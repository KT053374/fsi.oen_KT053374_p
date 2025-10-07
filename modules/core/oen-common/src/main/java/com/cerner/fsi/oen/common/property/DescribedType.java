package com.cerner.fsi.oen.common.property;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public interface DescribedType
{
   /**
    * Human-readable display name of the described type
    */
   @Target(ElementType.TYPE)
   @Retention(RetentionPolicy.RUNTIME)
   public @interface TypeDisplay
   {
      Class<? extends BaseOenI18nFactory> i18nClass();

      String i18nKey();
   }

   /**
    * Human-readable description of the described type
    */
   @Target(ElementType.TYPE)
   @Retention(RetentionPolicy.RUNTIME)
   public @interface TypeDescription
   {
      Class<? extends BaseOenI18nFactory> i18nClass();

      String i18nKey();
   }

   /**
    * Described type is hidden
    */
   @Target(ElementType.TYPE)
   @Retention(RetentionPolicy.RUNTIME)
   @Inherited
   public @interface TypeHidden
   {
      boolean value() default true;
   }
}
