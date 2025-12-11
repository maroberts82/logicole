import {Observable, of} from 'rxjs';
import {OrganizationRef} from '@lc-app-models';
import {Asset} from '../../asset-management/models/asset.model';
import {TransactionReasonRef} from '../models/transaction-reason-ref.model';
import {MEEquipmentType} from '../models/me-equipment-type.model';
import {MedicalEquipmentTransferRequest} from '../models/medical-equipment-transfer-request.model';
import {OperatingSystemRef} from '../models/operating-system-ref.model';
import {SoftwareCompanyRef} from '../models/software-company-ref.model';
import {SoftwareNomenclatureRef} from '../models/software-nomenclature-ref.model';
import {MedicalEquipmentSoftware} from '../models/medical-equipment-software.model';
import {MedicalEquipmentLossRequest} from '../models/medical-equipment-loss-request.model';
import {MedicalEquipmentItemsOnLoan} from '../models/medical-equipment-items-on-loan.model';
import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {FundCodeRef} from '../../../finance/models/fund-code-ref.model';
import {AssetRef} from '../../asset-management/models/asset-ref.model';

export class MedicalEquipmentServiceMock {

  public selectedEquipment: Asset = new Asset();

  constructor() {
  }

  public getEquipmentCustomers(): Observable<OrganizationRef[]> {
    return of([]);
  }

  public getEquipmentItemsByLoanId(loanId: string): Observable<MedicalEquipmentItemsOnLoan[]> {
    return of([]);
  }

  public getMEEquipmentTypes(): Observable<Array<MEEquipmentType>> {
    return of([]);
  }

  public getCommodityRefsByCommodityTypeAndService(commodityType: string): Observable<Array<CommodityCodeRef>> {
    return of([new CommodityCodeRef()]);
  }

  public getFundCodeRefsByService(): Observable<Array<FundCodeRef>> {
    return of([new FundCodeRef()]);
  }

  public getManufacturersBySiteAndAgency(): Observable<Array<ManufacturerRef>> {
    return of([new ManufacturerRef()]);
  }

  public getMEAssetRecordsByIds(ids: Array<string>): Observable<Array<Asset>> {
    return of(Array.of(new Asset()));
  }

  public getSystemECNList(): Observable<Array<AssetRef>> {
    return of(Array.of(new AssetRef()));
  }

  public getTransactionReasonsByCode(code: string): Observable<TransactionReasonRef[]> {
    return of([]);
  }

  public getLossFormNumbers(): Observable<Array<string>> {
    return of([]);
  }

  public getLossReceivingAgencies(): Observable<Array<string>> {
    return of([]);
  }

  public getRoutingIdentifierCodes(): Observable<Array<string>> {
    return of([]);
  }

  public getDodaacOrganizationNames(): Observable<Array<string>> {
    return of([]);
  }

  public getMediumTypes(): Observable<string[]> {
    return of([]);
  }

  public getOrganizationRefsByCurrentUserScope(): Observable<Array<OrganizationRef>> {
    return of([]);
  }

  public getChildOrganizationRefsById(id: string): Observable<Array<OrganizationRef>> {
    return of([]);
  }

  public saveMedicalEquipmentTransfer(medicalEquipmentTransferRequest: MedicalEquipmentTransferRequest): Observable<Array<Asset>> {
    return of([]);
  }

  public saveMedicalEquipmentLoss(medicalEquipmentLossRequest: MedicalEquipmentLossRequest): Observable<Array<Asset>> {
    return of([]);
  }

  public getOperatingSystems(): Observable<OperatingSystemRef[]> {
    return of([]);
  }

  public getSoftwareTypes(): Observable<string[]> {
    return of([]);
  }

  public getSoftwareCompanies(): Observable<SoftwareCompanyRef[]> {
    return of([]);
  }

  public getSoftwareNomenclatures(): Observable<SoftwareNomenclatureRef[]> {
    return of([]);
  }

  public getMedicalEquipmentSoftwareByAssetId(assetId: string): Observable<MedicalEquipmentSoftware[]> {
    return of([]);
  }

}
