import {Injectable} from '@angular/core';
import {ManufacturerRequest} from '../models/manufacturer-request.model';
import {BehaviorSubject, Observable} from 'rxjs';
import {ClassificationRequestApiService} from './classification-request-api.service';
import {UtilService} from '../../../../services/util.service';
import {Accountability} from '../models/accountability.model';
import {RiskLevel} from '../models/risk-level.model';
import {Specialty} from '../models/specialty.model';
import {PermissionService} from '../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {map, switchMap, tap} from 'rxjs/operators';
import {ClassificationRequestStatus} from '../models/classification-request-status.enum';
import {NomenclatureRequest} from '../models/nomenclature-request.model';
import {LoginService} from '@lc-services/*';

@Injectable()
export class ClassificationRequestService {

  public selectedManufacturerRequest: ManufacturerRequest = new ManufacturerRequest();
  public selectedNomenclatureRequest: NomenclatureRequest = new NomenclatureRequest();

  public refreshActiveNomenclatureReviewsSearch$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshHistoricalNomenclatureReviewsSearch$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshActiveManufacturerReviewsSearch$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshHistoricalManufacturerReviewsSearch$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public isEditingRequestDetails: boolean = false;
  public isReviewer: boolean = false;
  public isRequestor: boolean = false;

  public REWORK_STATUS: string;

  constructor(private classificationRequestApiService: ClassificationRequestApiService,
              private loginService: LoginService,
              private utilService: UtilService,
              private permissionService: PermissionService) {
    this.REWORK_STATUS = ClassificationRequestStatus.REWORK;
  }

  public saveManufacturerRequest(manufacturerRequest: ManufacturerRequest): Observable<ManufacturerRequest> {
      return this.classificationRequestApiService.updateManufacturerRequest(manufacturerRequest).pipe(
        map((manufacturer) => {
          this.setSelectedManufacturerRequest(manufacturer);
          this.refreshActiveManufacturerReviewsSearch$.next(true);
          this.refreshHistoricalManufacturerReviewsSearch$.next(true);
          return manufacturer;
        })
      );
  }

  public saveNomenclatureRequest(nomenclatureRequest: NomenclatureRequest): Observable<NomenclatureRequest> {
    return this.classificationRequestApiService.updateNomenclatureRequest(nomenclatureRequest).pipe(
      map((nomenclature) => {
        this.setSelectedNomenclatureRequest(nomenclature);
        this.refreshActiveNomenclatureReviewsSearch$.next(true);
        this.refreshHistoricalNomenclatureReviewsSearch$.next(true);
        return nomenclature;
      })
    );
  }

  public setSelectedNomenclatureRequest(nomenclature: NomenclatureRequest): void {
    this.selectedNomenclatureRequest = new NomenclatureRequest(this.utilService.deepCopy(nomenclature));
  }

  public setSelectedManufacturerRequest(manufacturer: ManufacturerRequest): void {
    this.selectedManufacturerRequest = new ManufacturerRequest(this.utilService.deepCopy(manufacturer));
  }

  public getAccountableCodes(): Observable<Array<Accountability>> {
    return this.classificationRequestApiService.getAccountableCodes();
  }

  public getRiskLevels(): Observable<Array<RiskLevel>> {
    return this.classificationRequestApiService.getRiskLevels();
  }

  public getSpecialties(): Observable<Array<Specialty>> {
    return this.classificationRequestApiService.getSpecialties();
  }

  public acceptManufacturerRequest(id: string): Observable<ManufacturerRequest> {
    return this.classificationRequestApiService.acceptManufacturerRequest(id).pipe(
      map((manufacturer) => {
        this.refreshActiveManufacturerReviewsSearch$.next(true);
        this.refreshHistoricalManufacturerReviewsSearch$.next(true);
        return manufacturer;
      })
    );
  }

  public acceptNomenclatureRequest(id: string): Observable<NomenclatureRequest> {
    return this.classificationRequestApiService.acceptNomenclatureRequest(id).pipe(
      tap(_ => {
        this.refreshActiveNomenclatureReviewsSearch$.next(true);
        this.refreshHistoricalNomenclatureReviewsSearch$.next(true);
      })
    );
  }

  public rejectManufacturerRequest(id: string, reason: string): Observable<ManufacturerRequest> {
    return this.classificationRequestApiService.rejectManufacturerRequest(id, reason).pipe(
      map((manufacturer) => {
        this.setSelectedManufacturerRequest(manufacturer);
        this.refreshActiveManufacturerReviewsSearch$.next(true);
        this.refreshHistoricalManufacturerReviewsSearch$.next(true);
        return manufacturer;
      })
    );
  }

  public rejectNomenclatureRequest(id: string, reason: string): Observable<NomenclatureRequest> {
    return this.classificationRequestApiService.rejectNomenclatureRequest(id, reason).pipe(
      map((nomenclature) => {
        this.setSelectedNomenclatureRequest(nomenclature);
        this.refreshActiveNomenclatureReviewsSearch$.next(true);
        this.refreshHistoricalNomenclatureReviewsSearch$.next(true);
        return nomenclature;
      })
    );
  }

  public cancelNomenclatureRequest(id: string, reason: string): Observable<NomenclatureRequest> {
    return this.classificationRequestApiService.cancelNomenclatureRequest(id, reason).pipe(
      map((nomenclature) => {
        this.setSelectedNomenclatureRequest(nomenclature);
        this.refreshActiveNomenclatureReviewsSearch$.next(true);
        this.refreshHistoricalNomenclatureReviewsSearch$.next(true);
        return nomenclature;
      })
    );
  }

  public cancelManufacturerRequest(id: string, reason: string): Observable<ManufacturerRequest> {
    return this.classificationRequestApiService.cancelManufacturerRequest(id, reason).pipe(
      map((manufacturer) => {
        this.setSelectedManufacturerRequest(manufacturer);
        this.refreshActiveManufacturerReviewsSearch$.next(true);
        this.refreshHistoricalManufacturerReviewsSearch$.next(true);
        return manufacturer;
      })
    );
  }

  public reworkNomenclatureRequest(id: string, reworkReason: string): Observable<NomenclatureRequest> {
    return this.classificationRequestApiService.reworkNomenclatureRequest(id, reworkReason).pipe(
      map((nomenclature) => {
        this.setSelectedNomenclatureRequest(nomenclature);
        this.refreshActiveNomenclatureReviewsSearch$.next(true);
        this.refreshHistoricalNomenclatureReviewsSearch$.next(true);
        return nomenclature;
      })
    );
  }

  public reworkManufacturerRequest(id: string, reworkReason: string): Observable<ManufacturerRequest> {
    return this.classificationRequestApiService.reworkManufacturerRequest(id, reworkReason).pipe(
      map((manufacturer) => {
        this.setSelectedManufacturerRequest(manufacturer);
        this.refreshActiveManufacturerReviewsSearch$.next(true);
        this.refreshHistoricalManufacturerReviewsSearch$.next(true);
        return manufacturer;
      })
    );
  }

  public submitManufacturerRequestForReview(manufacturerRequest: ManufacturerRequest): Observable<ManufacturerRequest> {
    return this.classificationRequestApiService.submitManufacturerRequestForReview(manufacturerRequest).pipe(
      map((manufacturerReq: ManufacturerRequest) => {
        this.setSelectedManufacturerRequest(manufacturerReq);
        this.refreshActiveManufacturerReviewsSearch$.next(true);
        this.refreshHistoricalManufacturerReviewsSearch$.next(true);
        return manufacturerReq;
      })
    );
  }

  public submitNomenclatureRequestForReview(nomenclature: NomenclatureRequest): Observable<NomenclatureRequest> {
    return this.classificationRequestApiService.submitNomenclatureRequestForReview(nomenclature).pipe(
      map((nomenclatureReq: NomenclatureRequest) => {
        this.setSelectedNomenclatureRequest(nomenclatureReq);
        this.refreshActiveNomenclatureReviewsSearch$.next(true);
        this.refreshHistoricalNomenclatureReviewsSearch$.next(true);
        return nomenclatureReq;
      })
    );
  }

  public saveNomenclatureRequestComment(id: string, serviceOrgId: string, comment: string): Observable<NomenclatureRequest> {
    return this.classificationRequestApiService.saveNomenclatureRequestComment(id, serviceOrgId, comment).pipe(
      map((nomenclature) => {
        this.setSelectedNomenclatureRequest(nomenclature);
        this.refreshActiveNomenclatureReviewsSearch$.next(true);
        this.refreshHistoricalNomenclatureReviewsSearch$.next(true);
        return nomenclature;
      })
    );
  }

  public deleteNomenclatureRequestComment(id: string, serviceOrgId: string, commentId: string): Observable<NomenclatureRequest> {
    return this.classificationRequestApiService.deleteNomenclatureRequestComment(id, serviceOrgId, commentId).pipe(
      map((nomenclature) => {
        this.setSelectedNomenclatureRequest(nomenclature);
        this.refreshActiveNomenclatureReviewsSearch$.next(true);
        this.refreshHistoricalNomenclatureReviewsSearch$.next(true);
        return nomenclature;
      })
    );
  }

  public saveManufacturerRequestComment(id: string, serviceOrgId: string, comment: string): Observable<ManufacturerRequest> {
    return this.classificationRequestApiService.saveManufacturerRequestComment(id, serviceOrgId, comment).pipe(
      map((manufacturer) => {
        this.setSelectedManufacturerRequest(manufacturer);
        this.refreshActiveManufacturerReviewsSearch$.next(true);
        this.refreshHistoricalManufacturerReviewsSearch$.next(true);
        return manufacturer;
      })
    );
  }

  public deleteManufacturerRequestComment(id: string, serviceOrgId: string, commentId: string): Observable<ManufacturerRequest> {
    return this.classificationRequestApiService.deleteManufacturerRequestComment(id, serviceOrgId, commentId).pipe(
      map((manufacturer) => {
        this.setSelectedManufacturerRequest(manufacturer);
        this.refreshActiveManufacturerReviewsSearch$.next(true);
        this.refreshHistoricalManufacturerReviewsSearch$.next(true);
        return manufacturer;
      })
    );
  }

  public canEditSection(): boolean {
    return !this.isEditingRequestDetails;
  }

  public checkClassificationRequestCreatePermissions(): void {
    this.isRequestor = this.permissionService.checkElements(ElementConstants.EQUIPMENT_CLASSIFICATION_REQUEST_CREATE);
  }

  public checkClassificationRequestReviewPermissions(): void {
    this.isReviewer = this.permissionService.checkElements(ElementConstants.EQUIPMENT_CLASSIFICATION_REQUEST_REVIEW);
  }

  public isManufacturerReviewDone(): boolean {
    return this.selectedManufacturerRequest.status === ClassificationRequestStatus.REJECTED ||
      this.selectedManufacturerRequest.status === ClassificationRequestStatus.ACCEPTED ||
      this.selectedManufacturerRequest.status === ClassificationRequestStatus.CANCELLED;

  }

  public isNomenclatureReviewDone(): boolean {
    return this.selectedNomenclatureRequest.status === ClassificationRequestStatus.REJECTED ||
      this.selectedNomenclatureRequest.status === ClassificationRequestStatus.ACCEPTED ||
      this.selectedNomenclatureRequest.status === ClassificationRequestStatus.CANCELLED;

  }

  public formatManufacturerNameCode(manufacturerName: string, manufacturerCode: any): string {
    const str = !this.utilService.isStringNullOrEmpty(manufacturerCode) ? ' - ' + manufacturerCode : '';
    return manufacturerName + str;
  }

  public setPreviousMfrRef(): void {
    if (this.selectedManufacturerRequest.previousManufacturerRef) {
      this.selectedManufacturerRequest.previousManufacturerRef.manufacturerNameCode =
        this.formatManufacturerNameCode(this.selectedManufacturerRequest.previousManufacturerRef.manufacturerName,
          this.selectedManufacturerRequest.previousManufacturerRef.manufacturerCode);
    }
  }
}
