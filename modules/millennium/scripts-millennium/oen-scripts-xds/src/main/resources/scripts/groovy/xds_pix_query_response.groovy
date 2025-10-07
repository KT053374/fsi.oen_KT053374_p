
def dataSourceRoots = oen_headers.get("oen.hl7v3.query.parameter.data_source.roots")
def assigningAuthorities = oen_headers.get("oen.xds.pix.response.patient_identifier.roots")
def patientIdents = oen_headers.get("oen.xds.pix.response.patient_identifier.extensions")

if (dataSourceRoots != null
   && dataSourceRoots.length == 1 // Assume we have asked for the data source (assigning authority) of one specific affinity domain.
   && assigningAuthorities != null
   && patientIdents != null
   && assigningAuthorities.length == patientIdents.length) {

   def dataSourceRoot = dataSourceRoots[0]

   for (i in 0..assigningAuthorities.length) {

      def assigningAuthority = assigningAuthorities[0]
      def patientIdent = patientIdents[0]

      // The assigning authority of the affinity domain is in the list.
      if (dataSourceRoot.equals(assigningAuthority)) {

         oen_exchange_headers.set("oen.xds.pix.response.patient_identifier.hl7v2_cx",
               patientIdent + "^^^&" + assigningAuthority + "&ISO")
      }
   }
}
