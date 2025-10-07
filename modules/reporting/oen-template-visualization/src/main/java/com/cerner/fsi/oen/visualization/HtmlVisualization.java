
package com.cerner.fsi.oen.visualization;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringEscapeUtils;

import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;


public class HtmlVisualization extends VisualizationProducer
{
   private boolean REMOVE_REPEATS = true;
   private int MIN_REPEAT_WRAP_DEPTH = 4;
   
   private static final int TABLE_BORDER = 0;
   
   private final String filename;
   
   private static final String[] corePackages = new String[] {"com.cerner.fsi.oen.plugin.step.core",
                                                              "com.cerner.fsi.oen.plugin.step.audit",
                                                              "com.cerner.fsi.oen.model"};
   
   private static final String[] resourceFiles = new String[] {"down_arrow.png",
                                                               "right_arrow.png"};
   
   private static boolean isCore(Class<?> clazz)
   {
      for(String corePackage : corePackages)
      {
         if(clazz.getName().startsWith(corePackage))
         {
            return true;
         }
      }
      
      return false;
   }
   
   public HtmlVisualization(String filename) throws FileNotFoundException
   {
      this.filename = filename;
      
      File file = new File(filename);
      if(!file.getParentFile().exists())
      {
         file.getParentFile().mkdirs();
      }
      
      System.out.println(file.getAbsolutePath());

      //make sure the file can be created up front
      PrintStream out = new PrintStream(filename);
      out.close();
   }
   
   private void printStyle(PrintStream out)
   {
      out.println("<head>");
      out.println("   <style>");
      
      out.println("      body");
      out.println("      {");
      out.println("         font: 20px/1.5 Arial, sans-serif;");
      out.println("      }");
      out.println();
      out.println("      table");
      out.println("      {");
      //out.println("         border: solid yellow 1px;");
      out.println("         padding: 4px;");
      out.println("      }");
      out.println();
      out.println("      .vertical-text");
      out.println("      {");
      out.println("         display: inline-block;");
      out.println("         overflow: hidden;");
      out.println("         width: 1.5em;");
      out.println("      }");
      out.println();
      out.println("      .vertical-text__inner");
      out.println("      {");
      out.println("         display: inline-block;");
      out.println("         white-space: nowrap;");
      out.println("         line-height: 1.5;");
      out.println("         transform: translate(0,100%) rotate(-90deg);");
      out.println("         -webkit-transform: translate(0,100%) rotate(-90deg);");
      out.println("         -ms-transform: translate(0,100%) rotate(-90deg);");
      out.println("         transform-origin: 0 0;");
      out.println("      }");
      out.println();
      out.println("      .vertical-text__inner:after");
      out.println("      {");
      out.println("         content: \"\";");
      out.println("         display: block;");
      out.println("         margin: -1.5em 0 100%;");
      out.println("      }");
      out.println();
      out.println("      td.subscription");
      out.println("      {");
      out.println("         border: solid black 2px;");
      out.println("         background-color: #EEEEEE;");
      out.println("         padding: 5px;");
      out.println("      }");
      out.println();
      out.println("      td.default_subscription");
      out.println("      {");
      out.println("         border: solid black 2px;");
      out.println("         background-color: #FFFF00;");
      out.println("         padding: 5px;");
      out.println("      }");
      out.println();
      out.println("      td.subscription_reference");
      out.println("      {");
      out.println("         border: solid black 2px;");
      out.println("         background-color: red;");
      out.println("         padding: 5px;");
      out.println("      }");
      out.println();
      out.println("      td.repeated_subscription");
      out.println("      {");
      out.println("         border: solid black 2px;");
      out.println("         background-color: #EEEEEE;");
      out.println("         padding: 5px;");
      out.println("         color: red;");
      out.println("         font-weight: bold;");
      out.println("      }");
      out.println();
      out.println("      .event");
      out.println("      {");
      out.println("         display: inline-block;");
      out.println("         padding: 10px;");
      out.println("         border: solid black 2px;");
      out.println("         border-radius: 15px;");
      out.println("         min-width: 200px;");
      out.println("      }");
      out.println();
      out.println("      .step");
      out.println("      {");
      out.println("         padding: 10px;");
      out.println("         border: solid black 2px;");
      out.println("         min-width: 200px;");
      out.println("      }");
      out.println();
//      out.println("      .transaction_begin");
//      out.println("      {");
//      out.println("         background-image: url('transaction_begin.gif');");
//      out.println("      }");
      out.println();
      out.println("      .core");
      out.println("      {");
      out.println("         background-color: #FFFF00;");
      out.println("      }");
      out.println();
      out.println("      .workpool");
      out.println("      {");
      out.println("         background-color: #50CB14;");
      out.println("      }");
      out.println();
      out.println("      .extension");
      out.println("      {");
      out.println("         background-color: #729FDC;");
      out.println("      }");
      out.println();
      out.println("      .repeat");
      out.println("      {");
      out.println("         padding: 10px;");
      out.println("         border: solid red 4px;");
      out.println("      }");
      out.println();
      out.println("      .repeat_group_label");
      out.println("      {");
      out.println("         color: red;");
      out.println("      }");
      
      
      //#trapezoid { border-bottom: 100px solid red; border-left: 50px solid transparent; border-right: 50px solid transparent; height: 0; width: 100px; }

   
      out.println("   </style>");
      out.println("</head>");
   }
   
   @Override
   public void visualize(Event event)
   {
      event = restructureWorkPool(event);
      
      PrintStream out = getStream();
      out.println("<html>");
      printStyle(out);
      //visualize(event, new Repeats(event, Subscription.class), out);
      visualize(event, new Repeats(event, Event.class), out);
      out.println("</html>");
      
   }
   
   private static class WorkPool
   {
      //placeholder for workpool restructuring
   }
   
   private Event restructureWorkPool(Event event)
   {
      Event nEvent = event.clone();
      
      if(nEvent.subscriptions != null)
      {
         for(Subscription subscription : nEvent.subscriptions)
         {
            Subscription workingSubscription = subscription;
            while(workingSubscription != null)
            {
               int s = workingSubscription == subscription ? 0 : 1; //skip first step for workpool trees
               
               if(workingSubscription.steps.size() <= s)
               {
                  workingSubscription = null;
               }
               else
               {
                  for(; s<workingSubscription.steps.size(); s++)
                  {
                     if(workingSubscription.steps.get(s).workPool != null)
                     {
                        String workPool = workingSubscription.steps.get(s).workPool;
                        
                        //move post-work pool steps to new subscription
                        Subscription wpSubs = workingSubscription.clone();
                        for(int i=0; i<s; i++)
                        {
                           wpSubs.steps.remove(0);
                        }
                        
                        while(s < workingSubscription.steps.size())
                        {
                           workingSubscription.steps.remove(workingSubscription.steps.size()-1);
                        }
                        
                        Step sS = new Step();
                        sS.name = workPool;
                        sS.stepClass = WorkPool.class;
                        sS.type = "Work Pool:";
                        Event sE = new Event();
                        sE.eventClass = WorkPool.class;
                        sE.type = workPool;
                        sE.subscriptions = Arrays.<Subscription>asList(wpSubs);
                        EventEmission ee = new EventEmission();
                        ee.min = 1;
                        ee.max = 1;
                        ee.event = sE;
                        
                        workingSubscription.steps.add(sS);
                        sS.emittedEvents.add(ee);
                        
                        //recursive call to restructured subscription
                        workingSubscription = wpSubs;
                        break;
                     }
                     else
                     {
                        for(EventEmission ee : workingSubscription.steps.get(s).emittedEvents)
                        {
                           ee.event = restructureWorkPool(ee.event);
                        }
                        
                        if(s == workingSubscription.steps.size()-1)
                        {
                           workingSubscription = null;
                           break;
                        }
                     }
                  }
               }
            }
         
         }
      }
      
      return nEvent;
   }   
   
   
   
   
   private void visualize(Event event, Repeats repeats, PrintStream out)
   {
      boolean isCore = isCore(event.eventClass);
      boolean isWorkPool = WorkPool.class.equals(event.eventClass);

      out.println("<table border='"+TABLE_BORDER+"'>");
      out.println("   <tr>");
      out.print("      <td><div class='event"+(isCore ? " core" : isWorkPool ? " workpool" : " extension")+"'><b>"+event.type+"</b>");
      
      if(!isWorkPool)
      {
         out.print("<br>Class: "+event.eventClass.getSimpleName());
         visualize(event.properties, repeats, out);
      }
      
      out.println("</div></td>");
      out.println("   </tr>");
      if(event.subscriptions != null)
      {
         out.println("<tr><td>");
         
         if(REMOVE_REPEATS && repeats.isRepeated(event) && repeats.getDepth(event) > MIN_REPEAT_WRAP_DEPTH)
         {
            if(repeats.getRepeatIndex(event) == 0)
            {
               //this is a referenced group...add a div wrapper
               out.println("<div class='repeat'>");
               out.println("<table border='"+TABLE_BORDER+"'>");
               
               String labelIndex = repeats.setUniqueLabel(event, "");

               out.println("   <tr>");
               out.println("      <td colspan='3'><span class='repeat_group_label'>"+"Subscription Set"+labelIndex+"</span></td>");
               out.println("   </tr>");
               
               int iChar = 97; //lower case a
               for(Subscription subscription : event.subscriptions)
               {
                  if(subscription instanceof ReferenceSubscription)
                  {
                     out.println("   <tr>");
                     out.println("      <td><img src='down_arrow.png'></td>");
                     out.println("   </tr>");
                     out.println("   <tr>");
                     out.println("      <td>(<i>recursive</i>)</td>");
                     out.println("   </tr>");
                  }
                  else
                  {
                     out.println("   <tr>");
                     out.println("      <td><img src='down_arrow.png'></td>");
                     out.println("   </tr>");
                     out.println("   <tr>");
                     out.println("      <td>");
                     String subscriptionName = "Subscription"+labelIndex;
                     if(event.subscriptions.size() > 0)
                     {
                        subscriptionName = subscriptionName +((char)iChar); 
                     }
                     visualize(subscription, repeats, out, subscriptionName);
                     out.println("      </td>");
                     out.println("   </tr>");
                  }
                  
                  iChar++;
               }
               
               out.println("</table>");
               out.println("</div>");
            }
            else
            {
               //reference earlier group
               String labelIndex = repeats.getLabel(event);
               out.println("<table border='"+TABLE_BORDER+"'>");
               out.println("   <tr>");
               out.println("      <td><img src='down_arrow.png'></td>");
               out.println("   </tr>");
               out.println("  <tr>");
               out.println("    <td>");
               visualizeReferenceSubscription(out, "Subscription Set"+labelIndex);
               out.println("    </td>");
               out.println("  </tr>");
               out.println("</table>");
            }
         }
         else
         {
            out.println("<table border='"+TABLE_BORDER+"'>");
            
            for(Subscription subscription : event.subscriptions)
            {
               if(subscription instanceof ReferenceSubscription)
               {
                  out.println("   <tr>");
                  out.println("      <td><img src='down_arrow.png'></td>");
                  out.println("   </tr>");
                  out.println("   <tr>");
                  out.println("      <td>(<i>recursive</i>)</td>");
                  out.println("   </tr>");
               }
               else
               {
                  out.println("   <tr>");
                  out.println("      <td><img src='down_arrow.png'></td>");
                  out.println("   </tr>");
                  out.println("   <tr>");
                  out.println("      <td>");
                  visualize(subscription, repeats, out, null);
                  out.println("      </td>");
                  out.println("   </tr>");
               }
            }
            
            out.println("</table>");
         }
         
         out.println("</td></tr>");
      }
      out.println("</table>");
   }

   @Override
   public void visualize(Subscription subscription)
   {

   }
   
   private void visualizeReferenceSubscription(PrintStream out, String subscriptionName)
   {
      out.println("<table border='"+TABLE_BORDER+"'>");
      out.println("   <tr>");
      out.println("      <td class='subscription_reference'><div class='vertical-text'><div class='vertical-text__inner'>"+"See: "+subscriptionName+"</div></div></td>");
      out.println("   </tr>");
      out.println("</table>");
   }
   
   private void visualize(Subscription subscription, Repeats repeats, PrintStream out, String subscriptionName)
   {
      out.println("<table border='"+TABLE_BORDER+"'>");
      out.println("   <tr>");
      
      String cls = "subscription";
      if("/com/cerner/fsi/oen/config/export/oen-default-config.xml".equals(subscription.sourceDefinition))
      {
         cls = "default_subscription";
      }
      
      if(subscriptionName != null)
      {
         out.println("      <td class='"+cls+"' rowspan='"+subscription.steps.size()+"'><div class='vertical-text'><div class='vertical-text__inner'>"+subscriptionName+subscriptionPropertiesToString(subscription.properties)+"</div></div></td>");
      }
      else
      {
         out.println("      <td class='"+cls+"' rowspan='"+subscription.steps.size()+"'><div class='vertical-text'><div class='vertical-text__inner'>"+"Subscription"+subscriptionPropertiesToString(subscription.properties)+"</div></div></td>");
      }
      
      out.println("      <td valign='top'><img src='right_arrow.png'></td>");
      
      if(subscription.steps.size() > 0)
      {
         visualize(subscription.steps.get(0), repeats, out);
      }
      else
      {
         out.println("<td>&nbsp;</td>");
      }

      out.println("   </tr>");
      for(int i=1; i<subscription.steps.size(); i++)
      {
         out.println("   <tr>");
         out.println("      <td valign='top'><img src='right_arrow.png'></td>");
         //out.println("      <td>");
         visualize(subscription.steps.get(i), repeats, out);
         //out.println("      </td>");
         out.println("   </tr>");    
      }
      out.println("</table>");
   }

// public void visualize(Subscription subscription, Repeats repeats, PrintStream out)
// {
//    visualize(subscription, repeats, out, true, null);
// }
//   
//   public void visualize(Subscription subscription, Repeats repeats, PrintStream out, boolean wrapRepeats, String subscriptionName)
//   {
//      if(wrapRepeats && REMOVE_REPEATS && repeats.isRepeated(subscription) && repeats.getDepth(subscription) > MIN_REPEAT_WRAP_DEPTH)
//      {
//         if(repeats.getRepeatIndex(subscription) == 0)
//         {
//            String label = repeats.setUniqueLabel(subscription, "Subscription");
//            //add a wrapper and output
//            out.println("<div class='repeat'>");
//            visualize(subscription, repeats, out, false, label);
//            out.println("</div>");
//         }
//         else
//         {
//            //add a reference
//            out.println("<table border='"+TABLE_BORDER+"'>");
//            out.println("   <tr>");
//            out.println("      <td class='subscription_reference' rowspan='"+subscription.steps.size()+"'><div class='vertical-text'><div class='vertical-text__inner'>"+"See: "+repeats.getLabel(subscription)+subscriptionPropertiesToString(subscription.properties)+"</div></div></td>");
//            out.println("   </tr>");
//            out.println("</table>");
//         }
//      }
//      else
//      {  
//         out.println("<table border='"+TABLE_BORDER+"'>");
//         out.println("   <tr>");
//         if(subscriptionName != null)
//         {
//            out.println("      <td class='repeated_subscription' rowspan='"+subscription.steps.size()+"'><div class='vertical-text'><div class='vertical-text__inner repeat_reference'>"+subscriptionName+subscriptionPropertiesToString(subscription.properties)+"</div></div></td>");
//         }
//         else
//         {
//            out.print("      <td class='subscription' rowspan='"+subscription.steps.size()+"'><div class='vertical-text'><div class='vertical-text__inner'>");
//            out.print("Subscription"+subscriptionPropertiesToString(subscription.properties));
//            out.print("</div></div></td>");
//            out.println();
//         }
//         
//         out.println("      <td valign='top'><img src='right_arrow.png'></td>");
//         //out.println("      <td>");
//         
//         if(subscription.steps.size() > 0)
//         {
//            visualize(subscription.steps.get(0), repeats, out);
//         }
//         else
//         {
//            out.println("<td>&nbsp;</td>");
//         }
//         //out.println("      </td>");
//         out.println("   </tr>");
//         for(int i=1; i<subscription.steps.size(); i++)
//         {
//            out.println("   <tr>");
//            out.println("      <td valign='top'><img src='right_arrow.png'></td>");
//            //out.println("      <td>");
//            visualize(subscription.steps.get(i), repeats, out);
//            //out.println("      </td>");
//            out.println("   </tr>");    
//         }
//         out.println("</table>");
//      }
//   }
   
   private static String subscriptionPropertiesToString(List<PropertyWrapper> properties)
   {
      final List<String> supressedProperties = Arrays.asList("filterName", "filterValue");
      
      StringBuilder builder = new StringBuilder();
      
      if(properties != null && properties.size() > 0)
      {
         boolean supressed = false;
         for(int i=0; i<properties.size(); i++)
         {
            PropertyWrapper p = properties.get(i);
            if(!supressedProperties.contains(p.getName()))
            {
               if(builder.length() == 0)
               {
                  builder.append(" (");
               }
               else
               {
                  builder.append(", ");
               }
               
               builder.append(p.getName()+": "+p.getValue());
            }
            else
            {
               supressed = true;
            }
         }
         
         if(supressed)
         {
            if(builder.length() == 0)
            {
               builder.append(" (");
            }
            else
            {
               builder.append(", ");
            }
            
            builder.append("...");
         }
         
         if(builder.length() > 0)
         {
            builder.append(")");
         }
      }
      
      return builder.toString();
   }

   @Override
   public void visualize(Step step)
   {
      // TODO Auto-generated method stub
      
   }

   public void visualize(Step step, Repeats repeats, PrintStream out)
   {
      boolean isCore = isCore(step.stepClass);
      boolean isWorkPool = WorkPool.class.equals(step.stepClass);
      //boolean isTransaction = step.stepClass.equals(TransactionStep.class);
      //boolean isBegin = ("begin".equals(getProperty(step.properties, "phase")));

      //out.println("<table border='"+TABLE_BORDER+"'>");
      //out.println("   <tr>");
      out.print("      <td valign='top'><div class='step"+(isCore ? " core": isWorkPool ? " workpool" : " extension")+"'><b>"+step.type+"</b>");
      
      if(!isWorkPool)
      {
         out.print("<br>Class: "+step.stepClass.getSimpleName());
         
         if(step.workPool != null)
         {
            out.print("<br>Work Pool: "+step.workPool);
         }
         
         visualize(step.properties, repeats, out);
      }
      
      out.println("</div></td>");
      out.println("         <td>");
      if(step.emittedEvents != null)
      {
         out.println("   <table border='"+TABLE_BORDER+"'>");
         for(EventEmission emission : step.emittedEvents)
         {
            out.println("<tr>");
            out.println("   <td valign='top'><img src='right_arrow.png'><br>("+emission.min+".."+(emission.max == EventEmission.UNBOUNDED_MAX ? "n" : emission.max)+")</td>");
            out.println("   <td>");
            visualize(emission.event, repeats, out);
            out.println("   </td>");
            out.println("</tr>");
         }
         out.println("   </table>");
      }
      out.println("      </td>");
      //out.println("   </tr>");
      //out.println("</table>");
   }
   
   protected void visualize(List<PropertyWrapper> properties, Repeats repeats, PrintStream out)
   {
      if(properties != null)
      {
         out.println("<br>Properties:<br>");
         for(PropertyWrapper property : properties)
         {
            out.println("&nbsp;&nbsp;"+property.getName()+": "+StringEscapeUtils.escapeHtml(property.getValue())+"<br>");
         }
      }
   }
   

   
   private PrintStream getStream()
   {
      PrintStream out;
      try
      {
         out = new PrintStream(filename);
      }
      catch (FileNotFoundException e)
      {
         //already checked up front
         throw new RuntimeException(e);
      }
      
      copyResources();
      
      return out;
   }
   
   private void copyResources()
   {
      File file = new File(filename);
      String parent = file.getParent();
      if(parent == null)
      {
         parent = ".";
      }
      
      for(String resourceFile : resourceFiles)
      {
         try
         {
            IOUtils.copy(getClass().getResourceAsStream(resourceFile), new FileOutputStream(parent + File.separator + resourceFile));
         }
         catch (FileNotFoundException e)
         {
            throw new RuntimeException(e);
         }
         catch (IOException e)
         {
            throw new RuntimeException(e);
         }
      }
   }
}
