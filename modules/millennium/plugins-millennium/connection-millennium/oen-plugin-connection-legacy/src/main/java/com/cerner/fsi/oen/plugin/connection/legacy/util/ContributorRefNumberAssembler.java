package com.cerner.fsi.oen.plugin.connection.legacy.util;

import java.text.NumberFormat;

/**
 * <code>ContributorRefNumberAssembler</code> assembles contributor reference numbers.
 * 
 * @author [System Integration]
 */
public class ContributorRefNumberAssembler
{
   // the maximum length of the reference number
   private static final int MAX_LEN = 48;

   /**
    * Truncates the reference number to the specified number of digits. Since the reference number is provided as a string, and we
    * want to preserve the lower order digits, we trim the string from the end to the front. Basically, we are removing the extra
    * leading digits.
    * 
    * @param referenceNumber
    *           The reference number to truncate.
    * @param significantDigits
    *           The number of significant digits to keep.
    * @return The truncated reference number.
    */
   private static String truncateRefNumber(String referenceNumber, int significantDigits)
   {
      final int length = referenceNumber.length();

      // is the string too long?
      if (length > significantDigits)
      {
         // yes, so truncate it.
         referenceNumber = referenceNumber.substring((length - significantDigits), referenceNumber.length());
      }

      return referenceNumber;
   }

   /**
    * This function formats the sequence number according to the following specifications. 1) Zero pads the sequence if its less
    * than ten digits long. <br>
    * 2) Truncates the sequence to ten digits if the sequence is too large.
    * 
    * @param sequence
    *           The sequence to format.
    * @return The formated sequence number.
    */
   private static String formatSequence(long sequence)
   {
      final NumberFormat nf = NumberFormat.getInstance();

      // pad the sequence number if necessary, but make sure it doesn't exceed 10 digits
      nf.setMinimumIntegerDigits(10);
      nf.setMaximumIntegerDigits(10);
      // we do not want the digits to be grouped... we don't want 9999999999 to look like 9,999,999,999
      nf.setGroupingUsed(false);

      return nf.format(sequence);
   }

   /**
    * Generates a contributor reference number using the provided parameters. This method doesn't validate whether the interface Id
    * or the sequence number passed to it is valid or not. The consumer must make sure that the data passed to this method is valid.
    * 
    * @param interfaceId
    *           The interface ID.
    * @param sequenceNum
    *           The current sequence number.
    * @param baseContribRefNumber
    *           The base or provided contributor reference number.
    * @return The generated contributor reference number.
    */
   public static String createReferenceNumber(String interfaceId, long sequenceNum, String baseContribRefNumber)
   {
      final StringBuilder builder = new StringBuilder(MAX_LEN);

      builder.append(interfaceId);
      builder.append(ContributorRefNumberAssembler.formatSequence(sequenceNum));

      // were we provided a contributor reference number to start with?
      if ((baseContribRefNumber != null) && (baseContribRefNumber.length() > 0))
      {
         // yes, so append it
         builder.append("~");
         // the reference number can only be so long, so truncate it removing the leading digits
         builder.append(ContributorRefNumberAssembler.truncateRefNumber(baseContribRefNumber, (MAX_LEN - builder.length())));
      }

      return builder.toString();
   }
}
