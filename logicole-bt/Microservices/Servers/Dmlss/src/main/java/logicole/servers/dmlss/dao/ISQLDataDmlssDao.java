package logicole.servers.dmlss.dao;

import logicole.common.datamodels.dmlss.DmlssOrg;
import logicole.common.datamodels.dmlss.DmlssWebServiceClient;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.realproperty.staging.*;
import logicole.common.datamodels.space.staging.*;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ISQLDataDmlssDao {

	@Select("select org_serial, loc_field_1, mil_service_id, org_id, org_nm  from org order by org_id")
	@Results({
			@Result(property = "serial", column = "org_serial"),
			@Result(property = "locField1", column = "loc_field_1"),
			@Result(property = "milServiceId", column = "mil_service_id"),
			@Result(property = "orgId", column = "org_id"),
			@Result(property = "orgName", column = "org_nm")
	})
	List<DmlssOrg> getOrgData();


	@Select("select org.org_id, i.installation_cd, i.install_name FROM installation i, org WHERE org.org_cat_cd = 'ORG' AND org.org_host_mtf_ind = 'Y' AND i.inactive_ind = 'N'  ")
	@Results({
			@Result(property = "installationCode", column = "installation_cd"),
			@Result(property = "installationName", column = "install_name"),
			@Result(property = "siteDodaac", column = "org_id")
	})
	List<StagingInstallation> getInstallation();

	@Select("SELECT i.install_name,i.installation_cd , s.site_code,org.org_id,s.site_name,s.site_uid " +
			" FROM installation i, installation_site s, org " +
			" WHERE org.org_cat_cd = 'ORG' AND " +
			" org.org_host_mtf_ind = 'Y' AND " +
			" i.inactive_ind = 'N' AND " +
			" i.install_serial = s.install_serial ")
	@Results({
			@Result(property = "installationName", column = "install_name"),
			@Result(property = "installationCode", column = "installation_cd"),
			@Result(property = "siteCode", column = "site_code"),
			@Result(property = "siteDodaac", column = "org_id"),
			@Result(property = "siteName", column = "site_name"),
			@Result(property = "rpsuid", column = "site_uid"),

	})
	List<StagingSite> getDmlssInstallationSite();

	@Select("SELECT org.org_id,i.install_name,installation_site.site_uid,installation_site.site_name,f.facility_serial, " +
			" f.facility_num, f.facility_name,f.facility_rpuid, n.note_serial, n.note_txt, n.note_dt " +
			" FROM facility f, installation i, installation_site, org, facility_note n " +
			" WHERE f.facility_serial = n.facility_serial " +
			" AND f.install_serial = i.install_serial " +
			" AND i.inactive_ind = 'N' " +
			" AND i.install_serial = installation_site.install_serial " +
			" AND org.org_cat_cd = 'ORG' " +
			" AND org.org_host_mtf_ind = 'Y' " +
			" and i.inactive_ind = 'N' ")
	@Results({
			@Result(property = "siteDodaac", column = "org_id"),
			@Result(property = "installationName", column = "install_name"),
			@Result(property = "rpsuid", column = "site_uid"),
			@Result(property = "siteName", column = "site_name"),
			@Result(property = "dmlssFacilitySerial", column = "facility_serial"),
			@Result(property = "facilityNumber", column = "facility_num"),
			@Result(property = "facilityName", column = "facility_name"),
			@Result(property = "facilityRpuid", column = "facility_rpuid"),
			@Result(property = "dmlssNoteSerial", column = "note_serial"),
			@Result(property = "note", column = "note_txt"),
			@Result(property = "noteDate", column = "note_dt"),

	})
	List<StagingFacilityNote> getFacilityNote();


	@Select("SELECT org.org_id                                       AS siteDodaac,  " +
			"       install_name                                     AS installationName,  " +
			"       installation_cd                                  AS installationCode,  " +
			"       installation_site.site_uid                       AS rpsuid,         " +
			"       installation_site.site_name                      AS siteName,  " +
			"       facility_serial                                  AS dmlssFacilitySerial,  " +
			"       facility_num                                     AS facilityNumber,  " +
			"       facility_name                                    AS facilityName,  " +
			"       facility_rpuid                                   AS facilityRpuid,  " +
			"       state.state_abbr                                 AS addressStateAbbr,  " +
			"       state.state_txt                                  AS addressStateName,  " +
			"       alt_poc.Org_Name                                 AS alternatePocOrgName,  " +
			"       alt_poc.division                                 AS alternatePocDivision,  " +
			"       alt_poc.first_name                               AS alternatePocFirstName,  " +
			"       alt_poc.last_name                                AS alternatePocLastName,  " +
			"       facility_location.facility_loc_txt               AS locationText,  " +
			"       f.assigned_acres                                 AS assignedAcres,  " +
			"       f.city                                           AS addressCity,  " +
			"       condition_code.condition_cd                      AS conditionCodeRefName,  " +
			"       f.cntry                                          AS addressCountry,  " +
			"       f.gross_area                                     AS measurementPrimaryAreaValue,  " +
			"       f.maint_zone                                     AS maintZone,  " +
			"       f.original_cost                                  AS originalCost,  " +
			"       fm_construct_type.fm_construct_type_cd           AS constructionTypeRefType,  " +
			"       f.property_record_cd                             AS propertyRecord,  " +
			"       record_type.record_type                          AS recordTypeRefCode,  " +
			"       to_char(f.stat_cond_dt,'mm/dd/yyyy')            AS statementConditionReqDate,  " +
			"       f.stat_cond_ind                                  AS statementConditionReqIndicator,  " +
			"       f.street_1                                       AS addressStreetNumber,  " +
			"       f.street_2                                       AS addressStreetName,  " +
			"       facility_type.fac_type                           AS facilityTypeRefName,  " +
			"       f.zip_cd                                         AS addressPostalCode,  " +
			"       primary_poc.Org_Name                             AS primaryOrgName,  " +
			"       primary_poc.division                             AS primaryOrgDivision,  " +
			"       primary_poc.first_name                           AS primaryPocFirstName,  " +
			"       primary_poc.last_name                            AS primaryPocLastName,  " +
			"       f.inactive_ind                                   AS recordInActiveInd,  " +
			"       main_catcd.category_cd                           AS categoryCode,  " +
			"       main_catcd.category_cd_txt                       AS categoryCodeName,  " +
			"       main_catcd.mil_svc_branch                        AS categoryCodeServiceAgency,  " +
			"       f.equiv_ind                                      AS equivalencyReqIndicator,  " +
			"       to_char(f.equiv_dt,'mm/dd/yyyy')                AS equivalencyDate,  " +
			"       f.jcaho_id                                       AS jcahoId,  " +
			"       f.fac_local_use_tx                               AS localUseText,  " +
			"       f.create_user_id                                 AS createUser,  " +
			"       to_char(f.create_date,'mm/dd/yyyy')             AS createDate,  " +
			"       f.update_user_id                                 AS updateUser,  " +
			"       to_char(f.update_date,'mm/dd/yyyy')             AS updateDate,  " +
			"       f.gross_area_um1                                 AS primaryAreaValue,  " +
			"       f.gross_area_um2                                 AS measurementSecondAreaValue,  " +
			"       f.gross_area_um3                                 AS measurementThirdAreaValue,  " +
			"       real_property_asset_type.rpa_type_cd             AS rpaTypeRefCode,  " +
			"       facility_interest_type.interest_type_cd          AS rpaInterestTypeRefCode,  " +
			"       f.command_clmnt_cd                               AS rpaCommandClaimantRefCode,  " +
			"       facility_operate_status.operate_stat_cd          AS rpaOperationStatusRefCode,  " +
			"       f.utilize_rate                                   AS rpaUtilization,  " +
			"       f.annual_operate_cost                            AS annualOperatingCost,  " +
			"       facility_mission_dpndncy_type.mission_dpndncy_cd AS missionDependencyCode,  " +
			"       facility_funct_capability.funct_cap_cd           AS rpaCurrentUseFunctionRefCode,  " +
			"       f.facility_desc_tx                               AS rpaDescription,  " +
			"       fin_rpt_org.dod_org_cd                           AS financialReportingOrgRefCode,  " +
			"       f.neighborhood_nm                                AS rpaNeighborhoodName,  " +
			"       design_catcd.category_cd                         AS rpaDesignCategoryCode,  " +
			"       design_catcd.category_cd_txt                     AS rpaDesignCategoryName,  " +
			"       design_catcd.mil_svc_branch                      AS rpaDesignCategoryServiceBranch,  " +
			"       facility_sustainability.sustain_cd               AS rpaSustainabilityRefCode,  " +
			"       f.facility_qrate                                 AS facilityQrate,  " +
			"       f.est_use_life_qty                               AS estimateUsefulQty,  " +
			"       replace_org.dod_org_cd                           AS replacementFundingOrgRefCode,  " +
			"       replace_fund.funding_source_cd                   AS replacementFundRefCode,  " +
			"       replace_fund.funding_source_nm                   AS replacementFundRefName,  " +
			"       modern_fund.funding_source_cd                    AS modernizationFundRefCode,  " +
			"       modern_fund.funding_source_nm                    AS modernizationFundRefName,  " +
			"       modern_org.dod_org_cd                            AS modernizationOrgRefCode,  " +
			"       facility_construct_mat.construct_mat_cd          AS rpaConstructionMaterialRefCode,  " +
			"       facility_ada_compliance.ada_compliance_cd        AS adaComplianceRefCode,  " +
			"       f.floor_above_qty                                AS floorsAboveGround,  " +
			"       f.floor_below_qty                                AS floorsBelowGround,  " +
			"       f.total_cap_imprvmnt_amt                         AS totalCapitalImproveAmount,  " +
			"       f.cip_phase_ind                                  AS cipPhaseIndicator,  " +
			"       f.handicap_ind                                   AS handicappedAccessible,  " +
			"       to_char(f.year_built,'mm/dd/yyyy')               AS yearBuilt,  " +
			"       f.replacement_cost                               AS plantReplacementValue,  " +
			"       facility_site_rpt_code.site_rpt_cd               AS siteReportingComponentRefCode,  " +
			"       acq_fund.funding_source_cd                       AS acquisitionFundRefCode,  " +
			"       acq_fund.funding_source_nm                       AS acquisitionFundRefName,  " +
			"       acq_org.dod_org_cd                               AS acquisitionFundingOrgRefCode,  " +
			"       fm_historic_code.fm_historic_cd                  AS rpaHistoricStatusRefCode,  " +
			"       fm_validator.validator_title_tx 		         AS validationUserName,  " +
			"       f.validation_user_id                             AS validationUserId,  " +
			"       to_char(f.validation_dt,'mm/dd/yyyy')           AS validationDate,  " +
			"       f.facility_guid                                  AS builderFacilityGuid,  " +
			"       f.complex_guid                                   AS builderComplexGuid,  " +
			"       f.ci_condition_index_num                         AS conditionCIIndexNumber,  " +
			"       f.fi_functionality_index_num                     AS conditionFIIndexNumber,  " +
			"       f.pi_performance_index_num                       AS conditionPIIndexNumber,  " +
			"       f.fci_facility_cond_index_num                    AS conditionFCIIndexNumber,  " +
			"       f.condition_index_capture_dt                     AS conditionIndexDate,  " +
			"       fm_validator.validator_title_tx                  AS validationUserTitle,  " +
			"       f.builder_sync_ind                               AS builderSyncInd,  " +
			"       to_char(f.rpa_placed_in_svc_dt,'mm/dd/yyyy')    AS rpaPlacedInServiceDate,  " +
			"       to_char(f.acquisition_dt,'mm/dd/yyyy')           AS acquisitionDate,  " +
			"       to_char(f.dmles_modified_dt,'mm/dd/yyyy')       AS dmlesModifiedDate  " +
			"  FROM facility f,  " +
			"       installation i,  " +
			"       org,  " +
			"       state,  " +
			"       (SELECT poc.first_name,  " +
			"               poc.last_name,  " +
			"               poc.poc_serial,  " +
			"               organization.org_name,  " +
			"               Organization.Division  " +
			"          FROM poc,  " +
			"               ORGANIZATION,  " +
			"               poc_type_poc  " +
			"         WHERE poc.poc_serial = poc_type_poc.poc_serial(+) AND  " +
			"               poc_type_poc.poc_type_cd = 'F' AND  " +
			"               poc_type_poc.fm_org_serial = organization.org_serial) alt_poc,  " +
			"       facility_location,  " +
			"       condition_code,  " +
			"       fm_construct_type,  " +
			"       record_type,  " +
			"       facility_type,  " +
			"       (SELECT poc.first_name,  " +
			"               poc.last_name,  " +
			"               poc.poc_serial,  " +
			"               organization.org_name,  " +
			"               Organization.Division  " +
			"          FROM poc,  " +
			"               ORGANIZATION,  " +
			"               poc_type_poc  " +
			"         WHERE poc.poc_serial = poc_type_poc.poc_serial(+) AND  " +
			"               poc_type_poc.poc_type_cd = 'F' AND  " +
			"               poc_type_poc.fm_org_serial = organization.org_serial) primary_poc,  " +
			"       category_code main_catcd,  " +
			"       installation_site,  " +
			"       real_property_asset_type,  " +
			"       facility_interest_type,  " +
			"       facility_operate_status,  " +
			"       facility_mission_dpndncy_type,  " +
			"       facility_funct_capability,  " +
			"       dod_organization fin_rpt_org,  " +
			"       category_code design_catcd,  " +
			"       facility_sustainability,  " +
			"       dod_organization replace_org,  " +
			"       fm_funding_source replace_fund,  " +
			"       fm_funding_source modern_fund,  " +
			"       dod_organization modern_org,  " +
			"       facility_construct_mat,  " +
			"       facility_ada_compliance,  " +
			"       facility_site_rpt_code,  " +
			"       fm_funding_source acq_fund,  " +
			"       dod_organization acq_org,  " +
			"       fm_historic_code,  " +
			"       fm_validator  " +
			"       WHERE f.install_serial = i.install_serial AND  " +
			"       i.inactive_ind = 'N' AND  " +
			"       org.org_cat_cd = 'ORG' AND  " +
			"       org.org_host_mtf_ind = 'Y' AND  " +
			"       f.state_serial = state.state_serial(+) AND  " +
			"       f.alternate_poc = alt_poc.poc_serial(+) AND  " +
			"       f.facility_loc_id = facility_location.facility_loc_id(+) AND  " +
			"       f.condition_serial = condition_code.condition_serial(+) AND  " +
			"       f.fm_construct_type_serial = fm_construct_type.fm_construct_type_serial(+) AND  " +
			"       f.record_type_serial = Record_Type.Record_Type_Serial(+) AND  " +
			"       f.fac_type_serial = facility_type.fac_type_serial(+) AND  " +
			"       f.primary_poc = primary_poc.poc_serial(+) AND  " +
			"       f.main_cat_cd_serial = main_catcd.category_serial(+) AND  " +
			"       f.site_serial = installation_site.site_serial(+) AND  " +
			"       f.rpa_type_cd_serial = real_property_asset_type.rpa_type_cd_serial(+) AND  " +
			"       f.interest_type_serial = facility_interest_type.interest_type_serial(+) AND  " +
			"       f.operate_stat_serial = facility_operate_status.operate_stat_serial(+) AND  " +
			"       f.mission_dpndncy_serial = facility_mission_dpndncy_type.mission_dpndncy_serial(+) AND  " +
			"       f.funct_cap_serial = facility_funct_capability.funct_cap_serial(+) AND  " +
			"       f.fin_report_org_serial = fin_rpt_org.dod_org_serial(+) AND  " +
			"       f.design_use_cat_cd = design_catcd.category_serial(+) AND  " +
			"       f.sustain_serial = facility_sustainability.sustain_serial(+) AND  " +
			"       f.replace_org_serial = replace_org.dod_org_serial(+) AND  " +
			"       f.replace_fund_serial = replace_fund.fm_funding_source_serial(+) AND  " +
			"       f.modern_fund_serial = modern_fund.fm_funding_source_serial(+) AND  " +
			"       f.modern_org_serial = modern_org.dod_org_serial(+) AND  " +
			"       f.construct_mat_serial = facility_construct_mat.construct_mat_serial(+) AND  " +
			"       f.ada_compliance_serial = facility_ada_compliance.ada_compliance_serial(+) AND  " +
			"       f.site_rpt_cd_serial = facility_site_rpt_code.site_rpt_cd_serial(+) AND  " +
			"       f.acq_fund_serial = acq_fund.fm_funding_source_serial(+) AND  " +
			"       f.acq_org_serial = acq_org.dod_org_serial(+) AND  " +
			"       f.fm_historic_code_serial = fm_historic_code.fm_historic_code_serial(+) AND  " +
			"       f.fm_validator_serial = fm_validator.fm_validator_serial(+) ")
	List<StagingFacility> getFacility();


	@Select("SELECT org.org_id                    AS siteDodaac,  " +
			"       i.install_name                AS installationName,  " +
			"       installation_site.site_uid    AS rpsuid,  " +
			"       installation_site.site_name   AS siteName,  " +
			"       f.facility_serial             AS dmlssFacilitySerial,  " +
			"       alloc.alloc_serial            AS dmlssAllocSerial,  " +
			"       f.facility_num                AS facilityNumber,  " +
			"       f.facility_name               AS facilityName,  " +
			"       f.facility_rpuid              AS facilityRpuid,  " +
			"       user_org.dod_org_cd           AS userOrganizationRefCode,  " +
			"       sustain_Fund.Main_Account_Cd  AS sustainmentFundRefCode,  " +
			"       sustain_Fund.Main_Account_Nm  AS sustainmentFundRefName,  " +
			"       sustain_Org.dod_org_cd        AS sustainmentOrgRefCode,  " +
			"       operate_fund.main_account_cd  AS operationalFundRefCode,  " +
			"       operate_fund.main_account_nm  AS operationalFundRefName,  " +
			"       operate_org.dod_org_cd        AS operationalOrgRefCode,  " +
			"       category_code.category_cd     AS categoryCode,  " +
			"       category_code.category_cd_txt AS categoryCodeName,  " +
			"       category_code.mil_svc_branch  AS categoryCodeServiceAgency,  " +
			"       alloc.size_qty                AS sizeQty,  " +
			"       alloc.size_uom_cd             AS sizeQtyUom,  " +
			"       alloc.shared_use_ind          AS sharedUseType,  " +
			"       reimb_agrmt.agrmnt_suprt_cd   AS reimbAgrmntSupportRefCode  " +
			"  FROM facility                    f,  " +
			"       installation                i,  " +
			"       installation_site,  " +
			"       org,  " +
			"       facility_allocation         alloc,  " +
			"       dod_organization            user_org,  " +
			"       main_account                sustain_fund,  " +
			"       dod_organization            sustain_org,  " +
			"       main_account                operate_fund,  " +
			"       dod_organization            operate_org,  " +
			"       category_code,  " +
			"       facility_reimb_agrmnt_suprt reimb_agrmt  " +
			"  WHERE f.facility_serial = alloc.facility_serial AND  " +
			"       f.install_serial = i.install_serial AND  " +
			"       i.inactive_ind = 'N' AND  " +
			"       i.install_serial = installation_site.install_serial AND  " +
			"       org.org_cat_cd = 'ORG' AND  " +
			"       alloc.user_org_serial = user_org.dod_org_serial(+) AND  " +
			"       alloc.sustain_fund_serial = sustain_fund.main_account_serial(+) AND  " +
			"       alloc.sustain_org_serial = sustain_org.dod_org_serial(+) AND  " +
			"       alloc.operate_fund_serial = operate_fund.main_account_serial(+) AND  " +
			"       alloc.operate_org_serial = operate_org.dod_org_serial(+) AND  " +
			"       alloc.category_serial = category_code.category_serial(+) AND  " +
			"       alloc.agrmnt_suprt_serial = reimb_agrmt.agrmnt_suprt_serial(+) AND  " +
			"       org.org_host_mtf_ind = 'Y'  ")
	List<StagingFacilityAllocation> getFacilityAllocation();

	@Select("SELECT org.org_id                    AS siteDodaac,  " +
			"       i.install_name                AS installationName,  " +
			"       installation_site.site_uid    AS rpsuid,  " +
			"       installation_site.site_name   AS siteName,  " +
			"       f.facility_serial             AS dmlssFacilitySerial,  " +
			"       config.facility_config_serial AS dmlssConfigSerial,  " +
			"       f.facility_num                AS facilityNumber,  " +
			"       f.facility_name               AS facilityName,  " +
			"       f.facility_rpuid              AS facilityRpuid,  " +
			"       category_code.category_cd     AS designCategoryCode,  " +
			"       category_code.category_cd_txt AS designCategoryCodeName,  " +
			"       category_code.mil_svc_branch  AS designCatCodeServiceAgency,  " +
			"       config.design_use_size_qty    AS designSizeQty,  " +
			"       config.design_use_size_uom_cd AS designSizeUom  " +
			"  FROM facility          f,  " +
			"       installation      i,  " +
			"       installation_site,  " +
			"       org,  " +
			"       facility_config   config,  " +
			"       category_code  " +
			" WHERE f.install_serial = i.install_serial AND  " +
			"       i.inactive_ind = 'N' AND  " +
			"       i.install_serial = installation_site.install_serial AND  " +
			"       f.facility_serial = config.facility_serial AND  " +
			"       config.category_serial = category_code.category_serial(+) AND  " +
			"       org.org_cat_cd = 'ORG' AND  " +
			"       org.org_host_mtf_ind = 'Y'  ")
	List<StagingFacilityConfiguration> getFacilityConfiguration();

	@Select("SELECT org.org_id                                       AS siteDodaac,  "+
			"       i.install_name                                   AS installationName,  "+
			"       installation_site.site_uid                       AS rpsuid,         "+
			"       installation_site.site_name                      AS siteName,  "+
			"       f.facility_serial                                AS dmlssFacilitySerial,  "+
			"       f.facility_num                                   AS facilityNumber,  "+
			"       f.facility_name                                  AS facilityName,  "+
			"       f.facility_rpuid                                 AS facilityRpuid,  "+
			"       category_code.category_cd                        AS functionalCategoryCode,  "+
			"       category_code.category_cd_txt                    AS functionalCategoryCodeName,  "+
			"       category_code.mil_svc_branch                     AS functionalCatCodeServiceAgency,  "+
			"       cat.func_gross_area                              AS functionalGrossAreaValue,  "+
			"       category_fac.fac_um                              AS functionalGrossAreaUom,  "+
			"       cat.prim_loc                                     AS primaryLocation  "+
			"FROM   facility f,  "+
			"       installation i,  "+
			"       installation_site,  "+
			"       org,  "+
			"       facility_cat_cd cat,  "+
			"       category_code,  "+
			"       category_fac  "+
			"WHERE  f.facility_serial = cat.facility_serial and  "+
			"       cat.category_serial = category_code.category_serial and  "+
			"       category_code.category_serial = category_fac.category_serial and  "+
			"       f.install_serial = i.install_serial AND  "+
			"       i.inactive_ind = 'N' AND   "+
			"       i.install_serial = installation_site.install_serial and  "+
			"       org.org_cat_cd = 'ORG' and  "+
			"       org.org_host_mtf_ind = 'Y'  " )
	List<StagingFacilityFunction> getFacilityFunction();

	@Select("SELECT org.org_id                          AS siteDodaac,  "+
			"       i.install_name                      AS installationName,  "+
			"       installation_site.site_uid          AS rpsuid,  "+
			"       installation_site.site_name         AS siteName,  "+
			"       f.facility_serial                   AS dmlssFacilitySerial,  "+
			"       facility_occupancy.facoccp_serial   AS dmlssOccupancySerial,  "+
			"       f.facility_num                      AS facilityNumber,  "+
			"       f.facility_name                     AS facilityName,  "+
			"       f.facility_rpuid                    AS facilityRpuid,  "+
			"       occupancy_type.occupancy_type       AS occupancyTypeRefType,  "+
			"       construction_type.construction_type AS nfpaConstructionTypeRefName  "+
			"  FROM facility           f,  "+
			"       facility_occupancy,  "+
			"       occupancy_type,  "+
			"       construction_type,  "+
			"       installation       i,  "+
			"       installation_site,  "+
			"       org  "+
			" WHERE f.install_serial = i.install_serial AND  "+
			"       i.inactive_ind = 'N' AND  "+
			"       f.facility_serial = facility_occupancy.facility_serial AND  "+
			"       facility_occupancy.occupy_type_serial = occupancy_type.occupy_type_serial(+) AND  "+
			"       facility_occupancy.construct_serial = construction_type.construct_serial(+) AND  "+
			"       i.install_serial = installation_site.install_serial AND  "+
			"       org.org_cat_cd = 'ORG' AND  "+
			"       org.org_host_mtf_ind = 'Y'  ")
	List<StagingFacilityOccupancy> getFacilityOccupancy();

	@Select("SELECT org.org_id                          AS siteDodaac,  "+
			"       i.install_name                      AS installationName,  "+
			"       installation_site.site_uid          AS rpsuid,  "+
			"       installation_site.site_name         AS siteName,  "+
			"       f.facility_serial                   AS dmlssFacilitySerial,  "+
			"       f.facility_num                      AS facilityNumber,  "+
			"       f.facility_name                     AS facilityName,  "+
			"       f.facility_rpuid                    AS facilityRpuid,  "+
			"       p.permit_num                        AS permitNumber,  "+
			"       o.org_name                          AS permitOrgName,  "+
			"       o.division                          AS permitOrgDivision,  "+
			"       to_char(p.exp_dt,'mm/dd/yyyy')      AS expirationDate,  "+
			"       to_char(p.issue_dt,'mm/dd/yyyy')    AS issueDate,  "+
			"       pt.permit_type_txt                  AS permitTypeName,  "+
			"       p.purpose                           AS purpose,  "+
			"       p.regulatory_req                    AS regulatoryRequirement  "+
			"  FROM facility           f,  "+
			"       permit             p,  "+
			"       installation       i,  "+
			"       installation_site,  "+
			"       ORGANIZATION       o,  "+
			"       Permit_Type        pt,  "+
			"       org  "+
			" WHERE f.install_serial = i.install_serial AND  "+
			"       i.inactive_ind = 'N' AND   "+
			"       f.facility_serial = p.facility_serial AND  "+
			"       p.org_serial = o.org_serial AND  "+
			"       p.permit_type_serial = pt.permit_type_serial AND  "+
			"       i.install_serial = installation_site.install_serial AND  "+
			"       org.org_cat_cd = 'ORG' AND  "+
			"       org.org_host_mtf_ind = 'Y'  ")
	List<StagingFacilityPermit> getFacilityPermit();

	@Select("SELECT org.org_id                          AS siteDodaac,  "+
			"       i.install_name                      AS installationName,  "+
			"       installation_site.site_uid          AS rpsuid,  "+
			"       installation_site.site_name         AS siteName,  "+
			"       f.facility_serial                   AS dmlssFacilitySerial,  "+
			"       f.facility_num                      AS facilityNumber,  "+
			"       f.facility_name                     AS facilityName,  "+
			"       f.facility_rpuid                    AS facilityRpuid,  "+
			"       event.event_type_cd                 AS assetReviewTypeRefCode,  "+
			"       event.event_name                    AS assetReviewDescription,  "+
			"       to_char(facility_event.fac_event_dt,'mm/dd/yyyy')         AS reviewDate,  "+
			"       facility_event.asset_review_fmv_amt AS fairMarketValue,  "+
			"       facility_event.key_event_id         AS assetReviewIdentifier  "+
			"  FROM facility          f,  "+
			"       installation      i,  "+
			"       installation_site,  "+
			"       org,  "+
			"       facility_event,  "+
			"       event  "+
			" WHERE f.install_serial = i.install_serial AND  "+
			"       i.inactive_ind = 'N' AND   "+
			"       f.facility_serial = facility_event.facility_serial AND  "+
			"       facility_event.event_serial = event.event_serial AND  "+
			"       i.install_serial = installation_site.install_serial AND  "+
			"       org.org_cat_cd = 'ORG' AND  "+
			"       org.org_host_mtf_ind = 'Y'  ")
	List<StagingFacilityReview> getFacilityReview();




	@Select("SELECT DISTINCT org.org_id                   AS siteDodaac, " +
			"       i.install_name               AS installationName, " +
			"       installation_site.site_uid   AS rpsuid, " +
			"       installation_site.site_name  AS siteName, " +
			"       f.facility_serial            AS dmlssFacilitySerial, " +
			"       f.facility_num               AS facilityNumber, " +
			"       f.facility_name              AS facilityName, " +
			"       f.facility_rpuid             AS facilityRpuid, " +
			"       r.room_floor_num             AS floorNumber " +
			
			"FROM room                r, " +
			"     facility            f, " +
			"     installation        i, " +
			"     installation_site, " +
			"     org " +
			"WHERE r.facility_serial      = f.facility_serial " +
			"  AND f.install_serial       = i.install_serial " +
			"  AND i.inactive_ind         = 'N' " +
			"  AND i.install_serial       = installation_site.install_serial " +
			"  AND org.org_cat_cd         = 'ORG' " +
			"  AND org.org_host_mtf_ind   = 'Y' " +
			"  AND r.room_floor_num is not null " +
			"  AND r.inactive_ind         = 'N' "
	)
	List<StagingFloor> getRoomFloor();
	
	@Select("SELECT siteOrg.org_id                  AS siteOrgId, " +
			"       siteOrg.Org_Nm                  AS siteName," +
			"       o.org_serial                    AS custOrgSerial," +
			"       o.org_id                        AS customerOrgId," +
			"       o.org_nm                        AS customerName," +
			"       mm.ric                          AS sosCd," +
			"       c.pocs_send_catalog_ind         AS isSendItemCatalogEnabled," +
			"       c.ehr_send_equipment_ind        AS isSendEquipmentCatalogEnabled," +
			"       c.pocs_guid                     AS dmlssEndpointClientGuid " +
			"FROM customer              c, " +
			"     org                   o, " +
			"     mm_service            mm, " +
			"     org                   mmOrg, " +
			"     org                   siteOrg, " +
			"     http_endpoint_client  hec " +
			"WHERE c.org_serial     = o.org_serial" +
			"  AND mm.org_serial    = mmOrg.Org_Serial" +
			"  AND mmOrg.Mtf_Serial = siteOrg.Org_Serial" +
			"  AND c.pocs_guid      = hec.http_endpoint_client_guid" +
			"  AND hec.delete_ind   = 'N'" +
			"  AND c.pocs_guid      IS NOT NULL"
	)
	@Results({
			@Result(property = "siteOrgId", column = "siteOrgId" ),
			@Result(property = "siteName", column = "siteName" ),
			@Result(property = "custOrgSerial", column = "custOrgSerial" ),
			@Result(property = "customerOrgId", column = "customerOrgId" ),
			@Result(property = "customerName", column = "customerName" ),
			@Result(property = "sosCd", column = "sosCd" ),
			@Result(property = "sendItemCatalogEnabledFlag", column = "isSendItemCatalogEnabled" ),
			@Result(property = "sendEquipmentCatalogEnabledFlag", column = "isSendEquipmentCatalogEnabled" ),
	})
	List<EhrSiteCustomer> getDmlssEhrSiteCustomers();

	@Select("SELECT " +
			"   hec.http_endpoint_client_guid      AS dmlssEndpointClientGuid," +
			"   hec.http_endpoint_client_nm        AS endpointClientName, " +
			"   hec.pki_dn                         AS endpointClientPkiDN, " +
			"   wscc.web_svc_client_nm             AS webServiceClientName, " +
			"   wscc.web_svc_host_url_tx           AS webServiceClientHostUrl, " +
			"   wscc.enabled_ind                   AS webServiceClientIsEnabled, " +
			"   wscc.retries_num                   AS webServiceClientRetries, " +
			"   wscc.conn_timeout_open_seconds_tm  AS webServiceClientOpenTimeout, " +
			"   wscc.conn_timeout_send_seconds_tm  AS webServiceClientSendTimeout, " +
			"   wscc.conn_timeout_rcv_seconds_tm   AS webServiceClientReceiveTimeout, " +
			"   wscc.conn_timeout_close_seconds_tm AS webServiceClientCloseTimeout " +
			"FROM http_endpoint_client          hec, " +
			"   web_svc_client_config         wscc, " +
			"   http_ep_client_web_svc_client hecwsc " +
			"WHERE hec.http_endpoint_client_guid = hecwsc.http_endpoint_client_guid " +
			"   AND hecwsc.web_svc_client_cfg_serial = wscc.web_svc_client_cfg_serial "
	)
	@Results({
			@Result(property = "dmlssEndpointClientGuid", column = "dmlssEndpointClientGuid"),
			@Result(property = "endpointClientName", column = "endpointClientName"),
			@Result(property = "webServiceClientName", column = "webServiceClientName"),
			@Result(property = "endpointClientPkiDN", column = "endpointClientPkiDN"),
			@Result(property = "webServiceClientHostUrl", column = "webServiceClientHostUrl"),
			@Result(property = "webServiceClientIsEnabled", column = "webServiceClientIsEnabled"),
			@Result(property = "webServiceClientRetries", column = "webServiceClientRetries"),
			@Result(property = "webServiceClientOpenTimeout", column = "webServiceClientOpenTimeout"),
			@Result(property = "webServiceClientSendTimeout", column = "webServiceClientSendTimeout"),
			@Result(property = "webServiceClientReceiveTimeout", column = "webServiceClientReceiveTimeout"),
			@Result(property = "webServiceClientCloseTimeout", column = "webServiceClientCloseTimeout")
	})
	public List<DmlssWebServiceClient> getDmlssWebServiceClients();

	@Select("SELECT 'test' as result FROM dual" )
	public String testConnectivity();

}
