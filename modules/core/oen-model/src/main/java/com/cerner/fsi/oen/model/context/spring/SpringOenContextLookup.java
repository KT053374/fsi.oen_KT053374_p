package com.cerner.fsi.oen.model.context.spring;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextLookup;
import com.cerner.fsi.oen.model.context.OenContextReference;

public class SpringOenContextLookup implements OenContextLookup
{
   private final Set<OenContextReference> oenContextReferences = Collections
         .synchronizedSet(new HashSet<OenContextReference>());

   public SpringOenContextLookup()
   {
   }

   public OenContext lookup(String name)
   {
      synchronized (oenContextReferences)
      {
         for (Iterator<OenContextReference> oenContextRefIt = oenContextReferences.iterator(); oenContextRefIt.hasNext();)
         {
            OenContextReference oenContextRef = oenContextRefIt.next();

            OenContext oenContext = oenContextRef.getOenContext();

            if (name.equals(oenContext.getName()))
            {
               return oenContext;
            }
         }
      }

      return null;
   }

   public OenContext[] lookupAll()
   {
      List<OenContext> oenContexts = new ArrayList<OenContext>(oenContextReferences.size());

      synchronized (oenContextReferences)
      {
         for (Iterator<OenContextReference> oenContextRefIt = oenContextReferences.iterator(); oenContextRefIt.hasNext();)
         {
            oenContexts.add(oenContextRefIt.next().getOenContext());
         }
      }

      return oenContexts.toArray(new OenContext[0]);
   }
   
   public void setOenContextReferences(Set<OenContextReference> oenContextReferences)
   {
      this.oenContextReferences.clear();
      this.oenContextReferences.addAll(oenContextReferences);
   }
   
   public Set<OenContextReference> getOenContextReferences()
   {
      return oenContextReferences;
   }
   
   @SuppressWarnings("rawtypes")
   public void refreshOenContextReferences(Object ref, Map properties)
   {
      oenContextReferences.add((OenContextReference) ref);
   }
}
