import {Observable, of} from 'rxjs';
import {Injectable} from '@angular/core';
import {AssetGroup} from '../../asset-management/models/asset-group.model';
import {AssetGroupRef} from '../../asset-management/models/asset-group-ref.model';

@Injectable()
export class AssetGroupApiServiceMock {

  constructor() {
  }

  public getAssetGroupById(id: string): Observable<AssetGroup> {
    return of();
  }

  public getMedicalEquipmentAssetGroupRefs(): Observable<Array<AssetGroupRef>> {
    return of([new AssetGroupRef()]);
  }

  public getRealPropertyEquipmentAssetGroupRefs(): Observable<Array<AssetGroupRef>> {
    return of([new AssetGroupRef()]);
  }

  public getAssetGroupSearchResults(searchText: string): Observable<Array<AssetGroup>> {
    return of([new AssetGroup()]);
  }

  public removeAssetsFromAssetGroup(assetIdList: string[], assetGroupId: string): Observable<AssetGroup> {
    return of(new AssetGroup());
  }

  public removeEquipmentGroup(assetGroupId: string) {
    return of();
  }

  public saveAssetGroup(assetGroup: AssetGroup): Observable<AssetGroup> {
    return of(new AssetGroup());
  }
}
