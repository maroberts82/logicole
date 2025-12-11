import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '../../../../services/core';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants';
import {AbiUtilityApiService} from './abi-utility-api.service';
import {AbiRecordNavigationService} from './abi-record-navigation.service';

@Injectable()
export class AbiDeltaManagementApiService extends ApiService {

  private serviceName: String = 'ABiDeltaManagementService';
  public lastViewMode: string = null;
  public lastPageNumber: any;
  public lastRowsPerPage: any;
  public deltaUpdateInformation: any;
  public overriddenFieldsLookup: any;
  public overrodeDeltaEnterpriseProductIdentifier: boolean;

  public ngOnInitDone: boolean = false;
  public pageChangeDone: boolean = true;
  public onSaveChangesToDeltaClickedDone: boolean = true;
  public onApplyChangesToStagingClickedDone: boolean = true;
  public onDiscardDeltaChangesClickedDone: boolean = true;
  public stagingUpdateDone: boolean = true;

  public refreshDeltaListNeeded: boolean = false;

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService,
              private abiUtilityService: AbiUtilityApiService,
              private abiRecordNavigationService: AbiRecordNavigationService) {
    super(ApiConstants.ABI_DELTA_API, logger, http, authenticationService, loaderService);
    this.lastPageNumber = 1;
    this.lastRowsPerPage = 25;
    this.abiRecordNavigationService.clearProductsData();
  }

  public goToPageIndex(pageIndex: number): void {
    this.abiRecordNavigationService.goToPageIndex(pageIndex);
  }

  public setInitialRecord(record: any): void {
    this.abiRecordNavigationService.setInitialRecord(record);
  }

  public resetSelectedRecord() {
    this.abiRecordNavigationService.resetSelectedRecord();
    this.overrodeDeltaEnterpriseProductIdentifier = false;
    if (this.deltaUpdateInformation.stagingRecord != null) {
      const stagingEntProdIdType: string = this.deltaUpdateInformation.stagingRecord.enterpriseProductIdentifierType;
      const deltaEntProdIdType: string = this.deltaUpdateInformation.deltaRecord.enterpriseProductIdentifierType;
      const stagingSiteCount: number = this.deltaUpdateInformation.stagingRecord.siteCount;
      const stagingInUseIndicator: string = this.deltaUpdateInformation.stagingRecord.inUseIndicator;

      if (this.deltaUpdateInformation.stagingRecord.catalogSource === 'Research'){
        const stagingEntProdId: string = this.deltaUpdateInformation.stagingRecord.enterpriseProductIdentifier;
        this.abiRecordNavigationService.selectedRecord.enterpriseProductIdentifier = stagingEntProdId;
      }

      if (stagingEntProdIdType !== deltaEntProdIdType) {
        const stagingEntProdId: string = this.deltaUpdateInformation.stagingRecord.enterpriseProductIdentifier;
        switch (stagingEntProdIdType.toUpperCase()) {
          case 'GTIN':
          case 'NDC':
          case 'HIBCC':
            this.overrodeDeltaEnterpriseProductIdentifier = true;
            this.abiRecordNavigationService.selectedRecord.enterpriseProductIdentifierType = stagingEntProdIdType;
            this.abiRecordNavigationService.selectedRecord.enterpriseProductIdentifier = stagingEntProdId;
            this.abiRecordNavigationService.selectedRecord.siteCount = stagingSiteCount;
            this.abiRecordNavigationService.selectedRecord.inUseIndicator = stagingInUseIndicator;
            break;
          default:
            break;
        }
      }
    }
  }

  public selectedRecordHasChanges(): boolean {
    return this.abiRecordNavigationService.selectedRecordHasChanges(this.overrodeDeltaEnterpriseProductIdentifier);
  }

  public searchRecords(filterData) {
    this.logger.debug('%s - Calling searchRecords REST service.', this.serviceName);
    return this.get(`searchRecords?filterData=${encodeURIComponent(filterData)}`);
  }

  public getRecordById(id: string) {
    this.logger.debug('%s - Calling getRecordById REST method.', this.serviceName);
    return this.get(`getRecordById?id=${id}`);
  }

  public updateRecord(updatedRecord) {
    this.logger.debug('%s - Calling updateRecord REST method.', this.serviceName);
    return this.post('updateRecord', updatedRecord);
  }

  public autoMoveDeltaToStaging() {
    this.logger.debug('%s - Calling autoMoveDeltaToStaging REST method.', this.serviceName);
    return this.get('autoMoveDeltaToStaging');
  }

  public getDeltaRequestStatusList() {
    this.logger.debug('%s - Calling getDeltaRequestStatusList REST method.', this.serviceName);
    return this.get('getDeltaRequestStatusList');
  }

  public autoPurgeOldRequests() {
    this.logger.debug('%s - Calling autoPurgeOldRequests REST method.', this.serviceName);
    return this.get('autoPurgeOldRequests');
  }

  public getPriorDeltaRequestCount(olderThanDays: number) {
    this.logger.debug('%s - Calling getPriorDeltaRequestCount REST method.', this.serviceName);
    return this.get(`getPriorDeltaRequestCount?olderThanDays=${olderThanDays}`);
  }

  public getDeltaRequestStatus(deltaRequestId: string) {
    this.logger.debug('%s - Calling getDeltaRequestStatus REST method.', this.serviceName);
    return this.get(`getDeltaRequestStatus?deltaRequestId=${deltaRequestId}`);
  }

  public getDeltaRecordCounts() {
    this.logger.debug('%s - Calling getDeltaRecordCounts REST metho.', this.serviceName);
    return this.get('getDeltaRecordCounts');
  }

  public deleteDeltaRequest(deltaRequestId: string) {
    this.logger.debug('%s - Calling deleteDeltaRequest REST method.', this.serviceName);
    return this.get(`deleteDeltaRequest?deltaRequestId=${deltaRequestId}`);
  }

  public deletePriorDeltaRequests(olderThanDays: number) {
    this.logger.debug('%s - Calling deletePriorDeltaRequests REST method.', this.serviceName);
    return this.get(`deletePriorDeltaRequests?olderThanDays=${olderThanDays}`);
  }

  public validateRecordForStaging(recordRequestingValidation: any) {
    this.logger.debug('%s - Calling validateRecordForStaging REST method.', this.serviceName);
    return this.post('validateRecordForStaging', recordRequestingValidation);
  }

  public getDeltaUpdateInformation(deltaRecordId: string) {
    this.logger.debug('%s - Calling getDeltaUpdateInformation REST method.', this.serviceName);
    return this.get(`getDeltaUpdateInformation?deltaRecordId=${deltaRecordId}`);
  }

  public updateStagingRecord(stagingRecordId: string, updatedRecord: any) {
    this.logger.debug('%s - Calling updateStagingRecord REST method.', this.serviceName);
    return this.post(`updateStagingRecord?stagingRecordId=${stagingRecordId}`, updatedRecord);
  }

  public insertStagingRecord(deltaRecord: any) {
    this.logger.debug('%s - Calling insertStagingRecord REST method.', this.serviceName);
    return this.post('insertStagingRecord', deltaRecord);
  }

  public discardDeltaRecord(deltaRecordId: string) {
    this.logger.debug('%s - Calling discardDeltaRecord REST method.', this.serviceName);
    return this.get(`discardDeltaRecord?deltaRecordId=${deltaRecordId}`);
  }

  public applyIndexToPackagingEntries() {
    const packaging = this.abiRecordNavigationService.selectedRecord.packaging;
    if (packaging !== null) {
      for (let i = 0; i < packaging.length; i++) {
        packaging[i]['index'] = i;
      }
    }
  }

  public removeIndexFromPackagingEntries() {
    this.removeIndexFromPackagingEntriesOnRecord(this.abiRecordNavigationService.selectedRecord);
  }

  public removeIndexFromPackagingEntriesOnRecord(record: any) {
    const packaging = record.packaging;
    if (packaging !== null) {
      for (let i = 0; i < packaging.length; i++) {
        delete packaging[i]['index'];
      }
    }
  }

  public createOverriddenFieldsLookup(): void {
    this.overriddenFieldsLookup = {
      'Basic Product Information': [],
      'Descriptive Attributes': [],
      'Packaging': [],
      'Related Taxonomies': [],
      'Pharmaceutical Product Information': [],
      'Data Source Cross References': [],
      'Approval Information': [],
      'Change Log': [],
      'Internal Use': [],
    };

    if (this.deltaUpdateInformation.nullDeltaValuesWereOverridden) {
      for (let i = 0; i < this.deltaUpdateInformation.deltaFieldsThatWereOverridden.length; i++) {
        const propName = this.deltaUpdateInformation.deltaFieldsThatWereOverridden[i];
        const result = this.abiUtilityService.lookupFieldInformation(propName);
        if (result === null) {
          continue;
        }
        const key = result.fieldGroup;
        const label = result.fieldLabel;
        const value = this.deltaUpdateInformation.stagingRecord[propName];
        const entry = {
          'label': label,
          'property': propName,
          'stagingValue': value
        };
        this.overriddenFieldsLookup[key].push(entry);
      }
    }
  }
}
