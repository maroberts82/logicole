import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {FeatureFlag, FeatureFlagRef} from '@lc-app-models';
import {SystemFeatureFlagApiService} from './system-feature-flag-api.service';
import {RouteInfo} from '@lc-constants/*';
import {StorageService} from '../storage.service';

@Injectable({
  providedIn: 'root'
})
export class SystemFeatureFlagService {

  public static readonly FEATURE_FLAG_KEY = 'featureFlagKey';

  private _returnRoute: RouteInfo;

  constructor(private loggerService: LoggerService,
              private systemFeatureFlagApiService: SystemFeatureFlagApiService,
              private storageService: StorageService) {

  }

  public getFeatureFlags(): Observable<FeatureFlag[]> {
    return this.systemFeatureFlagApiService.getAllFeatureFlags();
  }

  public getFeatureFlagById(id: string): Observable<FeatureFlag> {
    return this.systemFeatureFlagApiService.getFeatureFlagById(id);
  }

  public createFeatureFlag(featureFlag: FeatureFlag): Observable<FeatureFlag> {
    return this.systemFeatureFlagApiService.createFeatureFlag(featureFlag);
  }

  public deleteFeatureFlag(featureFlag: FeatureFlag): Observable<boolean> {
    return this.systemFeatureFlagApiService.deleteFeatureFlag(featureFlag);
  }


  public updateFeatureFlag(featureFlag: FeatureFlag): Observable<FeatureFlag> {
    return this.systemFeatureFlagApiService.updateFeatureFlag(featureFlag);
  }

  public clearFeatureFlagCache() {
    this.storageService.removeData(SystemFeatureFlagService.FEATURE_FLAG_KEY);
  }

  public get selectedFeatureFlag() {
    if (!this.systemFeatureFlagApiService.selectedFeatureFlag) {
      this.systemFeatureFlagApiService.selectedFeatureFlag =
        this.storageService.getData(SystemFeatureFlagService.FEATURE_FLAG_KEY);
    }
    return this.systemFeatureFlagApiService.selectedFeatureFlag;
  }

  public set selectedFeatureFlag(featureFlag: FeatureFlag) {
    this.systemFeatureFlagApiService.selectedFeatureFlag = featureFlag;
    this.storageService.storeData(SystemFeatureFlagService.FEATURE_FLAG_KEY, featureFlag, true);
  }

  public get featureFlagList() {
    return this.systemFeatureFlagApiService.featureFlagList;
  }

  public set featureFlagList(featureFlagList: FeatureFlag[]) {
    this.systemFeatureFlagApiService.featureFlagList = featureFlagList;
  }

  public get returnRoute() {
    return this._returnRoute;
  }

  public set returnRoute(returnRoute: RouteInfo) {
    this._returnRoute = returnRoute;
  }

  public getSelectedFeatureFlagRef() {
    return new FeatureFlagRef(
      this.selectedFeatureFlag.id,
      this.selectedFeatureFlag.name,
      this.selectedFeatureFlag.isEnabled,
      this.selectedFeatureFlag.startDate,
      this.selectedFeatureFlag.endDate,
      this.selectedFeatureFlag.hashValue,
      this.selectedFeatureFlag.excludeOrganizations,
      this.selectedFeatureFlag.includeOrganizations);
  }

  public getSelectedRecords (refList: any[], allRecords: any[]): any[] {
    const selectedRecords = [];
    allRecords.forEach(record => record.isChecked = false);
    if (refList?.length && refList.length > 0) {
      refList.forEach(ref => {
        const index = allRecords.findIndex(record => record.id === ref.id);
        if (index >= 0) {
          allRecords[index].isChecked = true;
          selectedRecords.push(allRecords[index]);
        }
      });
    }
    return selectedRecords;
  }

  public onCheckboxChange(isChecked: boolean, record: any, selectedRecords: any[], allRecords: any[]) {
    if (isChecked) {
      selectedRecords.push({...record, isChecked: isChecked});
    } else {
      const selection = allRecords.filter(availableRecord => availableRecord.id === record.id);
      if (selection.length > 0) {
        selection[0].isChecked = false;
      }
      const index: number = selectedRecords.findIndex(x => x.id === record.id);
      if (index !== -1) {
        selectedRecords.splice(index, 1);
      }
    }
  }

  public onToggleAllCheckboxes(selected: boolean, allRecords: any[]): any[] {
    const selectedRecords = [];
    for (const record of allRecords) {
      record.isChecked = selected;
      if (selected) {
        selectedRecords.push(record);
      }
    }
    return selectedRecords;
  }
}
