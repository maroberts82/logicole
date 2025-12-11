import {Injectable} from '@angular/core';
import {BehaviorSubject, Observable, of} from 'rxjs';
import {ApiService} from '../../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../../services/loader.service';
import {NotificationMessages} from '../constants/notification-messages';
import {NomenclatureDetail} from '../models/nomenclature-detail.model';
import {AssetClassificationService} from '../../services/asset-classification.service';
import {NomenclatureSearchService} from './nomenclature-search.service';
import {FacilitySystem} from '../models/facility-system.model';
import {FacilitySubsystem} from '../models/facility-subsystem.model';
import {AssemblyCategory} from '../models/assembly-category.model';
import {Item} from '../../../../catalog/models/item.model';
import {FederalSupplyClassRef} from '../models/federal-supply-class-ref.model';
import {NomenclatureClassNameRef} from '../models/nomenclature-class-name-ref.model';
import {Nomenclature} from '../models/nomenclature.model';
import {Accountability} from '../../../classification-request/models/accountability.model';
import {ModalityRef} from '../../../modality/models/modality-ref.model';

@Injectable()

export class NomenclatureDetailsService extends ApiService {
  public isEditingAnyComponent: boolean;

  public currentNomenclatureRecord: Nomenclature = new Nomenclature();

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              public assetClassificationService: AssetClassificationService,
              private nomenclatureSearchService: NomenclatureSearchService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSET_CLASSIFICATION_API, logger, http, authenticationService, loaderService);
  }

  public refreshProductItemsList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public getRealPropertyEquipmentNomenclatures(): Observable<Array<NomenclatureDetail>> {
      const action = 'getRealPropertyEquipmentNomenclatures';
      return this.get(action);
  }

  public getMedicalEquipmentNomenclatures(): Observable<NomenclatureDetail> {
    const action = 'getMedicalEquipmentNomenclatures';
    return this.get(action);
  }

  public getAccountableCodes(): Observable<Array<Accountability>> {
    const queryString = 'getAllAccountabilityRecords';
    return this.get(queryString);
  }

  public getModalityRefByNomenclatureId(nomenclatureId: string): Observable<ModalityRef> {
    return this.get(`getModalityRefByNomenclatureId?nomenclatureId=${nomenclatureId}`);
  }

  public getModalityRefs(): Observable<Array<ModalityRef>> {
    return this.get('getModalityRefsByAgency');
  }

  public getRiskLevels(): Observable<any> {
    const queryString = 'getAllRiskLevelRecords';
    return this.get(queryString);
  }

  public getSpecialties(): Observable<any> {
    const queryString = 'getAllSpecialtyRecords';
    return this.get(queryString);
  }

  public getProductItemsByDeviceCode(deviceCode: string): Observable<Array<Item>> {
    const queryString = `getItemsByDeviceCode?deviceCode=${deviceCode}`;
    return this.get(queryString);
  }

  public getFederalSupplyClass(): Observable<FederalSupplyClassRef[]> {
    const queryString = 'getFederalSupplyClass';
    return this.get(queryString);
  }

  public getNomenclatureClassNames(): Observable<NomenclatureClassNameRef[]> {
    const queryString = 'getNomenclatureClassNames';
    return this.get(queryString);
  }

  public createNomenclature(nomenclature: Nomenclature): Observable<Nomenclature> {
    return this.post('createNomenclature', nomenclature);
  }

  public saveNomenclatureRecord(nomenclature: Nomenclature): Observable<Nomenclature> {
    return this.post('updateNomenclature', nomenclature);
  }

  public save() {
    this.saveNomenclatureRecord(this.currentNomenclatureRecord).subscribe((response) => {
      if (response) {
        this.notificationService.successMsg(NotificationMessages.NOMENCLATURE_SAVE_SUCCESS);
        this.nomenclatureSearchService.getNomenclatureSearchResults(this.assetClassificationService.nomenclatureSearchInput);
      }
    });
  }

  public getAllActiveFacilitySystems(): Observable<Array<FacilitySystem>> {
    return this.get('getAllActiveFacilitySystems');
  }

  public getFacilitySubsystemForFacilitySystem(facilitySystemCode: string): Observable<Array<FacilitySubsystem>> {
    return this.get(`getFacilitySubsystemForFacilitySystem?facilitySystemCode=${facilitySystemCode}`);
  }

  public getAssemblyCategoriesForFacilitySubsystem(facilitySubsystemCode: string): Observable<Array<AssemblyCategory>> {
    return this.get(`getAssemblyCategoriesForFacilitySubsystem?facilitySubsystemCode=${facilitySubsystemCode}`);
  }

  public getNomenclaturesByCode(code: string): Observable<Array<Nomenclature>> {
    return this.get(`getNomenclaturesByCode?code=${code}`);
  }

  public setNomenclatureIsActive(id: string, isActive: boolean): Observable<Nomenclature> {
    return this.get(`setNomenclatureIsActive?id=${id}&isActive=${isActive}`);
  }
}
