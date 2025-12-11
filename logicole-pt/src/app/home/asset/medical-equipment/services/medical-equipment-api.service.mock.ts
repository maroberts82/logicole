import {Attachment, Note, OrganizationRef} from '@lc-app-models';
import {Observable, of} from 'rxjs';
import {Asset} from '../../asset-management/models/asset.model';
import {AccountingStatus} from '../models/accounting-status.model';
import {Ownership} from '../models/ownership.model';
import {MEEquipmentType} from '../models/me-equipment-type.model';
import {MEConditionEntry} from '../models/me-condition-entry.model';
import {AssetBusinessContact} from '../../asset-management/models/asset-business-contact.model';
import {AssetCostSummary} from '../../asset-management/models/asset-cost-summary.model';
import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {AssetAcquisitionInformation} from '../../asset-management/models/asset-acquisition-information.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {Room} from '../../../real-property/space/models/space.model';
import {Floor} from '../../../real-property/space/models/floor.model';
import {AssetLocationInformation} from '../../asset-management/models/asset-location-information.model';
import {TransactionReasonRef} from '../models/transaction-reason-ref.model';
import {SearchInput} from '../../../../models/search-input.model';
import {Item} from '../../../catalog/models/item.model';
import {ItemSummary} from '../../../catalog/item-management/models/item-summary.model';
import {MedicalEquipmentTransferRequest} from '../models/medical-equipment-transfer-request.model';
import {MedicalEquipmentAssetLoan} from '../models/medical-equipment-asset-loan.model';
import {EquipmentItemRenewalInformation} from '../models/equipment-item-renewal-information.model';
import {MedicalEquipmentItemsOnLoan} from '../models/medical-equipment-items-on-loan.model';
import {DurableItemsOnLoan} from '../models/durable-items-on-loan.model';
import {CatalogRef} from 'app/home/catalog/models/catalog-ref.model';
import {DurableItemRenewalInformation} from '../models/durable-item-renewal-information.model';
import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {FundCodeRef} from '../../../finance/models/fund-code-ref.model';
import {AssetRef} from '../../asset-management/models/asset-ref.model';

export class MedicalEquipmentApiServiceMock {

  constructor() {
  }

  public addDurableItemsToLoan(loanId: string, note: Note): Observable<DurableItemsOnLoan> {
    return of(new DurableItemsOnLoan());
  }

  public addEquipmentItemsToLoan(loanId: string, note: Note): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public addEquipmentNote(eqguipmentId: string, note: Note): Observable<Asset> {
    return of(new Asset());
  }

  public addMedicalEquipmentAssetLoanNote(loanId: string, note: Note): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public findEquipmentItems(searchString: string): Observable<ItemSummary[]> {
    return of([new ItemSummary()]);
  }

  public gainMedicalEquipment(transactionId: string, asset: Asset): Observable<Asset> {
    return of(new Asset());
  }

  public getAccountingStatus(): Observable<AccountingStatus> {
    return of();
  }

  public getDocumentTypes(): Observable<string[]> {
    return of([]);
  }

  public getDurableItemsAvailableToLoan(loanId: string): Observable<CatalogRef[]> {
    return of([new CatalogRef()]);
  }

  public getDurableItemsByLoanId(loanId: string): Observable<DurableItemsOnLoan[]> {
    return of([new DurableItemsOnLoan()]);
  }

  public getEquipmentCustomers(): Observable<OrganizationRef[]> {
    return of([new OrganizationRef()]);
  }

  public getEquipmentItemsByLoanId(loanId: string): Observable<MedicalEquipmentItemsOnLoan[]> {
    return of([new MedicalEquipmentItemsOnLoan()]);
  }

  public getEquipmentItemsWithNoLoanId(customerId: string): Observable<Asset> {
    return of(new Asset());
  }

  public getEquipmentRecordById(equipmentId: string): Observable<Asset> {
    return of(new Asset());
  }

  public getFacilitiesBySiteUid(): Observable<Array<FacilitySummary>> {
    return of([new FacilitySummary()]);
  }

  public getFloorsByFacilityId(facilityId: string): Observable<Array<Floor>> {
    return of([new Floor()]);
  }

  public getItemById(id: string): Observable<Item> {
    return of(new Item());
  }

  public getMaxAttachmentSize() {
    return of(1);
  }

  public getMaxUploadSize() {
    return of(1);
  }

  public getMEAssetContactByBusinessContactId(businessContactId: string): Observable<AssetBusinessContact> {
    return of(new AssetBusinessContact());
  }

  public getMEAssetContactByContactId(contactId: string): Observable<AssetBusinessContact> {
    return of(new AssetBusinessContact());
  }

  public getMEAssetCostSummaryByAssetId(assetId: string): Observable<AssetCostSummary> {
    return of(new AssetCostSummary());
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

  public getMEAssetRecordById(id: string): Observable<Asset> {
    return of(new Asset());
  }

  public getMEAssetRecordsByIds(ids: Array<string>): Observable<Array<Asset>> {
    return of(Array.of(new Asset()));
  }

  public getMEBusinessContactRefs(isActive: boolean): Observable<BusinessContactRef[]> {
    return of([new BusinessContactRef()]);
  }

  public getMEConditions(): Observable<MEConditionEntry> {
    return of();
  }

  public getMEEquipmentTypes(): Observable<MEEquipmentType> {
    return of();
  }

  public getMELoanRecordById(loanId: string): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public getMedicalEquipmentAssetLoanRecordById(loanId: string): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public getMedicalEquipmentLoanSearchResults(searchInput: SearchInput) {
    return of();
  }

  public getMedicalEquipmentLoanToContractTypes() {
    return of();
  }

  public getMedicalEquipmentLoanToIndividualStatuses() {
    return of();
  }

  public getMedicalEquipmentLoanToMilitaryServices() {
    return of();
  }

  public getMedicalEquipmentLoanToTypes() {
    return of();
  }

  public getMESearchResults(searchInput: SearchInput) {
    return of();
  }

  public getOrganizationRefsByCurrentUserScope(): Observable<Array<OrganizationRef>> {
    return of([]);
  }

  public getChildOrganizationRefsById(id: string): Observable<Array<OrganizationRef>> {
    return of([]);
  }

  public getOwnership(): Observable<Ownership> {
    return of();
  }

  public getSitesForOrganization(organizationId): Observable<Array<SiteRef>> {
    return of([new SiteRef()]);
  }

  public getSiteRefsForInstallation(installationId: string): Observable<Array<SiteRef>> {
    return of([new SiteRef()]);
  }

  public getSpacesByFloorId(floorId: string): Observable<Array<Room>> {
    return of([new Room()]);
  }

  public getSystemECNList(): Observable<Array<AssetRef>> {
    return of([]);
  }

  public getTransactionReasonsByCode(code: string): Observable<TransactionReasonRef[]> {
    return of([new TransactionReasonRef()]);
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

  public removeAttachment(id, fileId) {
    return of();
  }

  public removeEquipmentNote(equipmentId: string, note: Note) {
    return of();
  }

  public removeMedicalEquipmentAssetLoanNote(loanId: string, note: Note) {
    return of();
  }

  public renewDurableItemsOnLoan(loanId: string, durableItemRenewalInformation: DurableItemRenewalInformation): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public returnDurableItemsFromLoan(loanId: string, durableItemsToReturnList: DurableItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public renewEquipmentItemsOnLoan(loanId: string, equipmentItemRenewalInformation: EquipmentItemRenewalInformation): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public returnEquipmentItemsFromLoan(loanId: string, equipmentItemsToReturnList: MedicalEquipmentItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public saveAttachment(id, attachmentToSave: Attachment): Observable<Attachment> {
    return of(new Attachment());
  }

  public saveEquipmentNote(equipmentId: string, noteId: Note): Observable<Asset> {
    return of();
  }

  public saveGeneralInformation(id: string, asset: Asset): Observable<Asset> {
    return of(new Asset());
  }

  public saveLocationInformation(id: string, locationInformation: AssetLocationInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveMedicalEquipmentLoanFromInformation(d: string, loan: MedicalEquipmentAssetLoan): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public saveMedicalEquipmentLoanToInformation(d: string, loan: MedicalEquipmentAssetLoan): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }

  public saveMedicalEquipmentTransfer(medicalEquipmentTransferRequest: MedicalEquipmentTransferRequest): Observable<Array<Asset>> {
    return of([]);
  }

  public saveMEAssetWarranty(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveMedicalEquipmentAssetLoan(loan: MedicalEquipmentAssetLoan): Observable<MedicalEquipmentAssetLoan> {
    return of(new MedicalEquipmentAssetLoan());
  }


  public saveMedicalEquipmentAssetLoanNote(loanId: string, noteId: Note): Observable<MedicalEquipmentAssetLoan> {
    return of();
  }

  public saveOwnerCustodianInformation(id: string, asset: Asset): Observable<Asset> {
    return of(new Asset());
  }
}
