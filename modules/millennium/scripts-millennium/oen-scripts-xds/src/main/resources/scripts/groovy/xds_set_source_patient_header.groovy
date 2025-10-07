def sourcePatientIdentifierRoots = oen_headers.get("oen.hl7v3.query.parameter.patient_identifier.roots")
def sourcePatientIdentifierExtensions = oen_headers.get("oen.hl7v3.query.parameter.patient_identifier.extensions")

if (sourcePatientIdentifierRoots != null
   && sourcePatientIdentifierRoots.length == 1
   && sourcePatientIdentifierExtensions != null
   && sourcePatientIdentifierExtensions.length == 1) {
   
   oen_exchange_headers.set("oen.xds.pix.response.source_patient_identifier.hl7v2_cx",
      sourcePatientIdentifierExtensions[0] + "^^^&" + sourcePatientIdentifierRoots[0] + "&ISO")
}