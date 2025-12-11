import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable, of} from 'rxjs';
import {Schedule} from '../models/schedule.model';
import {MaintenanceProcedureRef} from '../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {Note} from '@lc-app-models';
import {SearchResult} from '../../../../models/search-result.model';
import {SearchInput} from '../../../../models/search-input.model';
import {ScheduleSummary} from '../models/schedule-summary.model';
import {map} from 'rxjs/operators';
import {QualityBulkUpdateWrapper} from '../models/quality-bulk-update-wrapper';
import {BusinessContactBulkUpdateWrapper} from '../models/business-contact-bulk-update-wrapper';
import {Review} from '../../maintenance-procedures/models/review.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {Site} from '../../../real-property/models/site.model';
import {RoomSummary} from '../../../real-property/space/models/room-summary.model';
import {Facility} from '../../../real-property/models/facility.model';
import {BusinessContact} from '../../../utilities/business-contacts/models/business-contact.model';
import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {WorkOrderSummary} from '../../../work-orders/models/work-order-summary.model';
import {AssetSummary} from '../../asset-management/models/asset-summary.model';
import {AssetGroup} from '../../asset-management/models/asset-group.model';
import {WorkOrder} from '../../../work-orders/models/work-order.model';
import {NomenclatureForDropdown} from '../../classification/nomenclature/models/nomenclature-for-dropdown.model';
import {BulkResponse} from '../models/bulk/bulk-response.model';
import {RealPropertyFundingNodeSummary} from '../../../real-property/models/real-property-funding-node-summary.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {FundingSourceBulkUpdateWrapper} from '../models/funding-source-bulk-update-wrapper';
import {BulkUpdateResults} from '../models/bulk/bulk-update-results.model';


@Injectable({
  providedIn: 'root'
})
export class MaintenanceScheduleApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ASSET_MAINTENANCE_SCHEDULE_API, logger, http, authenticationService, loaderService);
  }

  public getAllSites(): Observable<Site[]> {
    return this.get('getAllSites');
  }

  public getActiveFacilitiesBySiteUid(rpsuid: string): Observable<FacilitySummary[]> {
    return this.get(`getActiveFacilitiesBySiteUid?rpsuid=${rpsuid}`);
  }

  public getFacilityById(facilityId: string): Observable<Facility> {
    return this.get(`getFacilityById?facilityId=${facilityId}`);
  }

  public getRoomSummariesByFacilityId(facilityId: string, selectedStatus: string): Observable<RoomSummary[]> {
    return this.get(`getRoomSummariesByFacilityId?facilityId=${facilityId}&selectedStatus=${selectedStatus}`).pipe(
      map(roomSummaries => this.addRoomSummariesDropdownText(roomSummaries))
    );
  }

  private addRoomSummariesDropdownText(roomSummaries: RoomSummary[]): RoomSummary[] {
    const updatedRoomSummaries: RoomSummary[] = [];
    if (roomSummaries && roomSummaries.length > 0) {
      for (let i = 0; i < roomSummaries.length; i++) {
        const r = roomSummaries[i];
        r.roomDropdownText = r.roomNumber + ' -- ' + r.roomName + ' -- ' + r.roomType;
        updatedRoomSummaries.push(r);
      }
    }
    return updatedRoomSummaries;
  }

  public findSchedules(searchInput: SearchInput): Observable<SearchResult<ScheduleSummary>> {
    return this.post('findSchedules', searchInput);
  }

  public getSchedulesForAsset(assetId: string): Observable<Schedule[]> {
    return this.get(`getSchedulesByAssetId?assetId=${assetId}`);
  }

  public getMaintenanceBusinessContactsBySkill(skillId: string): Observable<BusinessContact[]> {
    return this.get(`getMaintenanceBusinessContactsBySkill?skillId=${skillId}`);
  }

  public getProcedureRefsWithSameNomenclature(nomenclatureId: string): Observable<MaintenanceProcedureRef[]> {
    return this.get(`getProcedureRefsWithSameNomenclature?nomenclatureId=${nomenclatureId}`);
  }

  public getWorkOrderSummariesBySchedule(scheduleId: string): Observable<WorkOrderSummary[]> {
    return this.get(`getWorkOrderSummariesBySchedule?scheduleId=${scheduleId}`);
  }

  public updateScheduleDetail(schedule: Schedule): Observable<Schedule> {
    return this.post('updateScheduleDetail', schedule);
  }

  public deleteSchedule(id: string): Observable<void> {
    return this.get(`deleteSchedule?id=${id}`);
  }

  public saveNewSchedule(schedule: Schedule): Observable<Schedule> {
    return this.post(`saveNewSchedule`, schedule);
  }

  public openNextScheduledWorkOrder(scheduleId: string): Observable<WorkOrder> {
    return this.get(`openNextScheduledWorkOrder?scheduleId=${scheduleId}`, true);
  }

  public addNote(id: string, note: Note): Observable<Schedule> {
    return this.post(`addNote?id=${id}`, note);
  }

  public saveNote(id: string, note: Note): Observable<Schedule> {
    return this.post(`saveNote?id=${id}`, note);
  }

  public removeNote(id: string, note: Note): Observable<Schedule> {
    return this.post(`removeNote?id=${id}`, note);
  }

  public findScheduleById(id: string): Observable<Schedule> {
    return this.get(`findScheduleById?id=${id}`);
  }

  public findSchedulesByIds(ids: string[]): Observable<Schedule[]> {
    return this.post(`findSchedulesByIds`, ids);
  }

  public updateWorkOrderIsDeferred(workOrderId: string, isDeferred: boolean, reason: string): Observable<void> {
    return this.post(`updateWorkOrderIsDeferred?id=${workOrderId}&isDeferred=${isDeferred}`, reason);
  }

  public getNomenclaturesForDropdown(): Observable<NomenclatureForDropdown[]> {
    return this.get('getNomenclaturesForDropdown');
  }

  public getProcedureRefsForNomenclature(nomenclatureId: string): Observable<MaintenanceProcedureRef[]> {
    return this.get(`getProcedureRefsForNomenclature?nomenclatureId=${nomenclatureId}`);
  }

  public getRegulatoryComplianceProcedureRefs(): Observable<MaintenanceProcedureRef[]> {
    return this.get(`getRegulatoryComplianceProcedureRefs`);
  }

  public getNomenclatureById(nomenclatureId: string): Observable<any> {
    return this.get(`getNomenclatureById?nomenclatureId=${nomenclatureId}`);
  }

  public getYearlyAndMonthlySchedulesByAssetAndSkill(schedule: Schedule): Observable<Schedule[]> {
    const assetId = schedule.assetRefs[0].id;
    const skillId = schedule.maintenanceProcedureRef.skillRef.id;
    if (schedule.id) {
      return this.get(
        `getYearlyAndMonthlySchedulesByAssetAndSkill?assetId=${assetId}&skillId=${skillId}&scheduleIdToExclude=${schedule.id}`);
    } else {
      return this.get(`getYearlyAndMonthlySchedulesByAssetAndSkill?assetId=${assetId}&skillId=${skillId}`);
    }
  }

  public updateSectionInspectionForWorkOrders(workOrderIds: string[], isSectionInspection: boolean): Observable<void> {
    return this.post(`updateSectionInspectionForWorkOrders?workOrderIds=${workOrderIds}&isSectionInspection=${isSectionInspection}`, null);
  }

  public getOpenWorkOrderFutureDaysThresholdConfig(): Observable<number> {
    return this.get(`getOpenWorkOrderFutureDaysThresholdConfig`);
  }

  public bulkUpdateBusinessContact(businessContactBulkUpdateWrapper: BusinessContactBulkUpdateWrapper): Observable<BulkResponse> {
    return this.post(`bulkUpdateBusinessContact`, businessContactBulkUpdateWrapper);
  }

  public bulkUpdateQualityAssurance(qualityBulkUpdateWrapper: QualityBulkUpdateWrapper): Observable<number> {
    return this.post(`bulkUpdateQualityAssurance`, qualityBulkUpdateWrapper);
  }

  public bulkUpdateQualityControl(qualityBulkUpdateWrapper: QualityBulkUpdateWrapper): Observable<number> {
    return this.post(`bulkUpdateQualityControl`, qualityBulkUpdateWrapper);
  }

  public bulkUpdateFundingSource(fundingSourceBulkUpdateWrapper: FundingSourceBulkUpdateWrapper): Observable<BulkUpdateResults> {
    return this.post(`bulkUpdateFundingSource`, fundingSourceBulkUpdateWrapper);
  }

  public bulkDeleteMaterialFundingSource(fundingSourceBulkUpdateWrapper: FundingSourceBulkUpdateWrapper): Observable<BulkUpdateResults> {
    return this.post(`bulkDeleteMaterialFundingSource`, fundingSourceBulkUpdateWrapper);
  }

  public saveReview(id: string, review: Review): Observable<Schedule> {
    return this.post(`saveReview?id=${id}`, review);
  }

  public getBusinessContactRef(id: string): Observable<BusinessContactRef> {
    return this.get(`getBusinessContactRef?id=${id}`);
  }

  public getAssetSummariesByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return this.get(`getAssetSummariesByFacilityId?facilityId=${facilityId}`);
  }

  public getMaintenanceProcedureRefs(): Observable<MaintenanceProcedureRef[]> {
    return this.get(`getMaintenanceProcedureRefs`);
  }

  public getAssetSummariesByFacilityIdAndProcedureId(facilityId: string, procedureId: string): Observable<AssetSummary[]> {
    return this.get(`getAssetSummariesByFacilityIdAndProcedureId?facilityId=${facilityId}&procedureId=${procedureId}`);
  }

  public getAssetGroupsByFacilityIdAndProcedureId(facilityId: string, procedureId: string): Observable<AssetGroup[]> {
    return this.get(`getAssetGroupsByFacilityIdAndProcedureId?facilityId=${facilityId}&procedureId=${procedureId}`);
  }

  public getAssetGroupsByFacilityId(facilityId: string): Observable<AssetGroup[]> {
    return this.get(`getAssetGroupsByFacilityId?facilityId=${facilityId}`);
  }

  public getAssetSummariesByAssetGroupId(assetGroupId: string): Observable<AssetSummary[]> {
    return this.get(`getAssetSummariesByAssetGroupId?assetGroupId=${assetGroupId}`);
  }

  public getProjectFundingNodeSummaries(organizationId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getProjectFundingNodeSummaries?organizationNodeId=${organizationId}`);
  }

  public getExpenseFundingNodeSummaries(projectFundingNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getExpenseFundingNodeSummaries?projectFundingNodeId=${projectFundingNodeId}`);
  }

  public getCommodityCodeRefs(organizationId: string): Observable<CommodityCodeRef[]> {
    return this.get(`getCommodityCodeRefs?organizationNodeId=${organizationId}`);
  }

}
