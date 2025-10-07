
package com.cerner.fsi.oen.visualization;

import java.util.Stack;

public class TempTest
{
   public static void main(String[] args)
   {
      Stack<Integer> stack = new Stack<Integer>();
      stack.push(1);
      stack.push(2);
      stack.push(3);
      
      System.out.println(stack.get(0));
      System.out.println(stack.get(1));
      System.out.println(stack.get(2));

      System.out.println(stack.search(1));
      System.out.println(stack.search(2));
      System.out.println(stack.search(3));
   }
   
   
}
