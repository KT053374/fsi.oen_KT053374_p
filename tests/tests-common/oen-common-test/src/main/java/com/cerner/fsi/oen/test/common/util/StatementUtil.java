package com.cerner.fsi.oen.test.common.util;

/**
 * This class contains simple utility functions for working with SQL statements.
 * 
 * @author Ryan Brush
 */
public class StatementUtil
{
   /**
    * Expands a variable at the given index of an SQL string to be a list of multiple variables. For
    * instance,
    * 
    * <pre>
    * select name from person where person_id in (?)
    * </pre>
    * 
    * Can be expanded to accept multiple person IDs. For example, if the function is called like
    * this:
    * 
    * <pre>
    * expand(&quot;select name from person where person_id in (?)&quot;, 1, 5);
    * </pre>
    * 
    * The returned string will be:
    * 
    * <pre>
    * select name from person where person_id in (?, ?, ?, ?, ?)
    * </pre>
    * 
    * In addition there is support for expanding tuple with length greater than 1.
    * 
    * <pre>
    * select name from person where (person_id, person_type_cd) in ((?,?))
    * </pre>
    * 
    * Can be expanded to accept multiple person IDs. For example, if the function is called like
    * this:
    * 
    * <pre>
    * expand(&quot;select name from person where (person_id, person_type_cd) in ((?,?))&quot;, 1, 3);
    * </pre>
    * 
    * The returned string will be:
    * 
    * <pre>
    * select name from person where (person_id, person_type_cd) in ((?,?), (?,?), (?,?))
    * </pre>
    * 
    * Because the resulting string adds bind variables, the offset of subsequent bind variables of
    * the statement will be adjusted by the number of items added in the expand. Consumers of the
    * resulting statement must take this into account.
    * <p>
    * This function does not validate the correctness of the provided SQL, so a malformed input will
    * result in a malformed result.
    * <p>
    * Then expanding tuples of length > 1, the bindIndex provided must be the first bind variable of
    * the tuple. Failure to pass the correct index may yield an malformed result.
    * 
    * @param sql
    *           The SQL string to be expanded. The string must follow the JDBC PreparedStatement
    *           conventions.
    * @param bindIndex
    *           The one-based index of the bind variable to be expanded.
    * @param count
    *           The number of items to be contained in the expanded clause.
    * @return The expanded string suitable for use in a PreparedStatement.
    * @throws IllegalArgumentException
    *            if the given sql string does not contain the expended index
    * @throws IllegalArgumentException
    *            if bindIndex or count are not greater than zero.
    */
   public static String expand(String sql, int bindIndex, int count)
   {
      if (sql == null || sql.length() == 0)
         throw new IllegalArgumentException("Invalid SQL string");

      if (bindIndex <= 0)
         throw new IllegalArgumentException("bindIndex parameter must be greater than zero");

      if (count <= 0)
         throw new IllegalArgumentException("count parameter must be greater than zero");

      int[] offset = locateOffset(sql, bindIndex);

      if (offset[0] == -1)
         throw new IllegalArgumentException("SQL string did not contain bind variable at index " + bindIndex);

      String tuple = sql.substring(offset[0], offset[1]);

      // The required of the string can be estimated by the pre-expanded string
      // and number of variables to be expanded.
      StringBuilder buffer = new StringBuilder(sql.length() + count * 4);

      // Preserve the SQL string up to the expression being expanded
      String head = sql.substring(0, offset[0]);

      // Preserve the SQL string after the expression being expanded
      String tail = sql.substring(offset[1]);

      buffer.append(head);

      // There is always at least one item to be expanded.
      buffer.append(tuple);

      // Append the rest of the string
      for (int i = 1; i < count; ++i)
      {
         buffer.append(", ").append(tuple);
      }

      buffer.append(tail);

      return buffer.toString();
   }

   /**
    * Locates the offset (begin/end) of the string for the bind variable tuple at the given index.
    * Returns -1 if no bind variable can be found.
    */
   private static int[] locateOffset(String sql, int bindIndex)
   {
      // Offset is initially negative one as the search
      // starts after it.
      int[] offset = new int[2];
      offset[0] = -1;
      offset[1] = -1;

      // Look for subsequent bind variables until the one
      // with the desired index is found.
      for (int current = 0; current < bindIndex; ++current)
      {
         offset[0] = sql.indexOf('?', offset[0] + 1);
      }

      if (offset[0] == -1)
         return offset;

      // check if bind variable is in a tuple of size > 1, if so, move the
      // offset to the end of the tuple.
      boolean foundBindVariable = false;
      offset[1] = offset[0] + 1;
      char c = sql.charAt(offset[1]);
      while (c != ')')
      {
         if (c == '?')
            foundBindVariable = true;
         c = sql.charAt(++offset[1]);
      }

      // If another bind variable was found, this the tuple has
      // length greater than 1.
      if (foundBindVariable)
      {
         // need to back up start offset to the '('.
         while (sql.charAt(--offset[0]) != '(')
            ;
         // need to move end offset one more ')'
         while (sql.charAt(++offset[1]) != ')')
            ;
      }

      return offset;
   }
}
