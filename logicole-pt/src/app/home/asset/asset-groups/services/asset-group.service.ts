import {LoggerService, StateNavigationService} from '@lc-services/*';
import {Injectable} from '@angular/core';
import {BehaviorSubject, Observable} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {AssetGroupApiService} from './asset-group-api.service';
import {AssetGroup} from '../../asset-management/models/asset-group.model';
import {AssetGroupSearchResults} from '../../asset-management/models/asset-group-search-results.model';
import {tap} from 'rxjs/operators';
import {AssetApiService} from '../../asset-management/services/asset-api.service';
import {RouteConstants} from '@lc-constants/*';

@Injectable()
export class AssetGroupService {

  public assetGroupSearchResults: Array<AssetGroupSearchResults> = [];
  public assetGroupTypeOptions: Array<string> = [];
  public selectedAssetGroup: AssetGroup = new AssetGroup();

  public currentGroupPosition: number = 0;

  public assetGroupNew: boolean = false;
  public isEditingAnyComponent: boolean = false;

  public readonly REAL_PROPERTY_EQUIPMENT: string = 'Real Property Equipment';

  public refreshGroupData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor(private assetGroupApiService: AssetGroupApiService,
              private assetRecordApiService: AssetApiService,
              private logger: LoggerService,
              private navigationService: StateNavigationService) {

  }

  public addAssetsToAssetGroup(assetGroupId: string, assetIdList: string[]): Observable<AssetGroup> {
    return this.assetGroupApiService.addAssetsToAssetGroup(assetGroupId, assetIdList).pipe(
      tap(assetGroup => this.selectedAssetGroup = assetGroup),
      tap(() => this.refreshGroupData$.next(true))
    );
  }

  public currentGroupChanged(selectedPos: number) {
    this.currentGroupPosition = selectedPos;
  }

  public getAssetGroupById(id: string): Observable<AssetGroup> {
    return this.assetGroupApiService.getAssetGroupById(id);
  }

  public getAssetGroupSearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;

    return this.assetGroupApiService.getAssetGroupSearchResults(searchInput);
  }

  public getAssetGroupTypes(): Observable<string[]> {
    return this.assetRecordApiService.getAssetTypes();
  }

  public gotoEquipmentGroupDetails(groupId: string) {
    this.getAssetGroupById(groupId).subscribe(result => {
      this.selectedAssetGroup = result;
      this.navigationService.navigateTo(RouteConstants.EQUIPMENT_GROUPS_DETAIL);
    });
  }

  public loadAssetGroupTypes() {
    this.getAssetGroupTypes().subscribe((assetGroupTypes: Array<string>) => {
      this.assetGroupTypeOptions = assetGroupTypes.sort();
      this.selectedAssetGroup.assetType = this.assetGroupTypeOptions[0];
    });
  }

  public removeAssetsFromAssetGroup(assetIdList: string[], assetGroupId: string): Observable<AssetGroup> {
    return this.assetGroupApiService.removeAssetsFromAssetGroup(assetIdList, assetGroupId).pipe(
      tap(assetGroup => this.selectedAssetGroup = assetGroup),
      tap(() => this.refreshGroupData$.next(true))
    );
  }

  public removeEquipmentGroup(assetGroupId: string) {
    return this.assetGroupApiService.removeEquipmentGroup(assetGroupId).pipe(
      tap(() => this.refreshGroupData$.next(true))
    );
  }

  public saveAssetGroup(assetGroup: AssetGroup): Observable<AssetGroup> {
    return this.assetGroupApiService.saveAssetGroup(assetGroup).pipe(
      tap(assetGroup => this.selectedAssetGroup = assetGroup),
      tap(() => this.refreshGroupData$.next(true))
    );
  }

  public getAssetScheduleCountByGroupId (assetGroupId: string) {
    return this.assetGroupApiService.getAssetScheduleCountByGroupId(assetGroupId).pipe(
      tap(() => this.refreshGroupData$.next(true))
    );
  }
}
