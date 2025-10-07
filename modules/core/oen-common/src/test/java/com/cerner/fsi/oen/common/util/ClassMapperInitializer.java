package com.cerner.fsi.oen.common.util;
//package com.cerner.fsi.oen.common.util;
//
//import java.net.URI;
//import java.net.URISyntaxException;
//import java.util.Map;
//
//import com.cerner.fsi.oen.common.util.ClassMapper;
//import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;
//import com.cerner.fsi.oen.plugin.OenPluginType;
//
//public class ClassMapperInitializer
//{
//   private ClassMapper classMapper;
//   
//   private Map<String, Class<?>> loadMappings;
//   
//   public void setClassMapper(ClassMapper classMapper)
//   {
//      this.classMapper = classMapper;
//   }
//   
//   public void setLoadMappings(Map<String, Class<?>> loadMappings)
//   {
//      this.loadMappings = loadMappings;
//   }
//   
//   public void init() throws URISyntaxException
//   {
//      for (Class<? extends OenPluginType> type : BaseOenModelPluginExporter.DEFAULT_PLUGIN_TYPES)
//      {
//         classMapper.createCategory(type);
//      }
//      
//      classMapper.load(loadMappings, new URI("urn:cerner:oen:test"));
//   }
//}
