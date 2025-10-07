import groovy.sql.Sql

def sql = new Sql(oenDataSource)
def contributorSystemCd = oen_headers.get("oen.contributor_system_cd")
def affinityDomainOID = oen_headers.get("oen.xds.affinity_domain_oid")

if (affinityDomainOID == null)
{
	affinityDomainOID = sql.firstRow("""
		select
    		so.oid_txt
    	from
    		si_oid so,
    		contributor_system c    		
 		where
 			c.contributor_system_cd = $contributorSystemCd
 			and	so.entity_type = 'ORGANIZATION'
 			and so.entity_id = c.organization_id 
 			and so.active_ind = 1
 	""")?.oid_txt
 	
 	oen_headers.set("oen.xds.affinity_domain_oid", affinityDomainOID)	
}