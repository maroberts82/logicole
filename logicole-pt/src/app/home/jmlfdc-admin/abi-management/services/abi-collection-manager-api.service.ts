import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '../../../../services/core';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants';
import {CollectionInfo} from '../models/collection-info.model';
import {UnspscCriticalItemCategoryMapRecord} from '../models/unspsc-critical-item-category-map-record.model';

@Injectable()
export class AbiCollectionManagerApiService extends ApiService {

  private serviceName: string = 'ABiCollectionManagerService';
  public abiCollectionList: Array<string>;
  public selectedCollectionName: string;
  public selectedCollectionInfo: CollectionInfo;
  public collectionEditorColumns: any[] = [];
  public collectionData: Array<any>;
  public filteredCollectionData: Array<any>;
  public collectionEditorLastColumnFilters: any;
  public collectionDataRecordCount: number;
  public selectedCollectionRecordId: string;
  public collectionRowBeingEdited: any;
  public addOrEditMode: string;
  public collectionQueryObject: any = null;
  public refreshDataCollections: boolean;

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ABI_COLLECTION_MANAGER_API, logger, http, authenticationService, loaderService);
  }

  public getCollectionList(): any {
    this.logger.debug('%s - Calling getCollectionList REST method.', this.serviceName);
    return this.get('getCollectionList');
  }

  public getCollectionInfo(collectionName: string): any {
    this.logger.debug('%s - Calling getCollectionInfo REST method.', this.serviceName);
    return this.get(`getCollectionInfo?collectionName=${collectionName}`);
  }

  public getRecordCountForCollection(collectionName: string): any {
    this.logger.debug('%s - Calling getRecordCountForCollection REST method.', this.serviceName);
    return this.get(`getRecordCountForCollection?collectionName=${collectionName}`);
  }

  public getCollectionData(collectionName: string, collectionQueryObject: string): any {
    this.logger.debug('%s - Calling getCollectionData REST method.', this.serviceName);
    return this.post(`getCollectionData?collectionName=${collectionName}`, collectionQueryObject);
  }

  public downloadCollectionData(collectionName: string): any {
    this.logger.debug('%s - Calling downloadCollectionData REST method.', this.serviceName);
    return this.getArrayBuffer(`downloadCollectionData?collectionName=${collectionName}`);
  }

  public deleteCollectionRecord(collectionName: string, recordId: string) {
    this.logger.debug('%s - Calling deleteCollectionRecord REST method.', this.serviceName);
    return this.get(`deleteCollectionRecord?collectionName=${collectionName}&recordId=${recordId}`);
  }

  public validateBeforeUpsert(collectionName: string, recordToUpdateJson: string) {
    this.logger.debug('%s - Calling validateBeforeUpsert REST method.', this.serviceName);
    return this.post(`validateBeforeUpsert?collectionName=${collectionName}`, recordToUpdateJson);
  }

  public upsertCollectionRecord(collectionName: string, recordToUpdateJson: string) {
    this.logger.debug('%s - Calling updateCollectionRecord REST method.', this.serviceName);
    return this.post(`upsertCollectionRecord?collectionName=${collectionName}`, recordToUpdateJson);
  }

}
