package com.cerner.fsi.oen.script.dao.data;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Entity(name = "Script")
@Table(name = "oen_script", uniqueConstraints = { @UniqueConstraint(columnNames = "script_name") })
@NamedQueries({
      @NamedQuery(name = "findLegacyScriptByName", query = "select s from Script s where s.name = :name"),
      @NamedQuery(name = "findAllLegacyScriptsByLanguage", query = "select s from Script s where s.language = :language"),
      @NamedQuery(name = "findAllLegacyScriptsByType", query = "select s from Script s where s.type = :type"),
      @NamedQuery(name = "findAllLegacyScriptsByLanguageAndType", query = "select s from Script s where s.language = :language and s.type = :type"),
      @NamedQuery(name = "findAllLegacyScripts", query = "select s from Script s where s.name != ''") })
public class LegacyScriptDo implements ScriptDo
{
   public static final String SCRIPT_ENCODING = "ascii";

   public static final int NAME_FIXED_LENGTH = 32;

   public static final int TYPE_FIXED_LENGTH = 20;

   @Id
   @Column(name = "script_name", nullable = false, length = NAME_FIXED_LENGTH, columnDefinition = "char")
   private String name;

   @Column(name = "script_desc")
   private String description;

   @Column(name = "script_type", length = TYPE_FIXED_LENGTH, columnDefinition = "char")
   private String type;

   @Column(name = "script_refcnt")
   private int referenceCount;

   @Column(name = "build_date", length = 10, columnDefinition = "char")
   private String buildDateDisplay;

   @Column(name = "build_time", length = 8, columnDefinition = "char")
   private String buildTimeDisplay;

   @Column(name = "updt_id")
   private long updtId;

   @Column(name = "updt_date", length = 10, columnDefinition = "char")
   private String updtDateDisplay;

   @Column(name = "updt_time", length = 8, columnDefinition = "char")
   private String updtTimeDisplay;

   @Column(name = "script_body")
   @Lob
   @Basic(fetch = FetchType.LAZY)
   private String scriptBody;

   @Column(name = "not_executable")
   private short notExecutable;

   @Column(name = "read_only")
   private short readOnly;

   @Column(name = "script_language")
   private String language;

   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      // Trim right padding because it is a fixed-width column.
      this.name = name != null ? name.trim() : null;
   }

   public String getDescription()
   {
      return description;
   }

   public void setDescription(String description)
   {
      this.description = description;
   }

   public String getType()
   {
      return type;
   }

   public void setType(String type)
   {
      // Trim right padding because it is a fixed-width column.
      this.type = type != null ? type.trim() : null;
   }

   public int getReferenceCount()
   {
      return referenceCount;
   }

   public void setReferenceCount(int referenceCount)
   {
      this.referenceCount = referenceCount;
   }

   public String getBuildDateDisplay()
   {
      return buildDateDisplay;
   }

   public void setBuildDateDisplay(String buildDateDisplay)
   {
      this.buildDateDisplay = buildDateDisplay;
   }

   public String getBuildTimeDisplay()
   {
      return buildTimeDisplay;
   }

   public void setBuildTimeDisplay(String buildTimeDisplay)
   {
      this.buildTimeDisplay = buildTimeDisplay;
   }

   public long getUpdtId()
   {
      return updtId;
   }

   public void setUpdtId(long updtId)
   {
      this.updtId = updtId;
   }

   public String getUpdtDateDisplay()
   {
      return updtDateDisplay;
   }

   public void setUpdtDateDisplay(String updtDateDisplay)
   {
      this.updtDateDisplay = updtDateDisplay;
   }

   public String getUpdtTimeDisplay()
   {
      return updtTimeDisplay;
   }

   public void setUpdtTimeDisplay(String updtTimeDisplay)
   {
      this.updtTimeDisplay = updtTimeDisplay;
   }

   public String getScriptBody()
   {
      return scriptBody;
   }

   public void setScriptBody(String scriptBody)
   {
      this.scriptBody = scriptBody;
   }

   public short getNotExecutable()
   {
      return notExecutable;
   }

   public void setNotExecutable(short notExecutable)
   {
      this.notExecutable = notExecutable;
   }

   public short getReadOnly()
   {
      return readOnly;
   }

   public void setReadOnly(short readOnly)
   {
      this.readOnly = readOnly;
   }

   public String getLanguage()
   {
      return language;
   }

   public void setLanguage(String language)
   {
      this.language = language;
   }
}
