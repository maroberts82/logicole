import {Observable, of} from 'rxjs';
import {FeatureFlag} from '@lc-app-models';
import {Injectable} from '@angular/core';

@Injectable()
export class SystemFeatureFlagServiceMock {

  public getFeatureFlags(): Observable<FeatureFlag[]> {
    return of([this.featureFlag]);
  }

  public getActiveFeatureFlags(): Observable<FeatureFlag[]> {
    return of([this.featureFlag]);
  }

  public getFeatureFlagById(id: string): Observable<FeatureFlag> {
    return of(this.featureFlag);
  }

  public getAllActiveFeatureFlagsBySubSystem(subSystem: string): Observable<FeatureFlag[]> {
    return of([this.featureFlag]);
  }

  public getAllFeatureFlagsBySubSystem(subSystem: string): Observable<FeatureFlag[]> {
    return of([this.featureFlag]);
  }

  public createFeatureFlag(featureFlag: FeatureFlag): Observable<FeatureFlag> {
    return of(this.featureFlag);
  }

  public updateFeatureFlag(featureFlag: FeatureFlag): Observable<FeatureFlag> {
    return of(this.featureFlag);
  }

  public isFeatureFlagActive(name: string): Observable<boolean> {
    return of(true);

  }

  public getSubSystems(): Observable<string[]> {
    return of(['test']);
  }

  public get selectedFeatureFlag() {
    return this.featureFlag;
  }

  public set selectedFeatureFlag(featureFlag: FeatureFlag) {

  }

  public get featureFlagList() {
    return [this.featureFlag];
  }

  public set featureFlagList(featureFlagList: FeatureFlag[]) {
    const ffList: FeatureFlag[] = featureFlagList;
  }

  public get returnRoute() {
    return null;
  }

  public getSelectedRecords (refList: any[], allRecords: any[]): any[] {
    return [];
  }

  public onCheckboxChange(isChecked: boolean, record: any, selectedRecords: any[], allRecords: any[]) {

  }

  public onToggleAllCheckboxes(selected: boolean, allRecords: any[]): any[] {
    return [];
  }

  private get featureFlag(): FeatureFlag {
    const featureFlag = new FeatureFlag();
    featureFlag.id = '123';
    featureFlag.name = 'test ff';

    return featureFlag;
  }

}
