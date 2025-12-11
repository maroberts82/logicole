import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Attachment, Note, OrganizationRef} from '@lc-app-models';
import {Observable, of} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {Asset} from '../../asset-management/models/asset.model';
import {Item} from '../../../catalog/models/item.model';
import {MEEquipmentType} from '../models/me-equipment-type.model';
import {Ownership} from '../models/ownership.model';
import {MEConditionEntry} from '../models/me-condition-entry.model';
import {AccountingStatus} from '../models/accounting-status.model';
import {AssetBusinessContact} from '../../asset-management/models/asset-business-contact.model';
import {AssetCostSummary} from '../../asset-management/models/asset-cost-summary.model';
import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {AssetAcquisitionInformation} from '../../asset-management/models/asset-acquisition-information.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {Room} from '../../../real-property/space/models/space.model';
import {Floor} from '../../../real-property/space/models/floor.model';
import {AssetLocationInformation} from '../../asset-management/models/asset-location-information.model';
import {TransactionReasonRef} from '../models/transaction-reason-ref.model';
import {SoftwareCompanyRef} from '../models/software-company-ref.model';
import {OperatingSystemRef} from '../models/operating-system-ref.model';
import {MedicalEquipmentSoftware} from '../models/medical-equipment-software.model';
import {MedicalEquipmentTransferRequest} from '../models/medical-equipment-transfer-request.model';
import {SoftwareNomenclatureRef} from '../models/software-nomenclature-ref.model';
import {MedicalEquipmentLossRequest} from '../models/medical-equipment-loss-request.model';
import {MedicalEquipmentAssetLoan} from '../models/medical-equipment-asset-loan.model';
import {MedicalEquipmentItemsOnLoan} from '../models/medical-equipment-items-on-loan.model';
import {EquipmentItemRenewalInformation} from '../models/equipment-item-renewal-information.model';
import {CatalogRef} from 'app/home/catalog/models/catalog-ref.model';
import {DurableItemsOnLoan} from '../models/durable-items-on-loan.model';
import {DurableItemRenewalInformation} from '../models/durable-item-renewal-information.model';
import {ItemRef} from '../../../catalog/models/item-ref.model';
import {MedicalEquipmentGainDTO} from '../models/medical-equipment-gain-dto.model';
import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {FundCodeRef} from '../../../finance/models/fund-code-ref.model';
import {AssetRef} from '../../asset-management/models/asset-ref.model';

@Injectable()
export class MedicalEquipmentApiService extends ApiService{

  private serviceName: String = 'Medical Equipment API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.MEDICAL_EQUIPMENT_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public addDurableItemsToLoan(loanId: string, durableItemsList: DurableItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`addDurableItemsToLoan?id=${loanId}`, durableItemsList);
  }

  public addEquipmentItemsToLoan(loanId: string, equipmentItemsList: MedicalEquipmentItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`addEquipmentItemsToLoan?id=${loanId}`, equipmentItemsList);
  }

  public addEquipmentNote(equipmentId: string, note: Note): Observable<Asset> {
    return this.post(`addEquipmentNote?id=${equipmentId}`, note);
  }

  public addMedicalEquipmentAssetLoanNote(loanId: string, note: Note): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`addMedicalEquipmentAssetLoanNote?id=${loanId}`, note);
  }

  public findEquipmentItems(searchString: string): Observable<ItemRef[]> {
    return this.get(`findEquipmentItems?searchString=${searchString}`);
  }

  public gainMedicalEquipment(medicalEquipmentGainDTO: MedicalEquipmentGainDTO): Observable<Asset[]> {
    return this.post(`gainMedicalEquipment`, medicalEquipmentGainDTO);
  }

  public getAccountingStatus(): Observable<Array<AccountingStatus>> {
    return this.get(`getAccountingStatus`);
  }

  public getDocumentTypes(): Observable<String[]> {
    return this.get('getDocumentTypes');
  }

  public getDurableItemsAvailableToLoan(): Observable<CatalogRef[]> {
    return this.get('getDurableItemsAvailableToLoan');
  }

  public getDurableItemsByLoanId(loanId: string): Observable<DurableItemsOnLoan[]> {
    return this.get(`getDurableItemsByLoanId?id=` + loanId);
  }

  public getEquipmentCustomers(): Observable<OrganizationRef[]> {
    return this.get('getEquipmentCustomers');
  }

  public getEquipmentItemsByLoanId(loanId: string): Observable<MedicalEquipmentItemsOnLoan[]> {
    return this.get(`getEquipmentItemsByLoanId?id=` + loanId);
  }

  public getEquipmentItemsWithNoLoanId(customerId: string): Observable<Asset[]> {
    return this.get(`getEquipmentItemsWithNoLoanId?id=` + customerId);
  }

  public getEquipmentRecordById(equipmentId: string): Observable<Asset> {
    return this.get(`getMEAssetRecordById?id=` + equipmentId);
  }

  public getFacilitiesBySiteUid(siteUid: string): Observable<Array<FacilitySummary>> {
    return this.get(`getFacilitiesBySiteUid?rpsuid=` + siteUid);
  }

  public getFloorsByFacilityId(facilityId: string): Observable<Array<Floor>> {
    return this.get(`getFloorsByFacilityId?facilityId=` + facilityId);
  }

  public getItemById(id: string): Observable<Item> {
    return this.get(`getItemById?id=${id}`);
  }

  public getMaxAttachmentSize() {
    return this.get('getMaxAttachmentSize');
  }

  public getMaxUploadSize() {
    return this.get('getMaxUploadSize');
  }

  public getMEAssetContactByBusinessContactId(businessContactId: string): Observable<AssetBusinessContact> {
    return this.get(`getMEAssetContactByBusinessContactId?businessContactId=${businessContactId}`);
  }

  public getMEAssetContactByContactId(contactId: string): Observable<AssetBusinessContact> {
    return this.get(`getMEAssetContactByContactId?contactId=${contactId}`);
  }

  public getMEAssetCostSummaryByAssetId(assetId: string): Observable<AssetCostSummary> {
    return this.get(`getMEAssetCostSummaryByAssetId?assetId=${assetId}`);
  }

  public getCommodityRefsByCommodityTypeAndService(commodityType: string): Observable<Array<CommodityCodeRef>> {
    return this.get(`getCommodityRefsByCommodityTypeAndService?commodityType=${commodityType}`);
  }

  public getFundCodeRefsByService(): Observable<Array<FundCodeRef>> {
    return this.get('getFundCodeRefsByService');
  }

  public getManufacturersBySiteAndAgency(): Observable<Array<ManufacturerRef>> {
    return this.get('getManufacturersBySiteAndAgency');
  }

  public getMEAssetRecordById(id: string): Observable<Asset> {
    return this.get(`getMEAssetRecordById?id=${id}`);
  }

  public getMEBusinessContactRefs(isActive: boolean): Observable<BusinessContactRef[]> {
    return this.get(`getMEBusinessContactRefs?isActive=${isActive}`);
  }

  public getMEConditions(): Observable<Array<MEConditionEntry>> {
    return this.get(`getMEConditions`);
  }

  public getMEEquipmentTypes(): Observable<Array<MEEquipmentType>> {
    return this.get(`getMEEquipmentTypes`);
  }

  public getMedicalEquipmentAssetLoanRecordById(loanId: string): Observable<MedicalEquipmentAssetLoan> {
    return this.get(`getMedicalEquipmentAssetLoanRecordById?id=` + loanId);
  }

  public getMedicalEquipmentLoanSearchResults(searchInput: SearchInput) {
    return this.post('getMedicalEquipmentLoanSearchResults', searchInput);
  }

  public getMedicalEquipmentLoanToContractTypes() {
    return this.get(`getMedicalEquipmentLoanToContractTypes`);
  }

  public getMedicalEquipmentLoanToIndividualStatuses() {
    return this.get(`getMedicalEquipmentLoanToIndividualStatuses`);
  }

  public getMedicalEquipmentLoanToMilitaryServices() {
    return this.get(`getMedicalEquipmentLoanToMilitaryServices`);
  }
  public getMedicalEquipmentLoanToTypes() {
    return this.get(`getMedicalEquipmentLoanToTypes`);
  }

  public getMedicalEquipmentByECN(ecn: string, customerId: string): Observable<Asset> {
    return this.get(`getMedicalEquipmentByECN?ecn=${ecn}&customerId=${customerId}`);
  }

  public getMESearchResults(searchInput: SearchInput) {
    return this.post('getMedicalEquipmentSearchResults', searchInput);
  }

  public getOrganizationRefsByCurrentUserScope(): Observable<Array<OrganizationRef>> {
    return this.get(`getOrganizationRefsByCurrentUserScope`);
  }

  public getChildOrganizationRefsById(id: string): Observable<Array<OrganizationRef>> {
    return this.get(`getChildOrganizationRefsById?id=${id}`);
  }

  public getOwnership(): Observable<Array<Ownership>> {
    return this.get(`getOwnership`);
  }

  public getSitesForOrganization(organizationId): Observable<Array<SiteRef>> {
    return this.get(`getSitesForOrganization?organizationId=` + organizationId);
  }

  public getSpacesByFloorId(floorId: string): Observable<Array<Room>> {
    return this.get(`getSpacesByFloorId?floorId=` + floorId);
  }

  public getSystemECNList(): Observable<Array<AssetRef>> {
    return this.get(`getSystemECNList`);
  }

  public getTransactionReasonsByCode(code: string): Observable<TransactionReasonRef[]> {
    return this.get(`getTransactionReasonsByCode?code=${code}`);
  }

  public getLossFormNumbers(): Observable<Array<string>> {
    return this.get(`getLossFormNumbers`);
  }

  public getLossReceivingAgencies(): Observable<Array<string>> {
    return this.get(`getReceivingAgencies`);
  }

  public getRoutingIdentifierCodes(): Observable<Array<string>> {
    // todo: remove hard coded values
    // return this.get(`getRoutingIdentifierCodes`);

    const routingIdentificationCodes = Array.of('RIC 01', 'RIC 02', 'RIC 03');
    return of(routingIdentificationCodes);
  }

  public getDodaacOrganizationNames(): Observable<Array<string>> {
    // todo: remove hard coded values
    // return this.get(`getDodaacOrganizationNames`);

    const dodaacOrganizationNames = Array.of('DODAAC Org 01', 'DODAAC Org 02', 'DODAAC Org 03');
    return of(dodaacOrganizationNames);
  }

  public removeAttachment(id, fileId) {
    return this.get('removeAttachment?id=' + id + '&fileId=' + fileId);
  }

  public removeEquipmentNote(equipmentId: string, note: Note) {
    return this.post(`removeEquipmentNote?id=${equipmentId}`, note);
  }

  public removeMedicalEquipmentAssetLoanNote(loanId: string, note: Note) {
    return this.post(`removeMedicalEquipmentAssetLoanNote?id=${loanId}`, note);
  }

  public renewDurableItemsOnLoan(loanId: string, durableItemRenewalInformation: DurableItemRenewalInformation): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`renewDurableItemsOnLoan?id=${loanId}`, durableItemRenewalInformation);
  }

  public returnDurableItemsFromLoan(loanId: string, durableItemsToReturnList: DurableItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`returnDurableItemsFromLoan?id=${loanId}`, durableItemsToReturnList);
  }

  public renewEquipmentItemsOnLoan(loanId: string, equipmentItemRenewalInformation: EquipmentItemRenewalInformation): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`renewEquipmentItemsOnLoan?id=${loanId}`, equipmentItemRenewalInformation);
  }

  public returnEquipmentItemsFromLoan(loanId: string, equipmentItemsToReturnList: MedicalEquipmentItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`returnEquipmentItemsFromLoan?id=${loanId}`, equipmentItemsToReturnList);
  }

  public saveAttachment(id, attachmentToSave: Attachment): Observable<Attachment> {
    return this.post('saveAttachment?id=' + id, attachmentToSave);
  }

  public saveEquipmentNote(equipmentId: string, noteId: Note): Observable<Asset> {
    return this.post(`saveEquipmentNote?id=${equipmentId}`, noteId);
  }

  public saveGeneralInformation(id: string, asset: Asset): Observable<Asset> {
    return this.post(`saveGeneralInformation?id=${id}`, asset);
  }

  public saveLocationInformation(id: string, locationInformation: AssetLocationInformation): Observable<Asset> {
    return this.post(`saveLocationInformation?id=${id}`, locationInformation);
  }

  public saveMedicalEquipmentTransfer(medicalEquipmentTransferRequest: MedicalEquipmentTransferRequest): Observable<Array<Asset>> {
    return this.post('saveMedicalEquipmentTransfer', medicalEquipmentTransferRequest);
  }

  public saveMedicalEquipmentLoss(medicalEquipmentLossRequest: MedicalEquipmentLossRequest): Observable<Array<Asset>> {
    return this.post('saveMedicalEquipmentLoss', medicalEquipmentLossRequest);
  }

  public saveMEAssetWarranty(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return this.post(`saveMEAssetWarranty?id=${id}`, acquisition);
  }

  public saveMedicalEquipmentAssetLoan(loan: MedicalEquipmentAssetLoan): Observable<MedicalEquipmentAssetLoan> {
    return this.post('saveMedicalEquipmentAssetLoan', loan);
  }

  public saveMedicalEquipmentAssetLoanNote(loanId: string, noteId: Note): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`saveMedicalEquipmentAssetLoanNote?id=${loanId}`, noteId);
  }

  public saveMedicalEquipmentLoanFromInformation(id: string, loan: MedicalEquipmentAssetLoan): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`saveMedicalEquipmentLoanFromInformation?id=${id}`, loan);
  }

  public saveMedicalEquipmentLoanToInformation(id: string, loan: MedicalEquipmentAssetLoan): Observable<MedicalEquipmentAssetLoan> {
    return this.post(`saveMedicalEquipmentLoanToInformation?id=${id}`, loan);
  }

  public saveOwnerCustodianInformation(id: string, asset: Asset): Observable<Asset> {
    return this.post(`saveOwnerCustodianInformation?id=${id}`, asset);
  }

  public getEquipmentSoftwareSearchResults(searchInput: SearchInput) {
    return this.post('getEquipmentSoftwareSearchResults', searchInput);
  }

  public getEquipmentSoftwareById(id: string): Observable<MedicalEquipmentSoftware> {
    return this.get(`getEquipmentSoftwareById?id=${id}`);
  }

  public getSoftwareCompanies(): Observable<SoftwareCompanyRef[]> {
    return this.get('getSoftwareCompanies');
  }

  public getOperatingSystems(): Observable<OperatingSystemRef[]> {
    return this.get('getOperatingSystems');
  }

  public getSoftwareTypes(): Observable<string[]> {
    return this.get('getSoftwareTypes');
  }

  public getSoftwareNomenclatures(): Observable<SoftwareNomenclatureRef[]> {
    return this.get('getSoftwareNomenclatures');
  }

  public getMediumTypes(): Observable<string[]> {
    return this.get('getMediumTypes');
  }

  public saveEquipmentSoftware(equipmentSoftware: MedicalEquipmentSoftware): Observable<MedicalEquipmentSoftware> {
    return this.post('saveEquipmentSoftware', equipmentSoftware);
  }

  public saveEquipmentSoftwareLicense(equipmentSoftware: MedicalEquipmentSoftware): Observable<MedicalEquipmentSoftware> {
    return this.post('saveEquipmentSoftwareLicense', equipmentSoftware);
  }

  public addEquipmentSoftwareNote(id: string, note: Note): Observable<MedicalEquipmentSoftware> {
    return this.post(`addEquipmentSoftwareNote?id=${id}`, note);
  }

  public saveEquipmentSoftwareNote(id: string, note: Note): Observable<MedicalEquipmentSoftware> {
    return this.post(`saveEquipmentSoftwareNote?id=${id}`, note);
  }

  public removeEquipmentSoftwareNote(id: string, note: Note): Observable<MedicalEquipmentSoftware> {
    return this.post(`removeEquipmentSoftwareNote?id=${id}`, note);
  }

  public getMedicalEquipmentSoftwareByAssetId(assetId: string): Observable<MedicalEquipmentSoftware[]> {
    return this.get(`getMedicalEquipmentSoftwareByAssetId?assetId=${assetId}`);
  }
}
