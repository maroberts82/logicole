import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {AssetGroup} from '../../asset-management/models/asset-group.model';
import {AssetGroupRef} from '../../asset-management/models/asset-group-ref.model';

@Injectable()
export class AssetGroupApiService extends ApiService {
  private serviceName: String = 'Equipment Group API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSET_GROUP_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public addAssetsToAssetGroup(assetGroupId: string, assetIdList: string[]): Observable<AssetGroup> {
    return this.post(`addAssetsToAssetGroup?assetGroupId=${assetGroupId}`, assetIdList);
  }

  public getAssetGroupById(id: string): Observable<AssetGroup> {
    return this.get(`getAssetGroupById?assetGroupId=${id}`);
  }

  public getMedicalEquipmentAssetGroupRefs(): Observable<Array<AssetGroupRef>> {
    return this.get(`getMedicalEquipmentAssetGroupRefs`);
  }

  public getRealPropertyEquipmentAssetGroupRefs(nomenclatureId: string, facilityId: string): Observable<Array<AssetGroupRef>> {
    return this.get('getRealPropertyEquipmentAssetGroupRefs?nomenclatureId=' + nomenclatureId + '&facilityId=' + facilityId);
  }

  public getAssetGroupSearchResults(searchInput: SearchInput) {
    return this.post('getAssetGroupSearchResults', searchInput);
  }

  public removeAssetsFromAssetGroup(assetIdList: string[], assetGroupId: string): Observable<AssetGroup> {
    return this.post(`removeAssetsFromAssetGroup?assetGroupId=${assetGroupId}`, assetIdList);
  }

  public removeEquipmentGroup(assetGroupId: string) {
    return this.get('deleteAssetGroupById?assetGroupId=' + assetGroupId);
  }

  public getAssetScheduleCountByGroupId(assetGroupId: string) {
    return this.get('getAssetScheduleCountByGroupId?assetGroupId=' + assetGroupId);
  }

  public saveAssetGroup(assetGroup: AssetGroup): Observable<AssetGroup> {
    return this.post('saveAssetGroup', assetGroup);
  }
}
