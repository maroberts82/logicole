import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {MaintenanceInterval, MaintenancePlan} from '@lc-asset-maintenance-models';
import {Observable} from 'rxjs';
import {Nomenclature} from '@lc-asset-classification-models';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {AssetRef} from '@lc-asset-management-models';
import {ItemRef} from '@lc-abi-models';
import {Asset} from '../../../asset/asset-management/models/asset.model';
import {MedicalEquipmentMaintenanceProcedureSummary} from '@lc-maintenance-procedure-models';

@Injectable({
  providedIn: 'root'
})
export class MaintenancePlanApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.MAINTENANCE_PLAN_API, logger, http, authenticationService, loaderService);
  }

  public findById(id: string): Observable<MaintenancePlan> {
    return this.get(`findById?id=${id}`);
  }

  public createMaintenancePlan(maintenancePlan: MaintenancePlan): Observable<MaintenancePlan> {
    return this.post('createMaintenancePlan', maintenancePlan);
  }

  public updateMaintenancePlanDetail(maintenancePlan: MaintenancePlan): Observable<MaintenancePlan> {
    return this.post('updateMaintenancePlanDetail', maintenancePlan);
  }

  public updateSiteProcedureForAgencyPlan(maintenancePlan: MaintenancePlan): Observable<MaintenancePlan> {
    return this.post('updateSiteProcedureForAgencyPlan', maintenancePlan);
  }

  public getNomenclatures(searchInput: SearchInput): Observable<SearchResult<Nomenclature>> {
    return this.post('getNomenclatures', searchInput);
  }

  public getMaintenanceResponsibilities(): Observable<string[]> {
    return this.get('getMaintenanceResponsibilities');
  }

  public getMedicalEquipmentMaintenanceProcedureSummaries(): Observable<MedicalEquipmentMaintenanceProcedureSummary[]> {
    return this.get('getMedicalEquipmentMaintenanceProcedureSummaries');
  }

  public getAgencyMedicalEquipmentMaintenanceProcedureSummaries(): Observable<MedicalEquipmentMaintenanceProcedureSummary[]> {
    return this.get('getAgencyMedicalEquipmentMaintenanceProcedureSummaries');
  }

  public getMedicalAssetRefsByNomenclatureId(nomenclatureId: string): Observable<AssetRef[]> {
    return this.get(`getMedicalAssetRefsByNomenclatureId?nomenclatureId=${nomenclatureId || ''}`);
  }

  public getMedicalEquipmentAssets(searchInput: SearchInput): Observable<SearchResult<Asset>> {
    return this.post('getMedicalEquipmentAssets', searchInput);
  }

  public getMaintenancePlanSearchResults(searchInput: SearchInput): Observable<SearchResult<MaintenancePlan>> {
    return this.post('getMaintenancePlanSearchResults', searchInput);
  }

  public getNomenclatureById(nomenclatureId: string): Observable<Nomenclature> {
    return this.get(`getNomenclatureById?nomenclatureId=${nomenclatureId}`);
  }

  public getNomenclatureByCode(nomenclatureCode: string): Observable<Nomenclature> {
    return this.get(`getNomenclatureByCode?nomenclatureCode=${nomenclatureCode}`);
  }

  public getMaintenanceIntervals(): Observable<MaintenanceInterval[]> {
    return this.get(`getMaintenanceIntervals`);
  }

  public cloneMaintenancePlan(id: string): Observable<MaintenancePlan> {
    return this.get(`cloneMaintenancePlan?id=${id}`);
  }

  public getItemRefs(searchInput: SearchInput): Observable<SearchResult<ItemRef>> {
    return this.post(`getItemRefs`, searchInput);
  }

  public deletePlan(id: string): Observable<void> {
    return this.get(`deleteById?id=${id}`);
  }

  public getItemRefForAsset(assetId: string): Observable<ItemRef> {
    return this.get(`getItemRefForAsset?assetId=${assetId}`);
  }
}

