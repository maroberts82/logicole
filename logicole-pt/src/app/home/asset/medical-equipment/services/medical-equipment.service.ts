import {Injectable} from '@angular/core';
import {MedicalEquipmentSearchResults} from '../models/medical-equipment-search-results.model';
import {BehaviorSubject, Observable} from 'rxjs';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchInput} from '../../../../models/search-input.model';
import {MedicalEquipmentApiService} from './medical-equipment-api.service';
import {ElementMedicalEquipmentConstants} from '../constants/element-medical-equipment.constants';
import {Asset} from '../../asset-management/models/asset.model';
import {UtilService} from '../../../../services/util.service';
import {Note, OrganizationRef} from '@lc-app-models';
import {Item} from '../../../catalog/models/item.model';
import {MEEquipmentType} from '../models/me-equipment-type.model';
import {AssetAcquisitionInformation} from '../../asset-management/models/asset-acquisition-information.model';
import {tap} from 'rxjs/operators';
import {AssetLocationInformation} from '../../asset-management/models/asset-location-information.model';
import {TransactionReasonRef} from '../models/transaction-reason-ref.model';
import {RouteMedicalEquipmentConstants} from '../constants/route-medical-equipment.constants';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {MedicalEquipmentAssetLoanSearchResults} from '../models/medical-equipment-asset-loan-search-results.model';
import {MedicalEquipmentSoftware} from '../models/medical-equipment-software.model';
import {SoftwareCompanyRef} from '../models/software-company-ref.model';
import {OperatingSystemRef} from '../models/operating-system-ref.model';
import {MedicalEquipmentTransferRequest} from '../models/medical-equipment-transfer-request.model';
import {SoftwareNomenclatureRef} from '../models/software-nomenclature-ref.model';
import {MedicalEquipmentLossRequest} from '../models/medical-equipment-loss-request.model';
import {MedicalEquipmentAssetLoan} from '../models/medical-equipment-asset-loan.model';
import {MedicalEquipmentItemsOnLoan} from '../models/medical-equipment-items-on-loan.model';
import {EquipmentItemRenewalInformation} from '../models/equipment-item-renewal-information.model';
import {DurableItemsOnLoan} from '../models/durable-items-on-loan.model';
import {CatalogRef} from 'app/home/catalog/models/catalog-ref.model';
import {DurableItemRenewalInformation} from '../models/durable-item-renewal-information.model';
import {ItemRef} from '../../../catalog/models/item-ref.model';
import {MedicalEquipmentGainDTO} from '../models/medical-equipment-gain-dto.model';
import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {FundCodeRef} from '../../../finance/models/fund-code-ref.model';
import {AssetRef} from '../../asset-management/models/asset-ref.model';

@Injectable()
export class MedicalEquipmentService {
  public refreshDurableItemsOnLoanList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshEquipmentList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshEquipmentItemsOnLoanList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshMELoanList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshWarrantyStats$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshSoftwareList: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public additionalRenewalDaysDurable: number = 0;
  public additionalRenewalDaysEquipment: number = 0;
  public currentMELoanPosition: number = 0;
  public currentMEPosition: number = 0;

  public durableItemsOnLoan: Array<DurableItemsOnLoan> = [];
  public durableItemsAvailableToLoan: Array<CatalogRef> = [];
  public equipmentItems: Array<Asset> = [];
  public equipmentItemsOnLoan: Array<MedicalEquipmentItemsOnLoan> = [];
  public equipmentItemsNoLoan: Array<Asset> = [];
  public selectedEquipment: Asset = new Asset();
  public selectedEquipments: Asset[] = [];
  public selectedLoanFromCustomer: string;
  public selectedLoanToCustomer: string;
  public selectedLoanFromOrganization: string;
  public selectedLoanToOrganization: string;
  public selectedMELoan: MedicalEquipmentAssetLoan = new MedicalEquipmentAssetLoan();


  public editingAnyComponent: boolean = false;
  public editingAnySoftwareComponent: boolean = false;
  public isDurableItemAdding: boolean = false;
  public isEquipmentItemAdding: boolean = false;
  public isMedicalEquipmentLoanNew: boolean = false;

  public allMELoanSearchResults: Array<MedicalEquipmentAssetLoanSearchResults> = [];
  public allMESearchResults: Array<MedicalEquipmentSearchResults> = [];
  public displayedMELoanSearchResults: Array<MedicalEquipmentAssetLoanSearchResults> = [];
  public displayedMESearchResults: Array<MedicalEquipmentSearchResults> = [];
  public durableItemsListEdit: Array<DurableItemsOnLoan> = [];
  public equipmentItemsListEdit: Array<MedicalEquipmentItemsOnLoan> = [];
  public selectedSoftware: MedicalEquipmentSoftware = new MedicalEquipmentSoftware();
  public softwareSearchResults: Array<MedicalEquipmentSoftware> = [];

  public createMEElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_CREATE;
  public createMELoanElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_CREATE;
  public editMEElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_EDIT_ME;
  public editMELoanElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_EDIT;
  public editMESoftware: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_EDIT;

  public INDIVIDUAL: string = 'individual';
  public EXTERNAL_ORG: string = 'external organization';
  public GFE: string = 'government-furnished equipment';
  public INTERNAL_ORG: string = 'internal organization';

  constructor(private navigationService: StateNavigationService,
              public medicalEquipmentApiService: MedicalEquipmentApiService,
              public utilService: UtilService) {
  }

  public addDurableItemsToLoan(loanId: string, durableItemsList: DurableItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return this.medicalEquipmentApiService.addDurableItemsToLoan(loanId, durableItemsList).pipe(
      tap(loan => this.selectedMELoan = loan),
      tap(() => this.refreshMELoanList$.next(true))
    );
  }

  public addEquipmentItemsToLoan(loanId: string, equipmentItemsList: MedicalEquipmentItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return this.medicalEquipmentApiService.addEquipmentItemsToLoan(loanId, equipmentItemsList).pipe(
      tap(loan => this.selectedMELoan = loan),
      tap(() => this.refreshMELoanList$.next(true))
    );
  }

  public checkIsOkToAddItems(): boolean {
    let isOkToAddItems: boolean = false;

    if (this.selectedMELoan.loanToInformation.loanToType.length > 0 &&
        (this.selectedMELoan.loanFromInformation.loanFromOrganizationRef && this.selectedMELoan.loanFromInformation.loanFromOrganizationRef.id.length > 0) &&
      (this.selectedMELoan.loanFromInformation.loanFromCustomerRef && this.selectedMELoan.loanFromInformation.loanFromCustomerRef.id.length > 0)) {
      isOkToAddItems = true;
    } else {
      isOkToAddItems = false;
    }

    return isOkToAddItems;
  }

  public currentMEChanged(selectedPos: number) {
    this.currentMEPosition = selectedPos;
  }

  public getCommodityRefsByCommodityTypeAndService(commodityType: string): Observable<Array<CommodityCodeRef>> {
    return this.medicalEquipmentApiService.getCommodityRefsByCommodityTypeAndService(commodityType);
  }

  public getFundCodeRefsByService(): Observable<Array<FundCodeRef>> {
    return this.medicalEquipmentApiService.getFundCodeRefsByService();
  }

  public getManufacturersBySiteAndAgency(): Observable<Array<ManufacturerRef>> {
    return this.medicalEquipmentApiService.getManufacturersBySiteAndAgency();
  }

  public getMEAssetRecordById(id: string): Observable<Asset> {
    return this.medicalEquipmentApiService.getMEAssetRecordById(id);
  }

  public getMedicalEquipmentLoanSearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.medicalEquipmentApiService.getMedicalEquipmentLoanSearchResults(searchInput);
  }

  public getMESearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.medicalEquipmentApiService.getMESearchResults(searchInput);
  }

  public getSelectedDurableItemIdsToRenew(): string[] {
    return this.durableItemsOnLoan.filter(item => item['selected']).map(item => item.id);
  }

  public getSelectedDurableItemsToReturn(): DurableItemsOnLoan[] {
    return this.durableItemsOnLoan.filter(item => item['selected']).map(item => item);
  }

  public getSelectedEquipmentItemIdsToRenew(): string[] {
    return this.equipmentItemsOnLoan.filter(item => item['selected']).map(item => item.id);
  }

  public getSelectedEquipmentItemsToReturn(): MedicalEquipmentItemsOnLoan[] {
    return this.equipmentItemsOnLoan.filter(item => item['selected']).map(item => item);
  }

  public gotoMEDetails(meId: string) {
    const equipmentRecordParams: Array<any> = [];
    const equipmentRecordParam = {
      id: meId
    };
    equipmentRecordParams.push(equipmentRecordParam);
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS, {
      'id': equipmentRecordParams[0].id
    });
  }

  public findEquipmentItems(searchString: string): Observable<ItemRef[]> {
    return this.medicalEquipmentApiService.findEquipmentItems(searchString);
  }

  public gainMedicalEquipment(medicalEquipmentGainDTO: MedicalEquipmentGainDTO): Observable<Asset[]> {
    return this.medicalEquipmentApiService.gainMedicalEquipment(medicalEquipmentGainDTO);
  }

  public getDurableItemsAvailableToLoan(): Observable<CatalogRef[]> {
    return this.medicalEquipmentApiService.getDurableItemsAvailableToLoan();
  }

  public getDurableItemsByLoanId(loanId: string): Observable<DurableItemsOnLoan[]> {
    return this.medicalEquipmentApiService.getDurableItemsByLoanId(loanId);
  }

  public getEquipmentCustomers(): Observable<OrganizationRef[]> {
    return this.medicalEquipmentApiService.getEquipmentCustomers();
  }

  public getEquipmentItemsByLoanId(loanId: string): Observable<MedicalEquipmentItemsOnLoan[]> {
    return this.medicalEquipmentApiService.getEquipmentItemsByLoanId(loanId);
  }

  public getEquipmentItemsWithNoLoanId(customerId: string): Observable<Asset[]> {
    return this.medicalEquipmentApiService.getEquipmentItemsWithNoLoanId(customerId);
  }

  public getItemById(id: string): Observable<Item> {
    return this.medicalEquipmentApiService.getItemById(id);
  }

  public getMEEquipmentTypes(): Observable<Array<MEEquipmentType>> {
    return this.medicalEquipmentApiService.getMEEquipmentTypes();
  }

  public getMedicalEquipmentByECN(ecn: string, customerId: string): Observable<Asset> {
    return this.medicalEquipmentApiService.getMedicalEquipmentByECN(ecn, customerId);
  }

  public getOrganizationRefsByCurrentUserScope(): Observable<Array<OrganizationRef>> {
    return this.medicalEquipmentApiService.getOrganizationRefsByCurrentUserScope();
  }

  public getChildOrganizationRefsById(id: string): Observable<Array<OrganizationRef>> {
    return this.medicalEquipmentApiService.getChildOrganizationRefsById(id);
  }

  public getSystemECNList(): Observable<Array<AssetRef>> {
    return this.medicalEquipmentApiService.getSystemECNList();
  }

  public getTransactionReasonsByCode(code: string): Observable<TransactionReasonRef[]> {
    return this.medicalEquipmentApiService.getTransactionReasonsByCode(code);
  }

  public getLossFormNumbers(): Observable<Array<string>> {
    return this.medicalEquipmentApiService.getLossFormNumbers();
  }

  public getLossReceivingAgencies(): Observable<Array<string>> {
    return this.medicalEquipmentApiService.getLossReceivingAgencies();
  }

  public getRoutingIdentifierCodes(): Observable<Array<string>> {
    return this.medicalEquipmentApiService.getRoutingIdentifierCodes();
  }

  public getDodaacOrganizationNames(): Observable<Array<string>> {
    return this.medicalEquipmentApiService.getDodaacOrganizationNames();
  }

  public renewDurableItemsOnLoan(): Observable<MedicalEquipmentAssetLoan> {
    const durableItemsIdsToRenewList: Array<string> = this.getSelectedEquipmentItemIdsToRenew();
    const durableItemRenewalInformation: DurableItemRenewalInformation = new DurableItemRenewalInformation();

    durableItemRenewalInformation.additionalRenewalDays = this.additionalRenewalDaysDurable;
    durableItemRenewalInformation.durableItemsIdsToRenewList = durableItemsIdsToRenewList;

    return this.medicalEquipmentApiService.renewDurableItemsOnLoan(this.selectedMELoan.id, durableItemRenewalInformation).pipe(
      tap(loan => this.selectedMELoan = loan),
      tap(() => this.refreshMELoanList$.next(true))
    );
  }

  public returnDurableItemsFromLoan(loanId: string, durableItemsToReturnList: DurableItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return this.medicalEquipmentApiService.returnDurableItemsFromLoan(loanId, durableItemsToReturnList).pipe(
      tap(loan => this.selectedMELoan = loan),
      tap(() => this.refreshMELoanList$.next(true))
    );
  }

  public renewEquipmentItemsOnLoan(): Observable<MedicalEquipmentAssetLoan> {
    const equipmentItemsIdsToRenewList: Array<string> = this.getSelectedEquipmentItemIdsToRenew();
    const equipmentItemRenewalInformation: EquipmentItemRenewalInformation = new EquipmentItemRenewalInformation();

    equipmentItemRenewalInformation.additionalRenewalDays = this.additionalRenewalDaysEquipment;
    equipmentItemRenewalInformation.equipmentItemsIdsToRenewList = equipmentItemsIdsToRenewList;

    return this.medicalEquipmentApiService.renewEquipmentItemsOnLoan(this.selectedMELoan.id, equipmentItemRenewalInformation).pipe(
      tap(loan => this.selectedMELoan = loan),
      tap(() => this.refreshMELoanList$.next(true))
    );
  }

  public returnEquipmentItemsFromLoan(loanId: string, equipmentItemsToReturnList: MedicalEquipmentItemsOnLoan[]): Observable<MedicalEquipmentAssetLoan> {
    return this.medicalEquipmentApiService.returnEquipmentItemsFromLoan(loanId, equipmentItemsToReturnList).pipe(
      tap(loan => this.selectedMELoan = loan),
      tap(() => this.refreshMELoanList$.next(true))
    );
  }

  public saveGeneralInformation(id: string, asset: Asset) {
    return this.medicalEquipmentApiService.saveGeneralInformation(id, asset).pipe(
      tap(asset => this.selectedEquipment = asset),
      tap(() => this.refreshEquipmentList$.next(true))
    );
  }

  public saveMedicalEquipmentLoanFromInformation(id: string, loan: MedicalEquipmentAssetLoan) {
    return this.medicalEquipmentApiService.saveMedicalEquipmentLoanFromInformation(id, loan).pipe(
      tap(loan => this.selectedMELoan = loan),
      tap(() => this.refreshMELoanList$.next(true))
    );
  }

  public saveMedicalEquipmentLoanToInformation(id: string, loan: MedicalEquipmentAssetLoan) {
    return this.medicalEquipmentApiService.saveMedicalEquipmentLoanToInformation(id, loan).pipe(
      tap(loan => this.selectedMELoan = loan),
      tap(() => this.refreshMELoanList$.next(true))
    );
  }

  public saveLocationInformation(id: string, locationInformation: AssetLocationInformation): Observable<Asset> {
    return this.medicalEquipmentApiService.saveLocationInformation(id, locationInformation).pipe(
      tap(asset => this.selectedEquipment = asset),
      tap(() => this.refreshEquipmentList$.next(true))
    );
  }

  public saveMEAssetWarranty(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return this.medicalEquipmentApiService.saveMEAssetWarranty(id, acquisition).pipe(
      tap(asset => this.selectedEquipment = asset),
      tap(() => this.refreshWarrantyStats$.next(true))
    );
  }

  public saveMedicalEquipmentAssetLoan(loan: MedicalEquipmentAssetLoan): Observable<MedicalEquipmentAssetLoan> {
    return this.medicalEquipmentApiService.saveMedicalEquipmentAssetLoan(loan).pipe(
      tap(newLoan => this.selectedMELoan = newLoan),
      tap(() => this.refreshMELoanList$.next(true))
    );
  }

  public getEquipmentSoftwareSearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.medicalEquipmentApiService.getEquipmentSoftwareSearchResults(searchInput);
  }

  public getSoftwareCompanies(): Observable<SoftwareCompanyRef[]> {
    return this.medicalEquipmentApiService.getSoftwareCompanies();
  }

  public getEquipmentSoftwareById(id: string): Observable<MedicalEquipmentSoftware> {
    return this.medicalEquipmentApiService.getEquipmentSoftwareById(id);
  }

  public getOperatingSystems(): Observable<OperatingSystemRef[]> {
    return this.medicalEquipmentApiService.getOperatingSystems();
  }

  public getSoftwareTypes(): Observable<string[]> {
    return this.medicalEquipmentApiService.getSoftwareTypes();
  }

  public getSoftwareNomenclatures(): Observable<SoftwareNomenclatureRef[]> {
    return this.medicalEquipmentApiService.getSoftwareNomenclatures();
  }

  public getMediumTypes(): Observable<string[]> {
    return this.medicalEquipmentApiService.getMediumTypes();
  }

  public saveEquipmentSoftware(equipmentSoftware: MedicalEquipmentSoftware): Observable<MedicalEquipmentSoftware> {
    return this.medicalEquipmentApiService.saveEquipmentSoftware(equipmentSoftware);
  }

  public saveEquipmentSoftwareLicense(equipmentSoftware: MedicalEquipmentSoftware): Observable<MedicalEquipmentSoftware> {
    return this.medicalEquipmentApiService.saveEquipmentSoftwareLicense(equipmentSoftware);
  }

  public setSelectedEquipmentSoftware(equipmentSoftware: MedicalEquipmentSoftware) {
    equipmentSoftware.ownedByNodeRef = new OrganizationRef(equipmentSoftware.ownedByNodeRef);
    this.selectedSoftware = equipmentSoftware;
  }

  public addEquipmentSoftwareNote(id: string, note: Note): Observable<MedicalEquipmentSoftware> {
    return this.medicalEquipmentApiService.addEquipmentSoftwareNote(id, note);
  }

  public saveEquipmentSoftwareNote(id: string, note: Note): Observable<MedicalEquipmentSoftware> {
    return this.medicalEquipmentApiService.saveEquipmentSoftwareNote(id, note);
  }

  public removeEquipmentSoftwareNote(id: string, note: Note): Observable<MedicalEquipmentSoftware> {
    return this.medicalEquipmentApiService.removeEquipmentSoftwareNote(id, note);
  }

  public saveMedicalEquipmentTransfer(medicalEquipmentTransferRequest: MedicalEquipmentTransferRequest): Observable<Array<Asset>> {
    return this.medicalEquipmentApiService.saveMedicalEquipmentTransfer(medicalEquipmentTransferRequest);
  }

  public saveMedicalEquipmentLoss(medicalEquipmentLossRequest: MedicalEquipmentLossRequest): Observable<Array<Asset>> {
    return this.medicalEquipmentApiService.saveMedicalEquipmentLoss(medicalEquipmentLossRequest);
  }

  public getMedicalEquipmentSoftwareByAssetId(assetId: string): Observable<MedicalEquipmentSoftware[]> {
    return this.medicalEquipmentApiService.getMedicalEquipmentSoftwareByAssetId(assetId);
  }
}
