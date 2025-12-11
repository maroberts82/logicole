import {Injectable} from '@angular/core';
import {ScheduleBusinessContact} from '../models/schedule-business-contact.model';
import {SkillRef} from '../../maintenance-procedures/models/skill-ref.model';
import {CurrencyPipe} from '@angular/common';
import {BehaviorSubject, Observable} from 'rxjs';
import {MaintenanceScheduleApiService} from './maintenance-schedule-api.service';
import {LoggerService} from '@lc-logger-service';
import {ScheduleSummary} from '../models/schedule-summary.model';
import {BusinessContactBulkUpdateWrapper} from '../models/business-contact-bulk-update-wrapper';
import {takeUntil, tap} from 'rxjs/operators';
import {BusinessContact} from '../../../utilities/business-contacts/models/business-contact.model';
import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {Service} from '../../../utilities/business-contacts/models/service.model';
import {BusinessContactsService} from '../../../utilities/business-contacts/services/business-contacts.service';
import {Personnel} from '../../../utilities/business-contacts/models/personnel.model';
import {BulkResponse} from '../models/bulk/bulk-response.model';
import {BulkUpdateResults} from '../models/bulk/bulk-update-results.model';
import {FundingSourceBulkUpdateWrapper} from '../models/funding-source-bulk-update-wrapper';
import {RealPropertyFundingNodeSummary} from '../../../real-property/models/real-property-funding-node-summary.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {FundingNodeRef} from '../../../finance/models/funding-node-ref.model';
import {RealPropertyFunding} from '../../../real-property/models/real-property-funding.model';


@Injectable()
export class MaintenanceScheduleBulkUpdateService {
  public refreshMaintenanceSchedules$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public readonly BUSINESS_CONTACT_PERSONNEL_OPTION = 1;
  public readonly QUALITY_ASSURANCE_OPTION = 2;
  public readonly QUALITY_CONTROL_OPTION = 3;
  public readonly FUNDING_SOURCE_OPTION = 4;
  public readonly DELETE_MATERIAL_FUNDING_SOURCE_OPTION = 5;

  public fieldOptions: any[] = [
    {text: 'Business Name/Contact', value: this.BUSINESS_CONTACT_PERSONNEL_OPTION},
    {text: 'Update Funding Source', value: this.FUNDING_SOURCE_OPTION},
    {text: 'Delete Material Funding Source', value: this.DELETE_MATERIAL_FUNDING_SOURCE_OPTION}
  ];

  public fieldToUpdate: number;
  public isQualityAssuranceRequired: boolean;
  public isQualityControlRequired: boolean;
  public skillRef: SkillRef;
  public selectedBusinessContactId: string;
  public selectedServicePersonnelId: string;
  public selectedPersonnel: string;
  public servicePersonnelOptions: any[] = [];
  public scheduleBusinessContact: ScheduleBusinessContact;
  public schedules: ScheduleSummary[];
  public laborProjectCenterSelectedOption: RealPropertyFundingNodeSummary;
  public materialProjectCenterSelectedOption: RealPropertyFundingNodeSummary;
  public laborExpenseCenterSelectedOption: RealPropertyFundingNodeSummary;
  public materialExpenseCenterSelectedOption: RealPropertyFundingNodeSummary;
  public laborCommodityCodeSelectedOption: CommodityCodeRef;
  public materialCommodityCodeSelectedOption: CommodityCodeRef;
  public bulkResults: BulkResponse = new BulkResponse();
  public bulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  constructor(private currencyPipe: CurrencyPipe,
              private logger: LoggerService,
              private maintenanceScheduleApiService: MaintenanceScheduleApiService) {
  }

  public resetFields(): void {
    this.fieldToUpdate = null;
    this.isQualityAssuranceRequired = null;
    this.isQualityControlRequired = null;
    this.skillRef = null;
    this.selectedBusinessContactId = null;
    this.selectedServicePersonnelId = null;
    this.servicePersonnelOptions = [];
    this.scheduleBusinessContact = null;
    this.selectedPersonnel = null;
  }

  public updateSelectedServicePersonnel(personnel: Personnel) {
    this.scheduleBusinessContact.personnel = personnel;
  }

  public saveBulkUpdates(): Observable<BulkResponse> {
    let saveOperation;
    const scheduleIds = this.schedules.map(schedule => schedule.id);
    switch (this.fieldToUpdate) {
      case this.BUSINESS_CONTACT_PERSONNEL_OPTION:
        const businessContactBulkUpdateWrapper = new BusinessContactBulkUpdateWrapper();
        businessContactBulkUpdateWrapper.ids = scheduleIds;
        businessContactBulkUpdateWrapper.scheduleBusinessContact = this.scheduleBusinessContact;
        saveOperation = this.maintenanceScheduleApiService.bulkUpdateBusinessContact(businessContactBulkUpdateWrapper)
          .pipe(
            tap(results => {
              this.refreshMaintenanceSchedules$.next(true);
              this.bulkResults = new BulkResponse(results);
            })
          );
        break;
      case this.FUNDING_SOURCE_OPTION:
          const fundingSourceBulkUpdateWrapper = new FundingSourceBulkUpdateWrapper();
          fundingSourceBulkUpdateWrapper.ids = scheduleIds;
          fundingSourceBulkUpdateWrapper.laborFunding = new RealPropertyFunding();
          fundingSourceBulkUpdateWrapper.laborFunding.projectFundingNodeRef = new FundingNodeRef();
          fundingSourceBulkUpdateWrapper.laborFunding.expenseFundingNodeRef = new FundingNodeRef();
          fundingSourceBulkUpdateWrapper.laborFunding.commodityCodeRef = new CommodityCodeRef();
          fundingSourceBulkUpdateWrapper.laborFunding.projectFundingNodeRef.id = this.laborProjectCenterSelectedOption.id;
          fundingSourceBulkUpdateWrapper.laborFunding.expenseFundingNodeRef.id = this.laborExpenseCenterSelectedOption.id;
          fundingSourceBulkUpdateWrapper.laborFunding.commodityCodeRef = this.laborCommodityCodeSelectedOption;
          if (this.materialProjectCenterSelectedOption.id !== null) {
            fundingSourceBulkUpdateWrapper.materialFunding = new RealPropertyFunding();
            fundingSourceBulkUpdateWrapper.materialFunding.projectFundingNodeRef = new FundingNodeRef();
            fundingSourceBulkUpdateWrapper.materialFunding.expenseFundingNodeRef = new FundingNodeRef();
            fundingSourceBulkUpdateWrapper.materialFunding.commodityCodeRef = new CommodityCodeRef();
            fundingSourceBulkUpdateWrapper.materialFunding.projectFundingNodeRef.id = this.materialProjectCenterSelectedOption.id;
            fundingSourceBulkUpdateWrapper.materialFunding.expenseFundingNodeRef.id = this.materialExpenseCenterSelectedOption.id;
            fundingSourceBulkUpdateWrapper.materialFunding.commodityCodeRef = this.materialCommodityCodeSelectedOption;
          }
          saveOperation = this.maintenanceScheduleApiService.bulkUpdateFundingSource(fundingSourceBulkUpdateWrapper).pipe(tap(results => {
            this.refreshMaintenanceSchedules$.next(true);
            this.bulkUpdateResults = results;
          }));
          break;
      case this.DELETE_MATERIAL_FUNDING_SOURCE_OPTION:
        const deleteMaterialBulkUpdateWrapper = new FundingSourceBulkUpdateWrapper();
        deleteMaterialBulkUpdateWrapper.ids = scheduleIds;
        if (this.materialProjectCenterSelectedOption.id !== null) {
          deleteMaterialBulkUpdateWrapper.materialFunding = new RealPropertyFunding();
          deleteMaterialBulkUpdateWrapper.materialFunding.projectFundingNodeRef = new FundingNodeRef();
          deleteMaterialBulkUpdateWrapper.materialFunding.expenseFundingNodeRef = new FundingNodeRef();
          deleteMaterialBulkUpdateWrapper.materialFunding.commodityCodeRef = new CommodityCodeRef();
          deleteMaterialBulkUpdateWrapper.materialFunding.projectFundingNodeRef.id = this.materialProjectCenterSelectedOption.id;
          deleteMaterialBulkUpdateWrapper.materialFunding.expenseFundingNodeRef.id = this.materialExpenseCenterSelectedOption.id;
          deleteMaterialBulkUpdateWrapper.materialFunding.commodityCodeRef = this.materialCommodityCodeSelectedOption;
        }
        saveOperation = this.maintenanceScheduleApiService.bulkDeleteMaterialFundingSource(deleteMaterialBulkUpdateWrapper).pipe(tap(results => {
          this.refreshMaintenanceSchedules$.next(true);
          this.bulkUpdateResults = results;
        }));
        break;
        default:
          this.logger.error(`Unknown fieldToUpdate value: ${this.fieldToUpdate}`);
        }
        return saveOperation;
  }

}
