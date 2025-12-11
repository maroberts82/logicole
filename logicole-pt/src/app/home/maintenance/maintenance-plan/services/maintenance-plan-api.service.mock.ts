import {Observable, of} from 'rxjs';
import {MaintenanceInterval, MaintenancePlan} from '@lc-asset-maintenance-models';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {OrganizationRef} from '@lc-app-models';
import {Nomenclature, NomenclatureRef} from '@lc-asset-classification-models';
import {AssetRef} from '@lc-asset-management-models';
import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {Metadata} from '../../../../models/metadata.model';
import {ItemRef} from '@lc-abi-models';
import {delay} from 'rxjs/operators';
import {Asset} from '../../../asset/asset-management/models/asset.model';
import {MedicalEquipmentMaintenanceProcedureSummary} from '@lc-maintenance-procedure-models';

export class MaintenancePlanApiServiceMock {

  private readonly maintenancePlans = [new MaintenancePlan({
    id: 'test1',
    maintenanceResponsibility: 'Other',
    procedureSummary: new MedicalEquipmentMaintenanceProcedureSummary(),
    localProcedureSummary: new MedicalEquipmentMaintenanceProcedureSummary(),
    assetRef: null,
    isAgencyLevel:false,
    nomenclatureRef: new NomenclatureRef({id: 'n1', nomenclatureText: 'Nom 1', nomenclatureCode: 'n1'}),
    managedByNodeRef: new OrganizationRef({id: 'org1', name: 'Org 1'} as OrganizationRef),
    itemRef: null,
    createdByUserProfileRef: new UserProfileRef(),
    _metadata: new Metadata(),
    maintenanceIntervals: [],
    revisedByUserProfileRef: new UserProfileRef()
  })];

  public findById(id: string): Observable<MaintenancePlan> {
    return of(new MaintenancePlan());
  }

  public createMaintenancePlan(maintenancePlan: MaintenancePlan): Observable<MaintenancePlan> {
    return of(maintenancePlan);
  }

  public updateMaintenancePlanDetail(maintenancePlan: MaintenancePlan): Observable<MaintenancePlan> {
    return of(maintenancePlan);
  }

  public getAgencyMedicalEquipmentMaintenanceProcedureSummaries(): Observable<MedicalEquipmentMaintenanceProcedureSummary[]> {
    return of([new MedicalEquipmentMaintenanceProcedureSummary()]);
  }

  public getNomenclatures(searchInput: SearchInput): Observable<SearchResult<Nomenclature>> {
    const searchResult = new SearchResult<Nomenclature>();
    const nomenclature = new Nomenclature();
    nomenclature.id = 'testNom';
    nomenclature.nomenclatureText = 'Test Nom';
    nomenclature.nomenclatureCode = '123';
    searchResult.results = [nomenclature];
    searchResult.total = 1;
    return of(searchResult).pipe(delay(1));
  }

  public getItemRefs(searchInput: SearchInput): Observable<SearchResult<ItemRef>> {
    const searchResult = new SearchResult<ItemRef>();
    const itemRef = new ItemRef();
    itemRef.id = 'testNom';
    itemRef.enterpriseProductIdentifier = 'testItem';
    searchResult.results = [itemRef];
    searchResult.total = 1;
    return of(searchResult);
  }

  public getMaintenanceResponsibilities(): Observable<string[]> {
    return of(['Test']);
  }

  public getMedicalAssetRefsByNomenclatureId(nomenclatureId: string): Observable<AssetRef[]> {
    return of([new AssetRef()]);
  }

  public getMedicalEquipmentAssets(searchInput: SearchInput): Observable<SearchResult<Asset>> {
    return of(new SearchResult({
      aggregations: [],
      limit: 1000,
      results: [new Asset()],
      total: 0
    }));
  }

  public getMaintenancePlanSearchResults(searchInput: SearchInput): Observable<SearchResult<MaintenancePlan>> {
    return of(new SearchResult({
      aggregations: [],
      limit: 1000,
      results: this.maintenancePlans,
      total: this.maintenancePlans.length
    }));
  }

  public getNomenclatureById(nomenclatureId: string): Observable<Nomenclature> {
    return of(new Nomenclature());
  }

  public getNomenclatureByCode(nomenclatureCode: string): Observable<Nomenclature> {
    return of(new Nomenclature());
  }

  public getMaintenanceIntervals(): Observable<MaintenanceInterval[]> {
    return of([new MaintenanceInterval(), new MaintenanceInterval()]);
  }

  public cloneMaintenancePlan(id: string): Observable<MaintenancePlan> {
    return of(new MaintenancePlan());
  }

  public getItemRefForAsset(assetId: string): Observable<ItemRef> {
    return of(new ItemRef());
  }

  public getMedicalEquipmentMaintenanceProcedureSummaries(): Observable<MedicalEquipmentMaintenanceProcedureSummary[]> {
    return of([]);
  }
}
