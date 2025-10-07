import groovy.sql.Sql
import java.util.Calendar
import java.sql.Timestamp

def sql = new Sql(oenDataSource);
def contributorSystemCd = oen_headers.get("oen.contributor_system_cd")
def siDocumentInfoIds = oen_headers.get("oen.xds.si_document_info_ids")
def ebXmlResponseStatus = oen_headers.get("oen.ebxml.response.success")
def success = (ebXmlResponseStatus != null && ebXmlResponseStatus) 
def siMessageLogId = oen_headers.get("oen.audit.message_log_id")
def action = oen_headers.get("oen.soap.action")
def response = ebXmlResponseStatus != null ? oen_message.payloadRaw : null
def curtime = new Timestamp(Calendar.getInstance(oenTimeZone).getTimeInMillis())
def isProvideAndRegister = (action == "urn:ihe:iti:2007:ProvideAndRegisterDocumentSet-b")

//If it's success it's either provide and register (3 - submitted) or register on demand (2 - registered)
//If it's not success then it's a failure (4)
def statusFlag = (success ? (isProvideAndRegister ? 3 : 2) : 4) 

log.debug("contributorSystemCd=$contributorSystemCd,"
+ "siDocumentInfoIds=$siDocumentInfoIds,"
+ "ebXmlResponseStatus=$ebXmlResponseStatus,"
+ "success=$success,"
+ "siMessageLogId=$siMessageLogId,"
+ "action=$action,"
+ "response=$response,"
+ "curtime=$curtime,"
+ "statusFlag=$statusFlag,")


def siRepoRegReltnQuery = "select si_repo_reg_reltn_id from si_repo_reg_reltn where contributor_system_cd = :pContributorSystemCd and si_document_info_id in (:pSiDocumentInfoIds)"

sql.eachRow(siRepoRegReltnQuery, [pContributorSystemCd: contributorSystemCd, pSiDocumentInfoIds: siDocumentInfoIds.join(',')])
 { row ->

   sql.withTransaction {

      def longTextId

      if ((statusFlag == 4) && (ebXmlResponseStatus != null)) {

         longTextId = sql.firstRow("select long_data_seq.nextval from dual").nextval

         sql.execute("""
            insert into long_text (
               long_text_id,
               updt_cnt, updt_dt_tm, updt_id, updt_task, updt_applctx,
               active_ind, active_status_cd, active_status_dt_tm, active_status_prsnl_id,
               parent_entity_name, parent_entity_id,
               long_text
               )
               values (
               $longTextId,
               1, $curtime, 0, 0, 0,
               1, 0, $curtime, 0,
               'SI_REPO_REG_RELTN', $row.si_repo_reg_reltn_id,
               $response
               )
         """)
      }

      log.debug("row=$row,longTextId=$longTextId")

      def ackSiMessageLogId
      if (response != null) {
         ackSiMessageLogId = siMessageLogId
         siMessageLogId = null
      }

      sql.executeUpdate """
         update si_repo_reg_reltn set
            request_status_flag = nvl($statusFlag, request_status_flag),
            si_message_log_id = nvl($siMessageLogId, si_message_log_id),
            ack_si_message_log_id = nvl($ackSiMessageLogId, ack_si_message_log_id),
            long_text_id = nvl($longTextId, long_text_id)
            where si_repo_reg_reltn_id = $row.si_repo_reg_reltn_id
      """
   }
}