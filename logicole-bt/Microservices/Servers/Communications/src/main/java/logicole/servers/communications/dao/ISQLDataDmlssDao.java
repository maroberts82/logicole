package logicole.servers.communications.dao;

import logicole.common.datamodels.dmlss.*;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.record.Notes;
import logicole.common.datamodels.equipment.record.Product;
import logicole.common.datamodels.equipment.request.SiteNerCustomer;
import logicole.common.datamodels.realproperty.staging.*;

import org.apache.ibatis.annotations.*;
import org.apache.ibatis.type.JdbcType;

import java.util.List;
import java.util.Set;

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

    @Select("SELECT org.org_id AS siteDodaac, "          +
            "i.install_name AS installationName, "       +
            "installation_site.site_uid AS rpsuid, "     +
            "installation_site.site_name AS siteName, "  +
            "f.facility_serial AS dmlssFacilitySerial, " +
            "f.facility_num AS facilityNumber, "   +
            "f.facility_name AS facilityName, "    +
            "f.facility_rpuid AS facilityRpuid, "  +
            "n.note_serial AS dmlssNoteSerial, " +
            "n.note_txt AS note, " +
            "to_char(n.note_dt,'mm/dd/yyyy') AS noteDate " +
			" FROM facility f, installation i, installation_site, org, facility_note n " +
			" WHERE f.facility_serial = n.facility_serial " +
			" AND f.install_serial = i.install_serial " +
			" AND i.inactive_ind = 'N' " +
			" AND i.install_serial = installation_site.install_serial " +
			" AND org.org_cat_cd = 'ORG' " +
			" AND org.org_host_mtf_ind = 'Y' " +
			" and i.inactive_ind = 'N' ")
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


    @Select(
            "SELECT org.org_id                     AS siteDodaac, " +
			"       i.install_name                AS installationName,  " +
			"       installation_site.site_uid    AS rpsuid,  " +
			"       installation_site.site_name   AS siteName,  " +
			"       f.facility_serial             AS dmlssFacilitySerial,  " +
			"       alloc.alloc_serial            AS dmlssAllocSerial,  " +
			"       f.facility_num                AS facilityNumber,  " +
			"       f.facility_name               AS facilityName,  " +
			"       f.facility_rpuid              AS facilityRpuid,  " +
			"       user_org.dod_org_cd           AS userOrganizationRefCode,  " +
                    "       sustain_Fund.Funding_Source_Cd AS sustainmentFundRefCode, " +
                    "       sustain_Fund.Funding_Source_Nm AS sustainmentFundRefName, " +
			"       sustain_Org.dod_org_cd        AS sustainmentOrgRefCode,  " +
                    "       operate_fund.funding_source_cd AS operationalFundRefCode, " +
                    "       operate_fund.funding_source_nm AS operationalFundRefName, " +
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
                    "       fm_funding_source           sustain_fund, " +
			"       dod_organization            sustain_org,  " +
                    "       fm_funding_source           operate_fund, " +
			"       dod_organization            operate_org,  " +
			"       category_code,  " +
			"       facility_reimb_agrmnt_suprt reimb_agrmt  " +
                    " WHERE f.facility_serial = alloc.facility_serial " +
                    "   AND f.install_serial = i.install_serial " +
                    "   AND i.inactive_ind = 'N' " +
                    "   AND i.install_serial = installation_site.install_serial " +
                    "   AND org.org_cat_cd = 'ORG' " +
                    "   AND alloc.user_org_serial = user_org.dod_org_serial(+) " +
                    "   AND alloc.sustain_fund_serial = sustain_fund.fm_funding_source_serial(+) " +
                    "   AND alloc.sustain_org_serial = sustain_org.dod_org_serial(+) " +
                    "   AND alloc.operate_fund_serial = operate_fund.fm_funding_source_serial(+) " +
                    "   AND alloc.operate_org_serial = operate_org.dod_org_serial(+) " +
                    "   AND alloc.category_serial = category_code.category_serial(+) " +
                    "   AND alloc.agrmnt_suprt_serial = reimb_agrmt.agrmnt_suprt_serial(+) " +
                    "   AND org.org_host_mtf_ind = 'Y' ")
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
            "       org.org_host_mtf_ind = 'Y' AND " +
            "       f.facility_serial = " + " #{facilitySerial} "
    )
    List<StagingFacilityConfiguration> getDmlssFacilityConfigurationByFacilityId(Integer facilitySerial);

    @Select("SELECT org.org_id                                       AS siteDodaac,  " +
            "       i.install_name                                   AS installationName,  " +
            "       installation_site.site_uid                       AS rpsuid,         " +
            "       installation_site.site_name                      AS siteName,  " +
            "       f.facility_serial                                AS dmlssFacilitySerial,  " +
            "       f.facility_num                                   AS facilityNumber,  " +
            "       f.facility_name                                  AS facilityName,  " +
            "       f.facility_rpuid                                 AS facilityRpuid,  " +
            "       category_code.category_cd                        AS functionalCategoryCode,  " +
            "       category_code.category_cd_txt                    AS functionalCategoryCodeName,  " +
            "       category_code.mil_svc_branch                     AS functionalCatCodeServiceAgency,  " +
            "       cat.func_gross_area                              AS functionalGrossAreaValue,  " +
            "       category_fac.fac_um                              AS functionalGrossAreaUom,  " +
            "       cat.prim_loc                                     AS primaryLocation  " +
            "FROM   facility f,  " +
            "       installation i,  " +
            "       installation_site,  " +
            "       org,  " +
            "       facility_cat_cd cat,  " +
            "       category_code,  " +
            "       category_fac  " +
            "WHERE  f.facility_serial = cat.facility_serial and  " +
            "       cat.category_serial = category_code.category_serial and  " +
            "       category_code.category_serial = category_fac.category_serial and  " +
            "       f.install_serial = i.install_serial AND  " +
            "       i.inactive_ind = 'N' AND   " +
            "       i.install_serial = installation_site.install_serial and  " +
            "       org.org_cat_cd = 'ORG' and  " +
            "       org.org_host_mtf_ind = 'Y'  ")
	List<StagingFacilityFunction> getFacilityFunction();

    @Select("SELECT org.org_id                          AS siteDodaac,  " +
            "       i.install_name                      AS installationName,  " +
            "       installation_site.site_uid          AS rpsuid,  " +
            "       installation_site.site_name         AS siteName,  " +
            "       f.facility_serial                   AS dmlssFacilitySerial,  " +
            "       facility_occupancy.facoccp_serial   AS dmlssOccupancySerial,  " +
            "       f.facility_num                      AS facilityNumber,  " +
            "       f.facility_name                     AS facilityName,  " +
            "       f.facility_rpuid                    AS facilityRpuid,  " +
            "       occupancy_type.occupancy_type       AS occupancyTypeRefType,  " +
            "       construction_type.construction_type AS nfpaConstructionTypeRefName  " +
            "  FROM facility           f,  " +
            "       facility_occupancy,  " +
            "       occupancy_type,  " +
            "       construction_type,  " +
            "       installation       i,  " +
            "       installation_site,  " +
            "       org  " +
            " WHERE f.install_serial = i.install_serial AND  " +
            "       i.inactive_ind = 'N' AND  " +
            "       f.facility_serial = facility_occupancy.facility_serial AND  " +
            "       facility_occupancy.occupy_type_serial = occupancy_type.occupy_type_serial(+) AND  " +
            "       facility_occupancy.construct_serial = construction_type.construct_serial(+) AND  " +
            "       i.install_serial = installation_site.install_serial AND  " +
            "       org.org_cat_cd = 'ORG' AND  " +
			"       org.org_host_mtf_ind = 'Y'  ")
	List<StagingFacilityOccupancy> getFacilityOccupancy();

    @Select("SELECT org.org_id                          AS siteDodaac,  " +
            "       i.install_name                      AS installationName,  " +
            "       installation_site.site_uid          AS rpsuid,  " +
            "       installation_site.site_name         AS siteName,  " +
            "       f.facility_serial                   AS dmlssFacilitySerial,  " +
            "       facility_occupancy.facoccp_serial   AS dmlssOccupancySerial,  " +
            "       f.facility_num                      AS facilityNumber,  " +
            "       f.facility_name                     AS facilityName,  " +
            "       f.facility_rpuid                    AS facilityRpuid,  " +
            "       occupancy_type.occupancy_type       AS occupancyTypeRefType,  " +
            "       construction_type.construction_type AS nfpaConstructionTypeRefName  " +
            "  FROM facility           f,  " +
            "       facility_occupancy,  " +
            "       occupancy_type,  " +
            "       construction_type,  " +
            "       installation       i,  " +
            "       installation_site,  " +
            "       org  " +
            " WHERE f.install_serial = i.install_serial AND  " +
            "       i.inactive_ind = 'N' AND  " +
            "       f.facility_serial = facility_occupancy.facility_serial AND  " +
            "       facility_occupancy.occupy_type_serial = occupancy_type.occupy_type_serial(+) AND  " +
            "       facility_occupancy.construct_serial = construction_type.construct_serial(+) AND  " +
            "       i.install_serial = installation_site.install_serial AND  " +
            "       org.org_cat_cd = 'ORG' AND  " +
            "       org.org_host_mtf_ind = 'Y' AND " +
            "       f.facility_serial = " + " #{facilitySerial} "
    )
    List<StagingFacilityOccupancy> getFacilityOccupancyByFacilityId(Integer facilitySerial);

    @Select("SELECT org.org_id                          AS siteDodaac,  " +
            "       i.install_name                      AS installationName,  " +
            "       installation_site.site_uid          AS rpsuid,  " +
            "       installation_site.site_name         AS siteName,  " +
            "       f.facility_serial                   AS dmlssFacilitySerial,  " +
            "       f.facility_num                      AS facilityNumber,  " +
            "       f.facility_name                     AS facilityName,  " +
            "       f.facility_rpuid                    AS facilityRpuid,  " +
            "       p.permit_num                        AS permitNumber,  " +
            "       o.org_name                          AS permitOrgName,  " +
            "       o.division                          AS permitOrgDivision,  " +
            "       to_char(p.exp_dt,'mm/dd/yyyy')      AS expirationDate,  " +
            "       to_char(p.issue_dt,'mm/dd/yyyy')    AS issueDate,  " +
            "       pt.permit_type_txt                  AS permitTypeName,  " +
            "       p.purpose                           AS purpose,  " +
            "       p.regulatory_req                    AS regulatoryRequirement  " +
            "  FROM facility           f,  " +
            "       permit             p,  " +
            "       installation       i,  " +
            "       installation_site,  " +
            "       ORGANIZATION       o,  " +
            "       Permit_Type        pt,  " +
            "       org  " +
            " WHERE f.install_serial = i.install_serial " +
            "   AND i.inactive_ind = 'N' " +
            "   AND f.facility_serial = p.facility_serial " +
            "   AND p.org_serial = o.org_serial (+)  " +
            "   AND p.permit_type_serial = pt.permit_type_serial " +
            "   AND i.install_serial = installation_site.install_serial " +
            "   AND org.org_cat_cd = 'ORG' " +
            "   AND org.org_host_mtf_ind = 'Y' ")
	List<StagingFacilityPermit> getFacilityPermit();

    @Select("SELECT org.org_id                          AS siteDodaac,  " +
            "       i.install_name                      AS installationName,  " +
            "       installation_site.site_uid          AS rpsuid,  " +
            "       installation_site.site_name         AS siteName,  " +
            "       f.facility_serial                   AS dmlssFacilitySerial,  " +
            "       f.facility_num                      AS facilityNumber,  " +
            "       f.facility_name                     AS facilityName,  " +
            "       f.facility_rpuid                    AS facilityRpuid,  " +
            "       p.permit_num                        AS permitNumber,  " +
            "       o.org_name                          AS permitOrgName,  " +
            "       o.division                          AS permitOrgDivision,  " +
            "       to_char(p.exp_dt,'mm/dd/yyyy')      AS expirationDate,  " +
            "       to_char(p.issue_dt,'mm/dd/yyyy')    AS issueDate,  " +
            "       pt.permit_type_txt                  AS permitTypeName,  " +
            "       p.purpose                           AS purpose,  " +
            "       p.regulatory_req                    AS regulatoryRequirement  " +
            "  FROM facility           f,  " +
            "       permit             p,  " +
            "       installation       i,  " +
            "       installation_site,  " +
            "       ORGANIZATION       o,  " +
            "       Permit_Type        pt,  " +
            "       org  " +
            " WHERE f.install_serial = i.install_serial " +
            "   AND i.inactive_ind = 'N' " +
            "   AND f.facility_serial = p.facility_serial " +
            "   AND p.org_serial = o.org_serial (+)  " +
            "   AND p.permit_type_serial = pt.permit_type_serial " +
            "   AND i.install_serial = installation_site.install_serial " +
            "   AND org.org_cat_cd = 'ORG' " +
            "   AND org.org_host_mtf_ind = 'Y' " +
            "   AND f.facility_serial = #{facility_serial} "
    )
    List<StagingFacilityPermit> getFacilityPermitById(Integer facility_serial);


    @Select("SELECT org.org_id                          AS siteDodaac,  " +
            "       i.install_name                      AS installationName,  " +
            "       installation_site.site_uid          AS rpsuid,  " +
            "       installation_site.site_name         AS siteName,  " +
            "       f.facility_serial                   AS dmlssFacilitySerial,  " +
            "       f.facility_num                      AS facilityNumber,  " +
            "       f.facility_name                     AS facilityName,  " +
            "       f.facility_rpuid                    AS facilityRpuid,  " +
            "       event.event_type_cd                 AS assetReviewTypeRefCode,  " +
            "       event.event_name                    AS assetReviewDescription,  " +
            "       to_char(facility_event.fac_event_dt,'mm/dd/yyyy')         AS reviewDate,  " +
            "       facility_event.asset_review_fmv_amt AS fairMarketValue,  " +
            "       facility_event.key_event_id         AS assetReviewIdentifier  " +
            "  FROM facility          f,  " +
            "       installation      i,  " +
            "       installation_site,  " +
            "       org,  " +
            "       facility_event,  " +
            "       event  " +
            " WHERE f.install_serial = i.install_serial AND  " +
            "       i.inactive_ind = 'N' AND   " +
            "       f.facility_serial = facility_event.facility_serial AND  " +
            "       facility_event.event_serial = event.event_serial AND  " +
            "       i.install_serial = installation_site.install_serial AND  " +
            "       org.org_cat_cd = 'ORG' AND  " +
			"       org.org_host_mtf_ind = 'Y'  ")
	List<StagingFacilityReview> getFacilityReview();

    @Select("SELECT " +
            "   org.org_id                          AS siteDodaac, " +
            "   i.install_name                      AS installationName, " +
            "   installation_site.site_uid          AS rpsuid, " +
            "   installation_site.site_name         AS siteName, " +
            "   f.facility_serial                   AS dmlssFacilitySerial, " +
            "   f.facility_num                      AS facilityNumber, " +
            "   f.facility_name                     AS facilityName, " +
            "   f.facility_rpuid                    AS facilityRpuid, " +
            "   n.file_name                         AS fileName, " +
            "   n.file_serial                       AS fileSerial, " +
            "   n.file_type                         AS fileType, " +
            "   dmlss_files.file_date                         AS fileDate " +
            "FROM " +
            "   facility f, " +
            "   installation i, " +
            "   installation_site, " +
            "   org, " +
            "   facility_file n,  " +
            "   dmlss_files  " +
            "WHERE " +
            "   f.facility_serial = #{facilitySerial} AND " +
            "   f.facility_serial = n.facility_serial " +
            "   AND f.install_serial = i.install_serial " +
            "   AND i.inactive_ind = 'N' " +
            "   AND i.install_serial = installation_site.install_serial " +
            "   AND org.org_cat_cd = 'ORG' " +
            "   AND org.org_host_mtf_ind = 'Y' " +
            "   AND dmlss_files.dmlss_file_serial = n.file_serial " +

            "   AND i.inactive_ind = 'N' "
    )

    List<StagingFacilityAttachment> getFacilityAttachments(@Param("facilitySerial") Integer facilitySerial);

    @Select("SELECT " +
            "   org.org_id                          AS siteDodaac, " +
            "   i.install_name                      AS installationName, " +
            "   installation_site.site_uid          AS rpsuid, " +
            "   installation_site.site_name         AS siteName, " +
            "   f.facility_serial                   AS dmlssFacilitySerial, " +
            "   f.facility_num                      AS facilityNumber, " +
            "   f.facility_name                     AS facilityName, " +
            "   f.facility_rpuid                    AS facilityRpuid, " +
            "   n.file_name                         AS fileName, " +
            "   n.file_serial                       AS fileSerial, " +
            "   n.file_type                         AS fileType, " +
            "   dmlss_files.file_date                         AS fileDate " +
            "FROM " +
            "   facility f, " +
            "   installation i, " +
            "   installation_site, " +
            "   org, " +
            "   facility_file n,  " +
            "   dmlss_files  " +
            "WHERE " +
            "   f.facility_serial = n.facility_serial " +
            "   AND f.install_serial = i.install_serial " +
            "   AND i.inactive_ind = 'N' " +
            "   AND i.install_serial = installation_site.install_serial " +
            "   AND org.org_cat_cd = 'ORG' " +
            "   AND org.org_host_mtf_ind = 'Y' " +
            "   AND dmlss_files.dmlss_file_serial = n.file_serial " +

            "   AND i.inactive_ind = 'N' "
    )

    List<StagingFacilityAttachment> getAllFacilityAttachments();

    @Select("SELECT " +
            "   dmlss_files.file_contents                       AS fileContents " +
            "FROM " +
            "   facility_file " +
            "   inner join dmlss_files on facility_file.file_serial = dmlss_files.dmlss_file_serial " +
            "WHERE " +
            "   facility_file.file_serial = #{facilityFileSerial} " +
            "   and facility_file.facility_serial = #{facilitySerial} "
    )
    @Results({
            @Result(property = "blobData", javaType=byte[].class, column="fileContents", jdbcType= JdbcType.BLOB)
    })

    byte[] getFacilityAttachmentBytes(@Param("facilitySerial") Integer facilitySerial, @Param("facilityFileSerial") Integer facilityFileSerial);

    @Select("SELECT " +
            "   siteOrg.org_id                  AS siteOrgId, " +
            "   siteOrg.Org_Nm                  AS siteName," +
            "   o.org_serial                    AS custOrgSerial," +
            "   o.org_id                        AS customerOrgId," +
            "   o.org_nm                        AS customerName," +
            "   mm.ric                          AS sosCd," +
            "   c.pocs_send_catalog_ind         AS isSendItemCatalogEnabled," +
            "   c.ehr_send_equipment_ind        AS isSendEquipmentCatalogEnabled," +
            "   c.pocs_guid                     AS dmlssEndpointClientGuid " +
            "FROM " +
            "   customer c, " +
            "   org o, " +
            "   mm_service mm, " +
            "   org mmOrg, " +
            "   org siteOrg, " +
            "   http_endpoint_client hec " +
            "WHERE " +
            "   c.org_serial = o.org_serial" +
            "   AND mm.org_serial = mmOrg.Org_Serial" +
            "   AND mmOrg.Mtf_Serial = siteOrg.Org_Serial" +
            "   AND c.pocs_guid = hec.http_endpoint_client_guid" +
            "   AND hec.delete_ind = 'N'" +
            "   AND c.pocs_guid IS NOT NULL"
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
    public List<EhrSiteCustomer> getDmlssEhrSiteCustomers();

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

    @Select("SELECT 'test' as result FROM dual")
	public String testConnectivity();

    @Select("SELECT me.me_id,\n" +
            "       dmlss.fwcache.GetSite_org_id AS siteDodaac,\n" +
            "       ei.ei_accntbl_cd AS eiAccntblCd,\n" +
            "       ei.ei_maint_reqr_cd AS eiMaintReqrCd,\n" +
            "       d.devc_lf_expctn_qty AS devclfExpctnQty,\n" +
            "       d.device_text AS deviceText,\n" +
            "       dc.device_cls_text AS deviceClassText,\n" +
            "       mc.item_id AS itemId,\n" +
            "       me.me_acq_cost_qty - me.me_discount_amt + me.me_trade_in_amt + me.me_transport_amt + me.me_installtion_amt +\n" +
            "       me.me_other_misc_amt + me.me_upgrade_cst_amt AS totalAqcCost,\n" +
            "       customer_view.mtf_org_id AS mtfOrgID,\n" +
            "       customer_view.mtf_org_nm AS mtfOrgNM,\n" +
            "       customer_view.mtf_org_serial AS mtfOrgSerial,\n" +
            "       customer_view.mtf_em_serial AS mtfEMSerial,\n" +
            "       customer_view.cust_org_nm AS custOrgNM,\n" +
            "       customer_view.org_id AS orgID,\n" +
            "       customer_view.custdn_poc_ser AS custdnPocSer,\n" +
            "       customer_view.custodian_name AS custodianName,\n" +
            "       customer_view.custodian_phone AS custodianPhone,\n" +
            "       sub_custodian.last_name || NVL2(sub_custodian.last_name, ',', '') || sub_custodian.first_name AS subCustodianName,\n" +
            "       sub_custodian.phone_num_1 AS subCustodianPH,\n" +
            "       assemblage_view.assembly_org_nm AS assemblyOrgNM,\n" +
            "       assemblage_view.assembly_org_id AS assemblyOrgID,\n" +
            "       assemblage_view.assembly_mtf_ser AS assemblyMtfSer,\n" +
            "       assemblage_view.assm_inst_descr AS assmInstDescr,\n" +
            "       assemblage_view.assm_num_detail AS assmNumDetail,\n" +
            "       assemblage_view.assm_descr_detail AS assmDescrDetail,\n" +
            "       (SELECT COUNT(*)\n" +
            "          FROM dmlss.am_instance\n" +
            "         WHERE am_instance.cust_org_serial = me.customer_org_ser) AS assemblage_count,\n" +
            "       assemblage_view.assm_inst_num AS assm_inst_num,\n" +
            "       me.DMLES_MODIFIED_DT AS dmlesModifiedDate,\n" +
            "       d.ECRI_SYNCH_DTM AS deviceEcriSynchDtm,\n" +
            "       d.ECRI_PRODUCT_TYPE_CD AS deviceEcriProductTypeCd,\n" +
            "       ei.ECRI_SYNCH_DTM AS equipItemEcriSynchDtm,\n" +
            "       md.ECRI_SYNCH_DTM AS meEcriSynchDtm,\n" +
            "       oei.onln_equip_loan_dt AS onlnEquipLoanDt,\n" +
            "       oei.onln_equip_day_qty AS onlnEquipDayQty,\n" +
            "       eimt.eqpmt_inv_mthd_tx AS eqpmtInvMthdTx,\n" +
            "       eirt.eqpt_inv_reason_tx AS eqptInvReasonTx,\n" +
            "       oei.lnacct_serial AS inacctSerial,\n" +
            "       me.ME_RETURN_DT AS equipmentReturnDate,\n" +
            "       DECODE(s.delete_ind, 'Y', '@', '') || s.sos_cd || '-' || s.supplier_nm AS sos,\n" +
            "       DECODE(me.me_duid_type_cd, 'A', 'ACTUAL', 'V', 'VIRTUAL', NULL) AS duidTypeDesc,\n" +
            "       ds.duii_status_desc AS duiiStatusDesc,\n" +
            "       me.me_ecn_id AS meEcnId,\n" +
            "       me.device_cd AS deviceCd,\n" +
            "       me.ma_serial AS maSerial,\n" +
            "       ei.ei_tmde_ind AS eiTmdeInd,\n" +
            "       rlt.rlt_desc_tx AS rltDescTx,\n" +
            "       DECODE(org_ma.delete_ind, 'Y', '@', '') || org_ma.org_nm AS maintActivityOrgNm,\n" +
            "       ert.ert_readiness_cd || '-' || ert.ert_readiness_tx AS ert_readiness_cd_and_text,\n" +
            "       mat.maint_assmnt_ty_tx AS maintAssmntTyTx,\n" +
            "       (SELECT COUNT(wo.me_id)\n" +
            "          FROM dmlss.work_order wo\n" +
            "         WHERE wo.me_id = me.me_id AND\n" +
            "               wo.wo_status_cd NOT IN ('CP', 'CW')) AS workOrderCount,\n" +
            "       dmlss.marep_maintcost.get_mel(me.me_id) AS mel,\n" +
            "       dmlss.marep_maintcost.get_mrlc(me.me_id) AS mrlc,\n" +
            "       me.me_guid AS guid,\n" +
            "       me.me_manuf_model_id AS nameplateModel,\n" +
            "       me.me_system_id AS systemId,\n" +
            "       DECODE(me.me_system_id, NULL, NULL, (SELECT e.me_ecn_id FROM dmlss.medical_equipment e WHERE e.me_id = me.me_system_id)) AS systemEcn,\n" +
            "       me.system_type_cd AS systemType,\n" +
            "       me.me_acn_id AS accessControlNumber,\n" +
            "       me.me_eqpmt_reqst_id AS equipmentRequestId,\n" +
            "       me.me_network_connection_ind AS networkConnected,\n" +
            "       me.ehr_ind AS ehrIndicator,\n" +
            "       me.me_acq_cost_qty AS acquisitionCost,\n" +
            "       me.me_acq_dt AS acquisitionDate,\n" +
            "       me.delete_ind AS deleteInd,\n" +
            "       me.source_dodaac AS sourceDodaac,\n" +
            "       me.equip_accounting_status_cd AS equipAccountingStatusCd,\n" +
            "       me.me_ats_status_cd AS meAtsStatusCd,\n" +
            "       me.me_ats_status_tx AS meAtsStatusTx,\n" +
            "       me.me_mfg_serial_id AS meMfgSerialId,\n" +
            "       me.me_machine_nm AS meMachineNm,\n" +
            "       me.me_down_status_cd AS meDownStatusCd,\n" +
            "       me.ecri_product_id AS ecriProductId,\n" +
            "       mm.ecri_manuf_cat_num AS ecriManufCatNum,\n" +
            "       mc.item_serial AS itemSerial,\n" +
            "       mc.short_item_desc AS shortItemDescription,\n" +
            "       mc.long_item_desc AS longItemDescription,\n" +
            "       mc.nsn AS nsn,\n" +
            "       mc.manufacturer_nm AS manufacturer,\n" +
            "       mm.manuf_mdl_comn_id AS commonModel,\n" +
            "       d.device_cd AS deviceCode,\n" +
            "       d.fedrl_supl_code AS federalSupplyClass,\n" +
            "       dc.device_cls_code AS deviceClassCode,\n" +
            "       s.supplier_nm AS supplierName,\n" +
            "       s.sos_type_cd AS sosTypeCode,\n" +
            "       enct.network_connection_type_tx AS networkConnectionType,\n" +
            "       eo.org_name AS equipmentManufacturer,\n" +
            "       cc.commodity_cls_nm AS commodityClass,\n" +
            "       p.product_seq_id AS productSeqId,\n" +
            "       p.preferred_product_seq_id AS preferredProductSeqId,\n" +
            "       CASE\n" +
            "          WHEN p.product_seq_id = p.preferred_product_seq_id THEN\n" +
            "           'Y'\n" +
            "          ELSE\n" +
            "           'N'\n" +
            "       END AS productMatch\n" +
            "  FROM dmlss.medical_equipment me,\n" +
            "       dmlss.equip_item ei,\n" +
            "       dmlss.mtf_cat mc,\n" +
            "       dmlss.device d,\n" +
            "       dmlss.device_class dc,\n" +
            "       dmlss.mfr_divison md,\n" +
            "       (SELECT c.org_serial,\n" +
            "               org_mtf.org_id AS mtf_org_id,\n" +
            "               org_mtf.org_nm AS mtf_org_nm,\n" +
            "               org_mtf.org_serial AS mtf_org_serial,\n" +
            "               org_mtf.em_serial AS mtf_em_serial,\n" +
            "               org_customer.org_nm cust_org_nm,\n" +
            "               org_customer.org_id,\n" +
            "               c.custdn_poc_ser,\n" +
            "               custodian.last_name || NVL2(custodian.last_name, ',', '') || custodian.first_name AS custodian_name,\n" +
            "               custodian.phone_num_1 AS custodian_phone,\n" +
            "               org_customer.mtf_serial AS mtf_serial\n" +
            "          FROM dmlss.customer c,\n" +
            "               dmlss.org      org_mtf,\n" +
            "               dmlss.org      org_customer,\n" +
            "               dmlss.poc      custodian\n" +
            "         WHERE org_customer.org_serial = c.org_serial AND\n" +
            "               org_mtf.org_serial = org_customer.mtf_serial AND\n" +
            "               custodian.poc_serial = c.custdn_poc_ser) customer_view,\n" +
            "       dmlss.poc sub_custodian,\n" +
            "       (SELECT am_inst_item.assm_inst_num,\n" +
            "               am_inst_item_loc.me_id,\n" +
            "               assembly_org.org_nm AS assembly_org_nm,\n" +
            "               assembly_org.org_id AS assembly_org_id,\n" +
            "               assembly_org.org_serial AS assembly_mtf_ser,\n" +
            "               am_instance.assm_descr AS assm_inst_descr,\n" +
            "               am_instance.assm_instance_num || ' -' || am_instance.assm_descr AS assm_num_detail,\n" +
            "               assemblage.assm_id || ' -' || assemblage.assm_incr || ' -' || assemblage.sub_assm || ' -' ||\n" +
            "               assemblage.assm_descr AS assm_descr_detail\n" +
            "          FROM dmlss.am_inst_item,\n" +
            "               dmlss.am_inst_item_loc,\n" +
            "               dmlss.am_instance,\n" +
            "               dmlss.assemblage,\n" +
            "               dmlss.org assembly_org\n" +
            "         WHERE am_inst_item.assm_inst_item_num = am_inst_item_loc.assm_inst_item_num AND\n" +
            "               am_instance.assm_inst_num = am_inst_item.assm_inst_num AND\n" +
            "               assemblage.assm_num = am_instance.assm_num AND\n" +
            "               assembly_org.org_serial = am_instance.org_serial AND\n" +
            "               am_inst_item_loc.me_id IS NOT NULL) assemblage_view,\n" +
            "       dmlss.eqpmt_inv_mthd_ty eimt,\n" +
            "       dmlss.eqpt_inv_reason_ty eirt,\n" +
            "       dmlss.onloan_equip_item oei,\n" +
            "       dmlss.user_account ua,\n" +
            "       dmlss.poc p,\n" +
            "       dmlss.sos s,\n" +
            "       dmlss.duii_status ds,\n" +
            "       dmlss.risk_level_type rlt,\n" +
            "       dmlss.org org_ma,\n" +
            "       dmlss.eqpmt_readns_type ert,\n" +
            "       dmlss.maint_assmnt_type mat,\n" +
            "       dmlss.manuf_model mm,\n" +
            "       dmlss.external_org eo,\n" +
            "       dmlss.equip_network_connection_type enct,\n" +
            "       dmlss.comm_class cc,\n" +
            "       master.product p\n" +
            " WHERE mc.item_serial = me.item_serial AND\n" +
            "       ei.item_serial(+) = mc.item_serial AND\n" +
            "       d.device_cd = me.device_cd AND\n" +
            "       rlt.rlt_risk_level_cd = d.rlt_risk_level_cd AND\n" +
            "       dc.device_cls_code(+) = me.device_cls_code AND\n" +
            "       customer_view.org_serial(+) = me.customer_org_ser AND\n" +
            "       sub_custodian.poc_serial(+) = me.sub_custdn_poc_ser AND\n" +
            "       assemblage_view.me_id(+) = me.me_id AND\n" +
            "       me.mfr_div_serial = md.mfr_div_serial(+) AND\n" +
            "       me.assm_inst_num IS NULL AND\n" +
//            "       (me.dmles_modified_dt > = trunc(SYSDATE - 15) OR me.dmles_modified_dt IS NULL) AND\n" +
            "       eimt.eqpmt_inv_mthd_cd(+) = me.eqpmt_inv_mthd_cd AND\n" +
            "       eirt.eqpt_inv_reason_cd(+) = me.eqpt_inv_reason_cd AND\n" +
            "       oei.me_id(+) = me.me_id AND\n" +
            "       ua.user_id(+) = me.me_iuid_affixed_user_id AND\n" +
            "       p.poc_serial(+) = ua.poc_serial AND\n" +
            "       s.sos_serial(+) = me.sos_serial AND\n" +
            "       ds.duii_status_cd(+) = me.duii_status_cd AND\n" +
            "       org_ma.org_serial(+) = me.ma_serial AND\n" +
            "       mat. maint_assmnt_ty_cd(+) = me.maint_assmnt_ty_cd AND\n" +
            "       ert. ert_readiness_cd(+) = me.ert_readiness_cd AND\n" +
            "       me.manuf_mdl_ser_id = mm.manuf_mdl_ser_id(+) AND\n" +
            "       me.network_connection_type_id = enct.network_connection_type_id(+) AND\n" +
            "       mc.commod_cls_serial = cc.commod_cls_serial AND\n" +
            "       me.manuf_org_serial = eo.ext_org_serial AND\n" +
            "       mc.product_seq_id = p.product_seq_id(+) AND\n" +
            "       me.dmles_modified_dt >= TO_DATE(#{updateDate})\n" +
            "UNION\n" +
            "SELECT me.me_id,\n" +
            "       dmlss.fwcache.GetSite_org_id AS siteDodaac,\n" +
            "       ei.ei_accntbl_cd AS eiAccntblCd,\n" +
            "       ei.ei_maint_reqr_cd AS eiMaintReqrCd,\n" +
            "       d.devc_lf_expctn_qty AS devclfExpctnQty,\n" +
            "       d.device_text AS deviceText,\n" +
            "       dc.device_cls_text AS deviceClassText,\n" +
            "       mc.item_id AS itemId,\n" +
            "       me.me_acq_cost_qty - me.me_discount_amt + me.me_trade_in_amt + me.me_transport_amt + me.me_installtion_amt +\n" +
            "       me.me_other_misc_amt + me.me_upgrade_cst_amt AS totalAqcCost,\n" +
            "       customer_view.mtf_org_id AS mtfOrgID,\n" +
            "       customer_view.mtf_org_nm AS mtfOrgNM,\n" +
            "       customer_view.mtf_org_serial AS mtfOrgSerial,\n" +
            "       customer_view.mtf_em_serial AS mtfEMSerial,\n" +
            "       customer_view.cust_org_nm AS custOrgNM,\n" +
            "       customer_view.org_id AS orgID,\n" +
            "       customer_view.custdn_poc_ser AS custdnPocSer,\n" +
            "       customer_view.custodian_name AS custodianName,\n" +
            "       customer_view.custodian_phone AS custodianPhone,\n" +
            "       sub_custodian.last_name || NVL2(sub_custodian.last_name, ',', '') || sub_custodian.first_name AS subCustodianName,\n" +
            "       sub_custodian.phone_num_1 AS subCustodianPH,\n" +
            "       assemblage_view.assembly_org_nm AS assemblyOrgNM,\n" +
            "       assemblage_view.assembly_org_id AS assemblyOrgID,\n" +
            "       assemblage_view.assembly_mtf_ser AS assemblyMtfSer,\n" +
            "       assemblage_view.assm_inst_descr AS assmInstDescr,\n" +
            "       assemblage_view.assm_num_detail AS assmNumDetail,\n" +
            "       assemblage_view.assm_descr_detail AS assmDescrDetail,\n" +
            "       (SELECT COUNT(*)\n" +
            "          FROM dmlss.am_instance\n" +
            "         WHERE am_instance.cust_org_serial = me.customer_org_ser) AS assemblage_count,\n" +
            "       assemblage_view.assm_inst_num AS assm_inst_num,\n" +
            "       me.dmles_modified_dt AS dmlesModifiedDate,\n" +
            "       d.ecri_synch_dtm AS deviceEcriSynchDtm,\n" +
            "       d.ecri_product_type_cd AS deviceEcriProductTypeCd,\n" +
            "       ei.ecri_synch_dtm AS equipItemEcriSynchDtm,\n" +
            "       md.ecri_synch_dtm AS meEcriSynchDtm,\n" +
            "       oei.onln_equip_loan_dt AS onlnEquipLoanDt,\n" +
            "       oei.onln_equip_day_qty AS onlnEquipDayQty,\n" +
            "       eimt.eqpmt_inv_mthd_tx AS eqpmtInvMthdTx,\n" +
            "       eirt.eqpt_inv_reason_tx AS eqptInvReasonTx,\n" +
            "       oei.lnacct_serial AS inacctSerial,\n" +
            "       me.me_return_dt AS equipmentReturnDate,\n" +
            "       DECODE(s.delete_ind, 'Y', '@', '') || s.sos_cd || '-' || s.supplier_nm AS sos,\n" +
            "       DECODE(me.me_duid_type_cd, 'A', 'ACTUAL', 'V', 'VIRTUAL', NULL) AS duidTypeDesc,\n" +
            "       ds.duii_status_desc AS duiiStatusDesc,\n" +
            "       me.me_ecn_id AS meEcnId,\n" +
            "       me.device_cd AS deviceCd,\n" +
            "       me.ma_serial AS maSerial,\n" +
            "       ei.ei_tmde_ind AS eiTmdeInd,\n" +
            "       rlt.rlt_desc_tx AS rltDescTx,\n" +
            "       DECODE(org_ma.delete_ind, 'Y', '@', '') || org_ma.org_nm AS maintActivityOrgNm,\n" +
            "       ert.ert_readiness_cd || '-' || ert.ert_readiness_tx AS ert_readiness_cd_and_text,\n" +
            "       mat.maint_assmnt_ty_tx AS maintAssmntTyTx,\n" +
            "       (SELECT COUNT(wo.me_id)\n" +
            "          FROM dmlss.work_order wo\n" +
            "         WHERE wo.me_id = me.me_id AND\n" +
            "               wo.wo_status_cd NOT IN ('CP', 'CW')) AS workOrderCount,\n" +
            "       dmlss.marep_maintcost.get_mel(me.me_id) AS mel,\n" +
            "       dmlss.marep_maintcost.get_mrlc(me.me_id) AS mrlc,\n" +
            "       me.me_guid AS guid,\n" +
            "       me.me_manuf_model_id AS nameplateModel,\n" +
            "       me.me_system_id AS systemId,\n" +
            "       DECODE(me.me_system_id, NULL, NULL, (SELECT e.me_ecn_id FROM dmlss.medical_equipment e WHERE e.me_id = me.me_system_id)) AS systemEcn,\n" +
            "       me.system_type_cd AS systemType,\n" +
            "       me.me_acn_id AS accessControlNumber,\n" +
            "       me.me_eqpmt_reqst_id AS equipmentRequestId,\n" +
            "       me.me_network_connection_ind AS networkConnected,\n" +
            "       me.ehr_ind AS ehrIndicator,\n" +
            "       me.me_acq_cost_qty AS acquisitionCost,\n" +
            "       me.me_acq_dt AS acquisitionDate,\n" +
            "       me.delete_ind AS deleteInd,\n" +
            "       me.source_dodaac AS sourceDodaac,\n" +
            "       me.equip_accounting_status_cd AS equipAccountingStatusCd,\n" +
            "       me.me_ats_status_cd AS meAtsStatusCd,\n" +
            "       me.me_ats_status_tx AS meAtsStatusTx,\n" +
            "       me.me_mfg_serial_id AS meMfgSerialId,\n" +
            "       me.me_machine_nm AS meMachineNm,\n" +
            "       me.me_down_status_cd AS meDownStatusCd,\n" +
            "       me.ecri_product_id AS ecriProductId,\n" +
            "       mm.ecri_manuf_cat_num AS ecriManufCatNum,\n" +
            "       mc.item_serial AS itemSerial,\n" +
            "       mc.short_item_desc AS shortItemDescription,\n" +
            "       mc.long_item_desc AS longItemDescription,\n" +
            "       mc.nsn AS nsn,\n" +
            "       mc.manufacturer_nm AS manufacturer,\n" +
            "       mm.manuf_mdl_comn_id AS commonModel,\n" +
            "       d.device_cd AS deviceCode,\n" +
            "       d.fedrl_supl_code AS federalSupplyClass,\n" +
            "       dc.device_cls_code AS deviceClassCode,\n" +
            "       s.supplier_nm AS supplierName,\n" +
            "       s.sos_type_cd AS sosTypeCode,\n" +
            "       enct.network_connection_type_tx AS networkConnectionType,\n" +
            "       eo.org_name AS equipmentManufacturer,\n" +
            "       cc.commodity_cls_nm AS commodityClass,\n" +
            "       p.product_seq_id AS productSeqId,\n" +
            "       p.preferred_product_seq_id AS preferredProductSeqId,\n" +
            "       CASE\n" +
            "          WHEN p.product_seq_id = p.preferred_product_seq_id THEN\n" +
            "           'Y'\n" +
            "          ELSE\n" +
            "           'N'\n" +
            "       END AS productMatch\n" +
            "  FROM dmlss.medical_equipment me,\n" +
            "       dmlss.equip_item ei,\n" +
            "       dmlss.mtf_cat mc,\n" +
            "       dmlss.device d,\n" +
            "       dmlss.device_class dc,\n" +
            "       dmlss.mfr_divison md,\n" +
            "       (SELECT c.org_serial,\n" +
            "               org_mtf.org_id AS mtf_org_id,\n" +
            "               org_mtf.org_nm AS mtf_org_nm,\n" +
            "               org_mtf.org_serial AS mtf_org_serial,\n" +
            "               org_mtf.em_serial AS mtf_em_serial,\n" +
            "               org_customer.org_nm cust_org_nm,\n" +
            "               org_customer.org_id,\n" +
            "               c.custdn_poc_ser,\n" +
            "               custodian.last_name || NVL2(custodian.last_name, ',', '') || custodian.first_name AS custodian_name,\n" +
            "               custodian.phone_num_1 AS custodian_phone,\n" +
            "               org_customer.mtf_serial AS mtf_serial\n" +
            "          FROM dmlss.customer c,\n" +
            "               dmlss.org      org_mtf,\n" +
            "               dmlss.org      org_customer,\n" +
            "               dmlss.poc      custodian\n" +
            "         WHERE org_customer.org_serial = c.org_serial AND\n" +
            "               org_mtf.org_serial = org_customer.mtf_serial AND\n" +
            "               custodian.poc_serial = c.custdn_poc_ser) customer_view,\n" +
            "       dmlss.poc sub_custodian,\n" +
            "       (SELECT am_inst_item.assm_inst_num,\n" +
            "               am_inst_item_loc.me_id,\n" +
            "               assembly_org.org_nm AS assembly_org_nm,\n" +
            "               assembly_org.org_id AS assembly_org_id,\n" +
            "               assembly_org.org_serial AS assembly_mtf_ser,\n" +
            "               am_instance.assm_descr AS assm_inst_descr,\n" +
            "               am_instance.assm_instance_num || ' -' || am_instance.assm_descr AS assm_num_detail,\n" +
            "               assemblage.assm_id || ' -' || assemblage.assm_incr || ' -' || assemblage.sub_assm || ' -' ||\n" +
            "               assemblage.assm_descr AS assm_descr_detail\n" +
            "          FROM dmlss.am_inst_item,\n" +
            "               dmlss.am_inst_item_loc,\n" +
            "               dmlss.am_instance,\n" +
            "               dmlss.assemblage,\n" +
            "               dmlss.org assembly_org\n" +
            "         WHERE am_inst_item.assm_inst_item_num = am_inst_item_loc.assm_inst_item_num AND\n" +
            "               am_instance.assm_inst_num = am_inst_item.assm_inst_num AND\n" +
            "               assemblage.assm_num = am_instance.assm_num AND\n" +
            "               assembly_org.org_serial = am_instance.org_serial AND\n" +
            "               am_inst_item_loc.me_id IS NOT NULL) assemblage_view,\n" +
            "       dmlss.eqpmt_inv_mthd_ty eimt,\n" +
            "       dmlss.eqpt_inv_reason_ty eirt,\n" +
            "       dmlss.onloan_equip_item oei,\n" +
            "       dmlss.user_account ua,\n" +
            "       dmlss.poc p,\n" +
            "       dmlss.sos s,\n" +
            "       dmlss.duii_status ds,\n" +
            "       dmlss.risk_level_type rlt,\n" +
            "       dmlss.org org_ma,\n" +
            "       dmlss.eqpmt_readns_type ert,\n" +
            "       dmlss.maint_assmnt_type mat,\n" +
            "       dmlss.manuf_model mm,\n" +
            "       dmlss.external_org eo,\n" +
            "       dmlss.equip_network_connection_type enct,\n" +
            "       dmlss.comm_class cc,\n" +
            "       master.product p\n" +
            " WHERE mc.item_serial = me.item_serial AND\n" +
            "       ei.item_serial(+) = mc.item_serial AND\n" +
            "       d.device_cd = me.device_cd AND\n" +
            "       rlt.rlt_risk_level_cd = d.rlt_risk_level_cd AND\n" +
            "       dc.device_cls_code(+) = me.device_cls_code AND\n" +
            "       customer_view.org_serial(+) = me.customer_org_ser AND\n" +
            "       sub_custodian.poc_serial(+) = me.sub_custdn_poc_ser AND\n" +
            "       assemblage_view.assm_inst_num(+) = me.assm_inst_num AND\n" +
            "       me.mfr_div_serial = md.mfr_div_serial(+) AND\n" +
            "       me.assm_inst_num IS NOT NULL AND\n" +
   //         "       (me.dmles_modified_dt > = trunc(SYSDATE - 15) OR me.dmles_modified_dt IS NULL) AND\n" +
            "       eimt.eqpmt_inv_mthd_cd(+) = me.eqpmt_inv_mthd_cd AND\n" +
            "       eirt.eqpt_inv_reason_cd(+) = me.eqpt_inv_reason_cd AND\n" +
            "       oei.me_id(+) = me.me_id AND\n" +
            "       ua.user_id(+) = me.me_iuid_affixed_user_id AND\n" +
            "       p.poc_serial(+) = ua.poc_serial AND\n" +
            "       s.sos_serial(+) = me.sos_serial AND\n" +
            "       ds.duii_status_cd(+) = me.duii_status_cd AND\n" +
            "       org_ma.org_serial(+) = me.ma_serial AND\n" +
            "       mat. maint_assmnt_ty_cd(+) = me.maint_assmnt_ty_cd AND\n" +
            "       ert. ert_readiness_cd(+) = me.ert_readiness_cd AND\n" +
            "       me.manuf_mdl_ser_id = mm.manuf_mdl_ser_id(+) AND\n" +
            "       me.network_connection_type_id = enct.network_connection_type_id(+) AND\n" +
            "       mc.commod_cls_serial = cc.commod_cls_serial AND\n" +
            "       me.manuf_org_serial = eo.ext_org_serial AND\n" +
            "       mc.product_seq_id = p.product_seq_id(+) AND\n" +
            "       me.dmles_modified_dt >= TO_DATE(#{updateDate})")
    @Results({
            @Result(property = "meId", column = "me_id"),
            @Result(property = "siteDodaac", column = "siteDodaac"),
            @Result(property = "eiAccntblCd", column = "eiAccntblCd"),
            @Result(property = "eiMaintReqrCd", column = "eiMaintReqrCd"),
            @Result(property = "devclfExpctnQty", column = "devclfExpctnQty"),
            @Result(property = "deviceText", column = "deviceText"),
            @Result(property = "deviceClassText", column = "deviceClassText"),
            @Result(property = "itemId", column = "itemId"),
            @Result(property = "totalAqcCost", column = "totalAqcCost"),
            @Result(property = "mtfOrgID", column = "mtfOrgID"),
            @Result(property = "mtfOrgNM", column = "mtfOrgNM"),
            @Result(property = "mtfOrgSerial", column = "mtfOrgSerial"),
            @Result(property = "mtfEMSerial", column = "mtfEMSerial"),
            @Result(property = "custOrgNM", column = "custOrgNM"),
            @Result(property = "orgID", column = "orgID"),
            @Result(property = "custdnPocSer", column = "custdnPocSer"),
            @Result(property = "custodianName", column = "custodianName"),
            @Result(property = "custodianPhone", column = "custodianPhone"),
            @Result(property = "subCustodianName", column = "subCustodianName"),
            @Result(property = "subCustodianPH", column = "subCustodianPH"),
            @Result(property = "assemblyOrgNM", column = "assemblyOrgNM"),
            @Result(property = "assemblyOrgID", column = "assemblyOrgID"),
            @Result(property = "assemblyMtfSer", column = "assemblyMtfSer"),
            @Result(property = "assmInstDescr", column = "assmInstDescr"),
            @Result(property = "assmNumDetail", column = "assmNumDetail"),
            @Result(property = "assmDescrDetail", column = "assmDescrDetail"),
            @Result(property = "assemblageCount", column = "assemblageCount"),
            @Result(property = "assmInstNum", column = "assmInstNum"),
            @Result(property = "dmlesModifiedDate", column = "dmlesModifiedDate"),
            @Result(property = "deviceEcriSynchDtm", column = "deviceEcriSynchDtm"),
            @Result(property = "deviceEcriProductTypeCd", column = "deviceEcriProductTypeCd"),
            @Result(property = "equipItemEcriSynchDtm", column = "equipItemEcriSynchDtm"),
            @Result(property = "meEcriSynchDtm", column = "meEcriSynchDtm"),
            @Result(property = "onlnEquipLoanDt", column = "onlnEquipLoanDt"),
            @Result(property = "onlnEquipDayQty", column = "onlnEquipDayQty"),
            @Result(property = "eqpmtInvMthdTx", column = "eqpmtInvMthdTx"),
            @Result(property = "eqptInvReasonTx", column = "eqptInvReasonTx"),
            @Result(property = "inacctSerial", column = "inacctSerial"),
            @Result(property = "equipmentReturnDate", column = "equipmentReturnDate"),
            @Result(property = "sos", column = "sos"),
            @Result(property = "duidTypeDesc", column = "duidTypeDesc"),
            @Result(property = "duiiStatusDesc", column = "duiiStatusDesc"),
            @Result(property = "meEcnId", column = "meEcnId"),
            @Result(property = "deviceCode", column = "deviceCd"),
            @Result(property = "maSerial", column = "maSerial"),
            @Result(property = "eiTmdeInd", column = "eiTmdeInd"),
            @Result(property = "rltDescTx", column = "rltDescTx"),
            @Result(property = "maintActivityOrgNm", column = "maintActivityOrgNm"),
            @Result(property = "ertReadinessCdAndText", column = "ertReadinessCdAndText"),
            @Result(property = "maintAssmntTyTx", column = "maintAssmntTyTx"),
            @Result(property = "workOrderCount", column = "workOrderCount"),
            @Result(property = "mel", column = "mel"),
            @Result(property = "mrlc", column = "mrlc"),
            @Result(property = "meGuid", column = "guid"),
            @Result(property = "nameplateModel", column = "nameplateModel"),
            @Result(property = "systemId", column = "systemId"),
            @Result(property = "systemEcn", column = "systemEcn"),
            @Result(property = "systemType", column = "systemType"),
            @Result(property = "accessControlNumber", column = "accessControlNumber"),
            @Result(property = "equipmentRequestId", column = "equipmentRequestId"),
            @Result(property = "networkConnected", column = "networkConnected"),
            @Result(property = "ehrIndicator", column = "ehrIndicator"),
            @Result(property = "acquisitionCost", column = "acquisitionCost"),
            @Result(property = "acquisitionDate", column = "acquisitionDate"),
            @Result(property = "deleteInd", column = "deleteInd"),
            @Result(property = "sourceDodaac", column = "sourceDodaac"),
            @Result(property = "equipAccountingStatusCd", column = "equipAccountingStatusCd"),
            @Result(property = "meAtsStatusCd", column = "meAtsStatusCd"),
            @Result(property = "meAtsStatusTx", column = "meAtsStatusTx"),
            @Result(property = "meMfgSerialId", column = "meMfgSerialId"),
            @Result(property = "meMachineNm", column = "meMachineNm"),
            @Result(property = "meDownStatusCd", column = "meDownStatusCd"),
            @Result(property = "ecriProductId", column = "ecriProductId"),
            @Result(property = "ecriManufCatNum", column = "ecriManufCatNum"),
            @Result(property = "itemSerial", column = "itemSerial"),
            @Result(property = "shortItemDescription", column = "shortItemDescription"),
            @Result(property = "longItemDescription", column = "longItemDescription"),
            @Result(property = "nsn", column = "nsn"),
            @Result(property = "manufacturer", column = "manufacturer"),
            @Result(property = "commonModel", column = "commonModel"),
            @Result(property = "deviceCode", column = "deviceCode"),
            @Result(property = "federalSupplyClass", column = "federalSupplyClass"),
            @Result(property = "deviceClassCode", column = "deviceClassCode"),
            @Result(property = "supplierName", column = "supplierName"),
            @Result(property = "sosTypeCode", column = "sosTypeCode"),
            @Result(property = "networkConnectionType", column = "networkConnectionType"),
            @Result(property = "equipmentManufacturer", column = "equipmentManufacturer"),
            @Result(property = "commodityClass", column = "commodityClass"),
            @Result(property = "productSeqId", column = "productSeqId"),
            @Result(property = "preferredProductSeqId", column = "preferredProductSeqId"),
            @Result(property = "productMatch", column = "productMatch"),
            @Result(property = "notes", javaType = List.class,
                    column = "me_id",
                    many=@Many(select = "getEquipmentNotes")),
            @Result(property = "product", javaType = List.class,
                    column = "me_id",
                    many=@Many(select = "getEquipmentProduct"))
    })
    List<EquipmentRecord> getDmlssEquipmentRecords(String updateDate);

    @Select("SELECT n.me_id,\n" +
            "       n.me_notes_id,\n" +
            "       n.me_note_authr_nm,\n" +
            "       n.me_notes_date,\n" +
            "       n.me_notes_text,\n" +
            "       n.me_notes_type_cd\n" +
            "  FROM me_notes n\n" +
            " WHERE n.me_id = #{meId} AND\n" +
            "       n.me_notes_text LIKE 'ECRI%'")
    @Results({
            @Result(property = "meId", column = "me_id"),
            @Result(property = "meNotesID", column = "me_notes_id"),
            @Result(property = "meNoteAuthrNm", column = "me_note_authr_nm"),
            @Result(property = "meNotesDate", column = "me_notes_date"),
            @Result(property = "meNotesText", column = "me_notes_text"),
            @Result(property = "meNotesTypeCD", column = "me_notes_type_cd")
    })
    List<Notes> getEquipmentNotes(Integer meId);

    @Select("SELECT me.me_id,\n" +
            "       me.me_ecn_id,\n" +
            "       me.me_manuf_model_id,\n" +
            "       me.me_system_id,\n" +
            "       me.system_type_cd,\n" +
            "       me.me_acn_id,\n" +
            "       me.me_eqpmt_reqst_id,\n" +
            "       enct.network_connection_type_tx,\n" +
            "       me.me_network_connection_ind,\n" +
            "       me.ehr_ind,\n" +
            "       me.me_acq_cost_qty,\n" +
            "       me.me_acq_dt,\n" +
            "       eo.org_name,\n" +
            "       mm.manuf_mdl_comn_id,\n" +
            "       d.device_cd,\n" +
            "       d.device_text,\n" +
            "       d.fedrl_supl_code,\n" +
            "       dc.device_cls_code,\n" +
            "       dc.device_cls_text,\n" +
            "       mc.item_serial,\n" +
            "       mc.item_id,\n" +
            "       mc.short_item_desc,\n" +
            "       mc.long_item_desc,\n" +
            "       mc.nsn,\n" +
            "       mc.manufacturer_nm,\n" +
            "       p.product_seq_id,\n" +
            "       p.preferred_product_seq_id,\n" +
            "       CASE\n" +
            "          WHEN p.product_seq_id = p.preferred_product_seq_id THEN\n" +
            "           'Y'\n" +
            "          ELSE\n" +
            "           'N'\n" +
            "       END productMatch,\n" +
            "       s.supplier_nm,\n" +
            "       s.sos_type_cd,\n" +
            "       cc.commodity_cls_nm\n" +
            "  FROM dmlss.medical_equipment             me,\n" +
            "       dmlss.external_org                  eo,\n" +
            "       dmlss.manuf_model                   mm,\n" +
            "       dmlss.device                        d,\n" +
            "       dmlss.device_class                  dc,\n" +
            "       dmlss.equip_network_connection_type enct,\n" +
            "       dmlss.mtf_cat                       mc,\n" +
            "       dmlss.comm_class                    cc,\n" +
            "       dmlss.log_cat                       lc,\n" +
            "       dmlss.sos                           s,\n" +
            "       master.product                      p\n" +
            " WHERE me.me_id = #{meId} AND\n" +
            "       me.manuf_org_serial = eo.ext_org_serial AND\n" +
            "       me.manuf_mdl_ser_id = mm.manuf_mdl_ser_id(+) AND\n" +
            "       me.device_cd = d.device_cd AND\n" +
            "       me.device_cls_code = dc.device_cls_code AND\n" +
            "       me.network_connection_type_id = enct.network_connection_type_id(+) AND\n" +
            "       me.item_serial = mc.item_serial AND\n" +
            "       mc.commod_cls_serial = cc.commod_cls_serial AND\n" +
            "       mc.item_serial = lc.item_serial AND\n" +
            "       lc.legacy_sos_serial = s.sos_serial AND\n" +
            "       mc.product_seq_id = p.product_seq_id(+)")
    @Results({
            @Result(property = "meId", column = "me_id"),
            @Result(property = "ecn", column = "me_ecn_id"),
            @Result(property = "nameplateModel", column = "me_manuf_model_id"),
            @Result(property = "systemId", column = "me_system_id"),
            @Result(property = "systemType", column = "system_type_cd"),
            @Result(property = "accessControlNumber", column = "me_acn_id"),
            @Result(property = "equipmentRequestId", column = "me_eqpmt_reqst_id"),
            @Result(property = "networkConnectionType", column = "network_connection_type_tx"),
            @Result(property = "networkConnected", column = "me_network_connection_ind"),
            @Result(property = "ehrIndicator", column = "ehr_ind"),
            @Result(property = "acquisitionCost", column = "me_acq_cost_qty"),
            @Result(property = "acquisitionDate", column = "me_acq_dt"),
            @Result(property = "equipmentManufacturer", column = "org_name"),
            @Result(property = "commonModel", column = "manuf_mdl_comn_id"),
            @Result(property = "deviceCode", column = "device_cd"),
            @Result(property = "deviceText", column = "device_text"),
            @Result(property = "federalSupplyClass", column = "fedrl_supl_code"),
            @Result(property = "deviceClassCode", column = "device_cls_code"),
            @Result(property = "deviceClassText", column = "device_cls_text"),
            @Result(property = "itemSerial", column = "item_serial"),
            @Result(property = "itemId", column = "item_id"),
            @Result(property = "shortItemDescription", column = "short_item_desc"),
            @Result(property = "longItemDescription", column = "long_item_desc"),
            @Result(property = "nsn", column = "nsn"),
            @Result(property = "manufacturer", column = "manufacturer_nm"),
            @Result(property = "productSeqId", column = "product_seq_id"),
            @Result(property = "preferredProductSeqId", column = "preferred_product_seq_id"),
            @Result(property = "productMatch", column = "productMatch"),
            @Result(property = "supplierName", column = "supplier_nm"),
            @Result(property = "sosTypeCode", column = "sos_type_cd"),
            @Result(property = "commodityClass", column = "commodity_cls_nm")
    })
    List<Product> getEquipmentProduct(Integer meId);

    @Select({"<script>",
            "SELECT (SELECT org_id  ",
            "          FROM mm_service,  ",
            "               org  ",
            "         WHERE mm_service.org_serial = org.org_serial) dodaac,  ",
            "       m.item_serial, ",
            "       m.product_seq_id,  ",
            "       m.item_id,  ",
            "       m.manufacturer_nm,  ",
            "       m.short_item_desc,  ",
            "       m.manuf_cat_num,  ",
            "       ip.burdened_price_amt,  ",
            "       ip.ip_pack_cd,  ",
            "       TRUNC(ip.ip_pack_qty) pack_qty,  ",
            "       decode(tr.strat_type_cd, 'OPR', 'RETAIL', 'SPJ', 'OTHER', 'WRM', 'ASSEMBLAGE') AS INVENTORY_BALANCE_TYPE, ",
            "       tr.assm_inst_num,  ",
            "       aa.assm_id,  ",
            "       tr.level_qty,  ",
            "       tr.operating_duein_qty,  ",
            "       tr.dueout_qty,  ",
            "       tr.serviceable_qty,  ",
            "       tr.unserviceable_qty,  ",
            "       tr.suspended_qty,  ",
            "       tr.fda_qty,  ",
            "       tr.reparable_qty,  ",
            "       tr.special_proj_duein_qty,  ",
            "       tr.special_proj_qty,  ",
            "       0 AS useQty, ",
            "       tr.create_dt,  ",
            "       SYSDATE siteDate  ",
            "  FROM mtf_cat              m,  ",
            "       sos_cat              s,  ",
            "       log_strat            ls,  ",
            "       log_cat              l,  ",
            "       item_packaging       ip,  ",
            "       transaction_register tr,  ",
            "       am_assemblages       aa  ",
            " WHERE m.item_serial = s.item_serial AND  ",
            "       m.item_serial = l.item_serial AND  ",
            "       s.sos_serial = l.log_sos_serial AND  ",
            "       m.item_serial = ls.item_serial AND  ",
            "       s.ip_pack_serial = ip.ip_pack_serial AND  ",
            "       tr.item_serial = m.item_serial AND  ",
            "       ls.strat_type_cd = 'OPR' AND  ",
            "       tr.assm_inst_num = aa.assm_inst_num(+) AND  ",
            "       tr.trans_register_serial IN (SELECT MAX(trans_register_serial)  ",
            "                                      FROM transaction_register  ",
            "                                      GROUP BY item_serial, strat_type_cd) AND  ",
            "       m.item_serial IN  ",
            "<foreach item='item' index='index' collection='list'",
            "open='(' separator=',' close=')'>",
            "#{item}",
            "</foreach>",
            "UNION ALL  ",
            "SELECT  ",
            "      (SELECT org_id FROM mm_service, org WHERE mm_service.org_serial = org.org_serial) dodaac,  ",
            "      mc.item_serial, ",
            "      mc.product_seq_id,  ",
            "       mc.item_id,  ",
            "       mc.manufacturer_nm,  ",
            "       mc.manuf_cat_num,  ",
            "       mc.short_item_desc,  ",
            "       ip.burdened_price_amt,  ",
            "       ip.ip_pack_cd,  ",
            "       trunc(ip.ip_pack_qty) pack_qty,  ",
            "       'CUSTOMER' AS INVENTORY_BALANCE_TYPE,  ",
            "       NULL AS assm_inst_num,  ",
            "       NULL AS assm_id,  ",
            "       SUM(il.qty_oplevel) AS level_qty,  ",
            "       0 AS operating_duein_qty,  ",
            "       0 AS dueout_qty,  ",
            "       SUM(il.qty_est_on_hand) AS serviceable_qty,  ",
            "       0 AS unserviceable_qty,  ",
            "       0 AS suspended_qty,  ",
            "       0 AS fda_qty,  ",
            "       0 AS reparable_qty,  ",
            "       0 AS special_proj_duein_qty,  ",
            "       0 AS special_proj_qty,  ",
            "       x_cust.useqty,  ",
            "       NULL AS create_dt,  ",
            "       SYSDATE siteDate  ",
            "  FROM dmlss.cust_cat       cc,  ",
            "       dmlss.item_packaging ip,  ",
            "       dmlss.item_loc       il,  ",
            "       dmlss.mtf_cat        mc,  ",
            "       (SELECT mc.item_serial, ip.ip_pack_serial, COALESCE(SUM(xcl.qty - xcl.reversed_qty), 0) useQty ",
            "        FROM dmlss.cust_cat       cc, ",
            "              dmlss.item_packaging ip, ",
            "              dmlss.item_loc il, ",
            "              dmlss.mtf_cat mc, ",
            "              dmlss.x_customer_loc xcl, ",
            "              dmlss.org o ",
            "        WHERE mc.item_serial = cc.item_serial AND  ",
            "               cc.org_serial = il.org_serial AND  ",
            "               cc.ip_pack_serial_us = ip.ip_pack_serial AND  ",
            "               cc.item_serial = il.item_serial AND  ",
            "               il.item_serial = mc.item_serial AND  ",
            "               il.org_serial = cc.org_serial AND  ",
            "               il.item_serial = xcl.item_serial(+) AND  ",
            "               il.org_serial = xcl.org_serial(+) AND  ",
            "               xcl.TRANS_CD(+) = 'ISU' AND  ",
            "               xcl.dt_occurred(+) > SYSDATE - 7 AND  ",
            "               cc.delete_ind = 'N' AND  ",
            "               il.delete_ind = 'N' AND  ",
            "               cc.org_serial = o.org_serial  ",
            "       GROUP BY mc.item_serial,  ",
            "       ip.ip_pack_serial) x_cust, ",
            "       dmlss.org o ",
            " WHERE  ",
            "       mc.item_serial = x_cust.item_serial AND ",
            "       mc.item_serial = cc.item_serial AND ",
            "       cc.org_serial = il.org_serial AND ",
            "       cc.ip_pack_serial_us = ip.ip_pack_serial AND ",
            "       x_cust.ip_pack_serial = ip.ip_pack_serial AND ",
            "       il.item_serial = mc.item_serial AND ",
            "       il.org_serial = cc.org_serial AND ",
            "       cc.delete_ind = 'N' AND ",
            "       il.delete_ind = 'N' AND ",
            "       cc.org_serial = o.org_serial AND ",
            "       mc.item_serial IN  ",
            "<foreach item='item' index='index' collection='list'",
            "open='(' separator=',' close=')'>",
            "#{item}",
            "</foreach>",
            " GROUP BY 1,  ",
            "          mc.item_serial, ",
            "          mc.product_seq_id,  ",
            "          mc.item_id,  ",
            "          mc.manufacturer_nm,  ",
            "          mc.manuf_cat_num,  ",
            "          mc.short_item_desc,  ",
            "          ip.burdened_price_amt,  ",
            "          ip.ip_pack_cd,  ",
            "          trunc(ip.ip_pack_qty),  ",
            "          x_cust.useQty ",
            "</script>"
    })
    @Results({
            @Result(property = "itemSerial", column = "item_serial"),
            @Result(property = "burdenedPrice", column = "burdened_price_amt"),
            @Result(property = "packCode", column = "ip_pack_cd"),
            @Result(property = "packQuantity", column = "pack_qty"),
            @Result(property = "inventoryBalanceType", column = "inventory_balance_type"),
            @Result(property = "assemblyInstanceCount", column = "assm_inst_num"),
            @Result(property = "assemblageIdentifier", column = "assm_id"),
            @Result(property = "operationalLevel", column = "level_qty"),
            @Result(property = "dueInQty", column = "operating_duein_qty"),
            @Result(property = "dueOutQty", column = "dueout_qty"),
            @Result(property = "serviceableQty", column = "serviceable_qty"),
            @Result(property = "unserviceableQty", column = "unserviceable_qty"),
            @Result(property = "suspendedQty", column = "suspended_qty"),
            @Result(property = "fdaQty", column = "fda_qty"),
            @Result(property = "reparableQty", column = "reparable_qty"),
            @Result(property = "specialProjectsDueInQty", column = "special_proj_duein_qty"),
            @Result(property = "specialProjectsOnHandQty", column = "special_proj_qty"),
            @Result(property = "useQuantity", column = "useqty"),
            @Result(property = "dmlssCreateDate", column = "create_dt"),
            @Result(property = "siteDate", column = "sitedate")
    })
    List<DmlssInventoryRecord> getDmlssInventoryByItemSerials(@Param("list") Set<Integer> ids);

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
            "       fm_validator.validator_title_tx                  AS validationUserName,  " +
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
            "       f.fm_validator_serial = fm_validator.fm_validator_serial(+) AND "+
            "       f.facility_serial =  "+
            " #{facilitySerial}")
    List<StagingFacility> getDmlssFacilityRecord(@Param("facilitySerial") Integer facilitySerial);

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
            "       sustain_Fund.Funding_Source_Cd AS sustainmentFundRefCode, " +
            "       sustain_Fund.Funding_Source_Nm AS sustainmentFundRefName, " +
            "       sustain_Org.dod_org_cd        AS sustainmentOrgRefCode,  " +
            "       operate_fund.funding_source_cd AS operationalFundRefCode, " +
            "       operate_fund.funding_source_nm AS operationalFundRefName, " +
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
            "       fm_funding_source           sustain_fund, " +
            "       dod_organization            sustain_org,  " +
            "       fm_funding_source           operate_fund, " +
            "       dod_organization            operate_org,  " +
            "       category_code,  " +
            "       facility_reimb_agrmnt_suprt reimb_agrmt  " +
            " WHERE f.facility_serial = alloc.facility_serial " +
            "   AND f.install_serial = i.install_serial " +
            "   AND i.inactive_ind = 'N' " +
            "   AND i.install_serial = installation_site.install_serial " +
            "   AND org.org_cat_cd = 'ORG' " +
            "   AND alloc.user_org_serial = user_org.dod_org_serial(+) " +
            "   AND alloc.sustain_fund_serial = sustain_fund.fm_funding_source_serial(+) " +
            "   AND alloc.sustain_org_serial = sustain_org.dod_org_serial(+) " +
            "   AND alloc.operate_fund_serial = operate_fund.fm_funding_source_serial(+) " +
            "   AND alloc.operate_org_serial = operate_org.dod_org_serial(+) " +
            "   AND alloc.category_serial = category_code.category_serial(+) " +
            "   AND alloc.agrmnt_suprt_serial = reimb_agrmt.agrmnt_suprt_serial(+) " +
            "   AND org.org_host_mtf_ind = 'Y' " +
            "   AND alloc.alloc_serial = #{allocSerial}"
    )
    List<StagingFacilityAllocation> getDmlssFacilityAllocationRecord(@Param("allocSerial") Integer allocSerial);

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
            "       sustain_Fund.Funding_Source_Cd AS sustainmentFundRefCode, " +
            "       sustain_Fund.Funding_Source_Nm AS sustainmentFundRefName, " +
            "       sustain_Org.dod_org_cd        AS sustainmentOrgRefCode,  " +
            "       operate_fund.funding_source_cd AS operationalFundRefCode, " +
            "       operate_fund.funding_source_nm AS operationalFundRefName, " +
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
            "       fm_funding_source           sustain_fund, " +
            "       dod_organization            sustain_org,  " +
            "       fm_funding_source           operate_fund, " +
            "       dod_organization            operate_org,  " +
            "       category_code,  " +
            "       facility_reimb_agrmnt_suprt reimb_agrmt  " +
            " WHERE f.facility_serial = alloc.facility_serial " +
            "   AND f.install_serial = i.install_serial " +
            "   AND i.inactive_ind = 'N' " +
            "   AND i.install_serial = installation_site.install_serial " +
            "   AND org.org_cat_cd = 'ORG' " +
            "   AND alloc.user_org_serial = user_org.dod_org_serial(+) " +
            "   AND alloc.sustain_fund_serial = sustain_fund.fm_funding_source_serial(+) " +
            "   AND alloc.sustain_org_serial = sustain_org.dod_org_serial(+) " +
            "   AND alloc.operate_fund_serial = operate_fund.fm_funding_source_serial(+) " +
            "   AND alloc.operate_org_serial = operate_org.dod_org_serial(+) " +
            "   AND alloc.category_serial = category_code.category_serial(+) " +
            "   AND alloc.agrmnt_suprt_serial = reimb_agrmt.agrmnt_suprt_serial(+) " +
            "   AND org.org_host_mtf_ind = 'Y' " +
            "   AND alloc.facility_serial = #{facilitySerial}"
    )
    List<StagingFacilityAllocation> getDmlssFacilityAllocationByFacilityId(@Param("facilitySerial") Integer facilitySerial);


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
            "       org.org_host_mtf_ind = 'Y'  AND " +
            "       config.facility_config_serial = " +
            " #{configSerial}"
    )
    List<StagingFacilityConfiguration> getDmlssFacilityConfigurationRecord(@Param("configSerial") Integer configSerial);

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
            "       org.org_host_mtf_ind = 'Y'  AND " +
            "       facility_occupancy.facoccp_serial = " +
            "  #{occupancySerial}"
    )
    List<StagingFacilityOccupancy> getDmlssFacilityOccupancyRecords(@Param("occupancySerial") Integer occupancySerial);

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
            " WHERE f.install_serial = i.install_serial " +
            "   AND i.inactive_ind = 'N' " +
            "   AND f.facility_serial = p.facility_serial " +
            "   AND p.org_serial = o.org_serial (+)  " +
            "   AND p.permit_type_serial = pt.permit_type_serial " +
            "   AND i.install_serial = installation_site.install_serial " +
            "   AND org.org_cat_cd = 'ORG' " +
            "   AND org.org_host_mtf_ind = 'Y' " +
            "   AND f.facility_serial = " + " #{facilitySerial} " +
            "   AND p.permit_num = "  + " #{permitNumber}"
    )
    List<StagingFacilityPermit> getDmlssFacilityPermitRecord(@Param("facilitySerial") Integer facilitySerial, @Param("permitNumber") String permitNumber);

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
            "       org.org_host_mtf_ind = 'Y' AND "+
            "       f.facility_serial  = " + " #{facilitySerial}" + " AND " +
            "       event.event_type_cd = " + " #{eventTypeCode}"
    )
    List<StagingFacilityReview> getDmlssFacilityReviewRecord(@Param("facilitySerial") Integer facilitySerial, @Param("eventTypeCode") String eventTypeCode);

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
            "       org.org_host_mtf_ind = 'Y' AND "+
            "       f.facility_serial  = " + " #{facilitySerial}" + " AND " +
            "       event.event_name = " + " #{eventTypeDesc}"
    )
    List<StagingFacilityReview> getDmlssFacilityReviewRecordByDesc(@Param("facilitySerial") Integer facilitySerial, @Param("eventTypeDesc") String eventTypeDesc);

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
            "       org.org_host_mtf_ind = 'Y' AND "+
            "       f.facility_serial  = " + " #{facilitySerial}"
    )
    List<StagingFacilityReview> getDmlssFacilityReviewRecordsByFacilityId(Integer facilitySerial);

    @Select("SELECT  "+
            "       p.permit_num                        AS permitNumber,  "+
            "       p.purpose                           AS purpose,  "+
            "       p.regulatory_req                    AS regulatoryRequirement  "+
            "  FROM "+
            "       permit             p  "+
            " WHERE  "+
            "       p.facility_serial = " + " #{facilitySerial}" + " AND " +
            "       p.permit_num = "  + " #{permitNumber}"
    )
    List<StagingFacilityPermit> getBasicFacilityPermits(@Param("facilitySerial") Integer facilitySerial, @Param("permitNumber") String permitNumber);


    @Select( "  SELECT  " +
            "  (SELECT org_id FROM mm_service, org WHERE mm_service.org_serial = org.org_serial) AS SiteID, " +
            "  o.org_serial    AS customer_org_serial, " +
            "  o.org_id        AS customer_org_id, " +
            "  o.org_nm        AS customer_org_nm, " +
            "  poc.last_name      AS custodianLastName, " +
            "  poc.first_name     AS custodianFirstName, " +
            "  poc.phone_num_1    AS custodianPhoneNum, " +
            "  o.delete_ind    AS delete_ind " +
            "  FROM dmlss.org o, " +
            "  dmlss.customer cust, " +
            "  dmlss.POC  " +
            "  WHERE "+
            "  cust.org_serial = o.org_serial AND " +
            "  cust.custdn_poc_ser is not null and  " +
            "  cust.custdn_poc_ser = poc.poc_serial " )
    @Results({
            @Result(property = "custodianFirstName", column = "custodianFirstName"),
            @Result(property = "custodianLastName", column = "custodianLastName"),
            @Result(property = "custodianPhoneNum", column = "custodianPhoneNum"),
            @Result(property = "customerId", column = "customer_org_id"),
            @Result(property = "customerName", column = "customer_org_nm"),
            @Result(property = "customerSerial", column = "customer_org_serial"),
            @Result(property = "siteDodaac", column = "SiteID"),
            @Result(property = "deleteInd", column = "delete_ind")
    })
    List<SiteNerCustomer> getSiteNerCustomer();


    @Select("SELECT org.org_id AS siteDodaac from org where org.org_cat_cd = 'ORG' AND org.org_host_mtf_ind = 'Y'")
    String getDmlssDodaac();
}
