import {Injectable} from '@angular/core';
import {EquipmentRequest} from '../models/equipment-request.model';
import {SuggestedSourceItem} from '../models/suggested-source-item.model';
import {EquipmentRequirement} from '../models/equipment-requirement.model';
import {ExtraItem} from '../models/extra-item.model';
import {ReplacementItem} from '../models/replacement-item.model';
import {TrainingItem} from '../models/training-item.model';
import {RequestApiService} from './request-api.service';
import {catchError, finalize, map, tap} from 'rxjs/operators';
import {CatalogItem} from '../models/catalog-item.model';
import {NotificationMessages} from '../constants/notification-messages';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {InstallRequirement} from '../models/install-requirement.model';
import {Literature} from '../models/literature.model';
import {Software} from '../models/software.model';
import {BehaviorSubject, forkJoin, Observable, of} from 'rxjs';
import {EquipRequestDashboardInfo} from '../../../dashboard/models/equip-request-dashboard-info';
import {WorkflowLevelStatus} from '../constants/workflow-level-status';
import {ReviewStatus} from '../constants/review-status';
import {Review} from '../models/review.model';
import {WorkflowSmeReviewSummary} from '../models/workflow-sme-review-summary.model';
import {WorkflowLevelProcessing} from '../models/workflow-level-processing.model';
import {WorkflowProcessing} from '../models/workflow-processing.model';
import {WorkflowDefinition} from '../models/workflow-definition.model';
import {PermissionService} from '../../../../services/permission.service';
import {Attachment, Comment, OrganizationRef} from '@lc-app-models';
import {RequestCompletionOptions} from '../models/request-completion-options.model';
import {DmlesDateTimePipe} from '../../../../pipes/dmles-date-time.pipe';
import {OrganizationService} from '../../../organization/services/organization.service';
import {NgForm} from '@angular/forms';
import {RequestSection} from '../constants/request-section';
import {RequestedEquipment} from '../models/requested-equipment.model';
import {Nomenclature} from '../../../asset/classification/nomenclature/models/nomenclature.model';
import {AcquisitionInformation} from '../models/acquisition-information.model';
import {EquipmentRequestPrioritization} from '../../equipment-request-prioritization/models/equipment-request-prioritization.model';

@Injectable()
export class RequestService {
  public activeFilter: string = '';
  public request: EquipmentRequest;
  public requestNomenclature: Nomenclature;
  public requestCopy: EquipmentRequest = new EquipmentRequest();
  public isRequestBeingEdited: boolean = false;
  public totalNotIncludedTrainingRegistrationCost: number = 0;
  public totalTransportationCost: number = 0;
  public isFacilitiesCompleted: boolean;
  public isMaintenanceFormCompleted: boolean;
  public isSafetyCompleted: boolean;
  public isTechnologiesComplete: boolean;
  public isAcquisitionCompleted: boolean;
  public isThereAPrimarySource: boolean;
  public isSuggestedSourceFormCompleted: boolean;
  public isCompAccSuppliesFormCompleted: boolean = true;
  public isRequestFormCompleted: boolean;
  public isTrainingFormCompleted: boolean = true;
  public isCustomerFormCompleted: boolean;
  public isEquipmentFormCompleted: boolean;
  public missingRequiredEntryMsg: string;
  private isSoftwareFormCompleted: boolean = true;

  private DOD_ID: string = '58d0581bdf121dce611b71c9';
  private SITE_NODE_TYPE_ID: string = '58efd83044c0a5e103d6f53f';
  public progressBarElementWidth: any;
  public reviewSelected: Review = null;
  public requestCompletionOptions: RequestCompletionOptions;
  public levelCriteriaMet: boolean;
  public levelCriteriaMessage: string;
  public commentToBeAdded: string = '';
  public comment: string = '';
  public requestIsAtUsersLevel: boolean;
  public equipReqStats: EquipRequestDashboardInfo;
  public selected1691RecordId: string;
  public localPriority: string = '';
  public isLocalPriorityValid: boolean = false;

  public refreshing: boolean;
  public processing: boolean;

  public workflowProcessing: WorkflowProcessing;
  public workflowDefinition: WorkflowDefinition;

  public workflowSmeReviewSummaries: Array<WorkflowSmeReviewSummary> = [];

  public hasCreateEquipRequests: boolean;
  public hasActionRequired: boolean;
  public hasUpdateEquipRequests: boolean;
  public hasManageEquipRequests: boolean;
  public hasFacilitiesPermission: boolean;
  public hasMaintenancePermission: boolean;
  public hasSafetyPermission: boolean;
  public hasTechnologyPermission: boolean;
  public hasAcquisitionPermission: boolean;
  public hasViewAcquisitionTabPermission: boolean;
  public hasSmeEquipRequests: boolean;
  public hasReviewPermission: boolean;
  public hasReviewActionPermission: boolean;
  public hasReviewUserSelectPermission: boolean;
  public hasReadEquipRequests: boolean;
  public hasViewAgencyRequests: boolean;
  public documentTypes: string[] = [];
  public maxFileSize: number = 0;

  public requestInformationForm: NgForm;
  public requirementForm: NgForm;
  public equipmentProductsForm: NgForm;
  public equipmentRequirementsForm: NgForm;
  public replacedItemsForm: NgForm;
  public miscForm: NgForm;
  public suggestedSourceForm: NgForm;
  public customerInfoForm: NgForm;
  public supplementaryItemsForm: NgForm;
  public safetyForm: NgForm;
  public techForm: NgForm;

  public refreshRequestData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshDeviceList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public checkAttachments$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public buildRequest$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor(private dateTimePipe: DmlesDateTimePipe,
              private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private requestApiService: RequestApiService,
              private organizationService: OrganizationService,
              private utilService: UtilService) {
  }

  // TODO: Add call to get actual data from BT
  public getEquipRequestDashboardStats(): Observable<any> {
//    this.equipReqStats = new EquipRequestDashboardInfo();
    return this.requestApiService.getEquipRequestDashboardInfo().pipe(
      map((response: EquipRequestDashboardInfo) => {
        this.equipReqStats = response;
      })
    );
  }

  public startNewEquipmentRequest(): void {
    this.request = new EquipmentRequest();
    this.addSuggestedSource();
    this.clearWorkflow();
    this.requestApiService.getNewRequest().subscribe((data) => {
      this.request.id = data.id;
      this.request.requestInformation.submitter = data.requestInformation.submitter;
    });
  }

  public addSuggestedSource(source?: SuggestedSourceItem): void {
    if (this.request.requestInformation.suggestedSources.length === 0) {
      const suggSourceItem = new SuggestedSourceItem();
      suggSourceItem.primarySource = true;
      if (source) {
        suggSourceItem.sourceName = source.sourceName;
      }
      this.request.requestInformation.suggestedSources.push(suggSourceItem);
    } else {
      if (this.request.requestInformation.suggestedSources.length === 1) {
        const blankSource = new SuggestedSourceItem();
        blankSource.primarySource = true;
        if (Object.is(this.request.requestInformation.suggestedSources[0], blankSource)) {
          this.removeSuggestedSource(this.request.requestInformation.suggestedSources[0]);
        }
      }
      this.request.requestInformation.suggestedSources.push(new SuggestedSourceItem(source));
    }

    this.verifyAPrimarySourceBeenSet();
    this.verifySuggestedSourceForm();
  }

  public removeSuggestedSource(sourceToRemove: SuggestedSourceItem): void {
    this.request.requestInformation.suggestedSources.splice(this.request.requestInformation.suggestedSources.indexOf(sourceToRemove), 1);
    if (this.request.requestInformation.suggestedSources.length > 0) {
      if (sourceToRemove.primarySource) {
        this.request.requestInformation.suggestedSources[0].primarySource = true;
      }
    }
    this.verifyAPrimarySourceBeenSet();
    this.verifySuggestedSourceForm();
  }

  public verifyAPrimarySourceBeenSet(): void {
    this.isThereAPrimarySource = false;
    this.request.requestInformation.suggestedSources.forEach((source: SuggestedSourceItem) => {
      if (source.primarySource) {
        this.isThereAPrimarySource = true;
        return;
      }
    });
  }

  public verifySuggestedSourceForm(): void {
    let complete = true;
    if (this.suggestedSourceForm) {
      complete = this.suggestedSourceForm.valid && this.isThereAPrimarySource;
      this.isSuggestedSourceFormCompleted = complete;
      this.calculateSuggestedSourceTransportationCost();
      return;
    }

    if (this.request.requestInformation.suggestedSources.length === 0) {
      complete = false;
    }
    this.request.requestInformation.suggestedSources.forEach((source: SuggestedSourceItem) => {
      if (source.creditCard == null ||
        this.utilService.isStringNullOrEmpty(source.sourceName) ||
        !this.isThereAPrimarySource) {
        complete = false;
        return;
      }
    });
    this.isSuggestedSourceFormCompleted = complete;

    this.calculateSuggestedSourceTransportationCost();
  }

  public calculateSuggestedSourceTransportationCost(): void {
    this.request.requestInformation.suggestedSources.forEach((source: SuggestedSourceItem) => {
      if (source.primarySource) {
        this.totalTransportationCost = source.estimatedTransportationCost;
      }
    });
    this.calculateTotalRequisitionCost();
  }

  public calculateTotalRequisitionCost(): void {
    this.request.totalRequisitionCost = this.request.requestInformation.totalIncludedTrainingCost +
      this.request.maintenanceInformation.totalIncludedInstallationCosts +
      this.request.maintenanceInformation.totalLiteratureCosts +
      this.request.requestInformation.totalCompAccSupplies +
      this.request.requestInformation.equipment.unitCost * this.request.requestInformation.quantityRequested;
    this.request.totalOtherCost = 0;
    if (!this.request.facilityInformation.includedCost) {
      this.request.totalOtherCost = this.request.facilityInformation.facilityModificationCost;
    } else {
      this.request.totalRequisitionCost = this.request.totalRequisitionCost + this.request.facilityInformation.facilityModificationCost;
    }
    this.request.totalOtherCost = this.request.totalOtherCost + this.request.maintenanceInformation.totalOtherInstallationCosts;
    this.request.totalOtherCost = this.request.totalOtherCost + this.request.requestInformation.totalTDYCost;
    this.request.totalOtherCost = this.request.totalOtherCost + this.totalNotIncludedTrainingRegistrationCost;
    this.request.totalOtherCost = this.request.totalOtherCost + this.totalTransportationCost;
  }

  public addEquipmentProduct(): void {
    const product = new RequestedEquipment();
    product.isPrimaryProduct = false;
    this.request.requestInformation.products.push(product);
    this.verifyEquipmentCriteria();
  }

  public removeEquipmentProduct(productToRemove: RequestedEquipment): void {
    this.request.requestInformation.products.splice(this.request.requestInformation.products.indexOf(productToRemove), 1);
    this.verifyEquipmentCriteria();
  }

  public addEquipmentRequirement(): void {
    const requirement = new EquipmentRequirement();
    this.request.requestInformation.equipmentRequirements.push(requirement);
  }

  public addExtraItem(type?) {
    const extraItem = new ExtraItem();
    if (type) {
      extraItem.type = type;
    }
    this.request.requestInformation.extraItems.push(extraItem);
    this.verifyCompAccSuppliesForm();
  }

  public verifyCompAccSuppliesForm() {
    let complete = true;
    this.request.requestInformation.extraItems.forEach(item => {
      if (this.utilService.isNullOrEmpty(item.type) ||
        this.utilService.isNullOrEmpty(item.itemDescription) ||
        item.quantity == null ||
        this.utilService.isNullOrEmpty(item.unitOfPurchase) ||
        item.unitCost == null) {
        complete = false;
        return;
      }
    });
    this.isCompAccSuppliesFormCompleted = complete;
    this.calculateTotalCompAccSupplies();
  }

  private calculateTotalCompAccSupplies() {
    this.request.requestInformation.totalCompAccSupplies = 0;
    this.request.requestInformation.extraItems.forEach(item => {
      this.request.requestInformation.totalCompAccSupplies = this.request.requestInformation.totalCompAccSupplies + (item.unitCost * item.quantity);
    });
    this.calculateTotalRequisitionCost();
  }

  public addItemBeingReplaced() {
    const replaceItem = new ReplacementItem();
    this.request.requestInformation.replacedItems.push(replaceItem);
    this.verifyRequestForm();
  }

  public verifyRequestForm() {
    let complete = true;

    // Edit mode
    if (this.requestInformationForm) {
      complete = this.requestInformationForm.valid;
      this.isRequestFormCompleted = complete;
      this.calculateTotalRequisitionCost();
      return;
    }

    if (this.utilService.isNullOrEmpty(this.request.requestInformation.requestTitle) ||
      this.utilService.isNullOrEmpty(this.request.requestInformation.criticalCode) ||
      this.utilService.isNullOrEmpty(this.request.requestInformation.missionImpact) ||
      this.utilService.isNullOrEmpty(this.request.requestInformation.requestType) ||
      this.utilService.isNullOrEmpty(this.request.requestInformation.requestReason) ||
      (this.request.requestInformation.requestedDeliveryDate !== null &&
        this.utilService.isNullOrEmpty(this.request.requestInformation.requestedDeliveryDateReason))) {
      complete = false;
    }
    this.isRequestFormCompleted = complete;
    this.calculateTotalRequisitionCost();
  }

  public addTraining(trainee?) {
    const trainingItem = new TrainingItem();
    if (trainee) {
      trainingItem.trainees = trainee;
    }
    this.request.requestInformation.training.push(trainingItem);
    this.calculateTotalTraining();
    this.verifyTrainingForm();
  }

  public calculateTotalTraining() {
    this.request.requestInformation.totalIncludedTrainingCost = 0;
    this.request.requestInformation.totalTDYCost = 0;
    this.totalNotIncludedTrainingRegistrationCost = 0;
    this.request.requestInformation.training.forEach(train => {
      if (train.includedCost) {
        this.request.requestInformation.totalIncludedTrainingCost = this.request.requestInformation.totalIncludedTrainingCost + train.registrationCost * train.people;
      } else {
        this.totalNotIncludedTrainingRegistrationCost = this.totalNotIncludedTrainingRegistrationCost + train.registrationCost * train.people;
      }
      this.request.requestInformation.totalTDYCost = this.request.requestInformation.totalTDYCost + (train.people * train.travelCost + train.people * train.perDiem * train.days);
    });
    this.calculateTotalRequisitionCost();
  }

  public verifyTrainingForm() {
    let complete = true;
    this.request.requestInformation.training.forEach(train => {
      if (this.utilService.isNullOrEmpty(train.trainees) ||
        train.people == null ||
        train.days == null ||
        this.utilService.isNullOrEmpty(train.location)) {
        complete = false;
        return;
      }
    });
    this.isTrainingFormCompleted = complete;
    this.calculateTotalTraining();
  }

  public verifyRequest() {
    this.verifyAPrimarySourceBeenSet();
    this.verifyCustomerForm();
    this.verifyTrainingForm();
    this.verifyRequestForm();
    this.verifyEquipmentCriteria();
    this.verifyCompAccSuppliesForm();
    this.verifySuggestedSourceForm();
    this.verifyMaintenanceForm();
    this.verifyAcquisitionComplete();
  }

  public verifyCustomerForm() {
    let complete = true;
    if (this.customerInfoForm) {
      complete = this.customerInfoForm.valid;
      this.isCustomerFormCompleted = complete;
      return;
    }
    if (this.request.requestInformation.submitter == null ||
      this.request.requestInformation.customer == null ||
      this.utilService.isNullOrEmpty(this.request.requestInformation.requestor.firstName) ||
      this.utilService.isNullOrEmpty(this.request.requestInformation.requestor.lastName) ||
      this.utilService.isNullOrEmpty(this.request.requestInformation.requestor.phoneNumber) ||
      this.utilService.isNullOrEmpty(this.request.requestInformation.requestor.email)) {
      complete = false;
    }
    this.isCustomerFormCompleted = complete;
  }

  public verifyEquipmentCriteria(requiresOtherSystems?: boolean): void {
    this.isEquipmentFormCompleted =
      this.verifyRequirement() &&
      this.verifyEquipmentProducts() &&
      this.verifyReplacedEquipment() &&
      this.areRequiredOtherSystemsValid(!this.utilService.isStringNullOrEmpty(this.request.requestInformation.equipment.otherSystemRequired) || requiresOtherSystems) &&
      this.areEquipmentAttachmentsValid();
    this.calculateTotalRequisitionCost();
  }

  private areRequiredOtherSystemsValid(isRequired: boolean): boolean {
    // Edit mode
    if (this.miscForm) {
      return this.miscForm.valid;
    }

    // Read-only mode
    if (isRequired){
      return !this.utilService.isStringNullOrEmpty(this.request.requestInformation.equipment.otherSystemRequired);
    } else {
      return true;
    }
  }

  public areEquipmentAttachmentsValid(): boolean {
    const attachmentFound = this.request.attachments.filter(attachment => attachment.section === RequestSection.EQUIPMENT_INFORMATION_QUOTES);
    return !this.utilService.isArrayNullOrEmpty(attachmentFound);
  }

  public verifyRequirement(): boolean {
    // Edit mode
    if (this.requirementForm) {
      return this.requirementForm.valid || !this.utilService.isNullOrEmpty(this.request.requestInformation.equipment.mecRef);
    }

    // Read-only mode
    let complete: boolean = true;
    if ((this.utilService.isStringNullOrEmpty(this.request.requestInformation.equipment.characteristics) &&
      this.utilService.isNullOrEmpty(this.request.requestInformation.equipment.mecRef))) {
      return false;
    }
    return complete;
  }

  public verifyEquipmentProducts(): boolean {
    // Edit mode
    if (this.equipmentProductsForm) {
      return this.equipmentProductsForm.valid;
    }

    // Read-only mode
    let complete = true;
    if (((this.utilService.isStringNullOrEmpty(this.request.requestInformation.equipment.description) &&
          this.utilService.isStringNullOrEmpty(this.request.requestInformation.equipment.catalogId)) ||
        this.utilService.isStringNullOrEmpty(this.request.requestInformation.equipment.manufacturer) ||
        this.utilService.isStringNullOrEmpty(this.request.requestInformation.equipment.nomenclature)) ||
      this.request.requestInformation.quantityRequested < 1 ||
      this.request.requestInformation.equipment.unitCost == null) {
      complete = false;
    }

    this.request.requestInformation.products.forEach(product => {
      if ((this.utilService.isStringNullOrEmpty(product.description) &&
        this.utilService.isStringNullOrEmpty(product.catalogId)) ||
        this.utilService.isStringNullOrEmpty(product.manufacturer) ||
        this.utilService.isStringNullOrEmpty(product.nomenclature) ||
        product.unitCost == null) {
        complete = false;
      }
    });
    return complete;
  }

  public verifyReplacedEquipment(): boolean {
    let complete: boolean = true;

    // Edit mode
    if (this.replacedItemsForm) {
      this.request.requestInformation.replacedItems.forEach(item => {
        if (this.utilService.isStringNullOrEmpty(item.ecn) ||
          this.utilService.isStringNullOrEmpty(item.name)) {
          complete = false;
        }
      });
      return this.replacedItemsForm.valid && complete;
    }

    // Read-only mode
    this.request.requestInformation.replacedItems.forEach(item => {
      if (this.utilService.isStringNullOrEmpty(item.ecn) ||
        this.utilService.isStringNullOrEmpty(item.name) ||
        this.utilService.isStringNullOrEmpty(item.disposal)) {
        complete = false;
      }
    });
    return complete;
  }

  public verifyMaintenanceForm(installationRequired?, provideMaintenance?, tmdeRequired?) {
    this.calculateTotalLiteratureCosts();
    this.calculateTotalInstallationCosts();
    let complete = true;

    if (!this.isTrainingFormCompleted) {
      complete = false;
    }

    if (provideMaintenance && !this.request.maintenanceInformation.maintenanceExplanation) {
      complete = false;
    }

    if (this.request.maintenanceInformation.acceptanceInspection == null ||
      (this.request.maintenanceInformation.acceptanceInspection &&
        !this.request.maintenanceInformation.maintProvidedByContract &&
        !this.request.maintenanceInformation.maintProvidedByGovtAgency &&
        !this.request.maintenanceInformation.maintProvidedByOrganization)) {
      complete = false;
    }

    if ((this.request.maintenanceInformation.maintProvidedByContract ||
      this.request.maintenanceInformation.maintProvidedByGovtAgency ||
      this.request.maintenanceInformation.maintProvidedByOrganization) &&
      this.request.maintenanceInformation.estimatedAnnualServiceCost == null) {
      complete = false;
    }

    if (tmdeRequired &&
      (this.utilService.isNullOrEmpty(this.request.maintenanceInformation.tmdeRequired))) {
      complete = false;
    }

    if (installationRequired &&
      (this.utilService.isNullOrEmpty(this.request.maintenanceInformation.installationRequired))) {
      complete = false;
    }

    this.request.maintenanceInformation.literature.forEach(lit => {
      if (this.utilService.isNullOrEmpty(lit.type) || !lit.cost || !lit.quantity) {
        complete = false;
        return;
      }
    });

    this.request.maintenanceInformation.installationRequirements.forEach(reg => {
      if (this.utilService.isNullOrEmpty(reg.description) || !reg.cost) {
        complete = false;
        return;
      }
    });

    this.isMaintenanceFormCompleted = complete;
  }

  private calculateTotalLiteratureCosts() {
    this.request.maintenanceInformation.totalLiteratureCosts = 0;
    this.request.maintenanceInformation.literature.forEach(lit => {
      this.request.maintenanceInformation.totalLiteratureCosts = this.request.maintenanceInformation.totalLiteratureCosts + lit.cost * lit.quantity;
    });
    this.calculateTotalRequisitionCost();
  }

  public calculateTotalInstallationCosts() {
    this.request.maintenanceInformation.totalIncludedInstallationCosts = 0;
    this.request.maintenanceInformation.totalOtherInstallationCosts = 0;
    this.request.maintenanceInformation.installationRequirements.forEach(installation => {
      if (installation.includedCost) {
        this.request.maintenanceInformation.totalIncludedInstallationCosts = this.request.maintenanceInformation.totalIncludedInstallationCosts + installation.cost;
      } else {
        this.request.maintenanceInformation.totalOtherInstallationCosts = this.request.maintenanceInformation.totalOtherInstallationCosts + installation.cost;
      }
    });
    this.calculateTotalRequisitionCost();
  }

  public addCatalogInfoToRequest(catalogItem, isPrimaryProduct: boolean, product: RequestedEquipment, isBuildRequest: boolean) {
    if (isPrimaryProduct) {
      this.request.catalogItem = new CatalogItem(catalogItem);
    } else {
      product.catalogShortItemDesc = catalogItem.shortItemDesc;
    }

    product.isFoundInCatalog = true;

    if (!isBuildRequest) {
      // Populate or overwrite existing field entries
      product.catalogId = catalogItem.itemId;
      product.manufacturer = catalogItem.manufacturerNm;
      product.model = catalogItem.eqpmtModelNum;
      product.nomenclature = catalogItem.deviceText;
      product.deviceCode = catalogItem.deviceCd;
    }

    if (isPrimaryProduct) {
      if (catalogItem.eiMaintReqrCd === 'Y') {
        this.request.maintenanceInformation.acceptanceInspection = true;
      } else if (catalogItem.eiMaintReqrCd === 'N') {
        this.request.maintenanceInformation.acceptanceInspection = false;
      }
    }

    this.verifyMaintenanceForm();

    if (isPrimaryProduct) {
      this.request.requestInformation.quantityRequested = catalogItem.quantity;
      if (!this.request.requestInformation.quantityRequested || this.request.requestInformation.quantityRequested === 0) {
        this.request.requestInformation.quantityRequested = 1;
      }
      this.calculateTotalRequisitionCost();
    }
  }

  public isRequestValid() {
    this.verifyRequest();
    this.missingRequiredEntryMsg = '';
    let isValid = false;
    if (!this.request.requestInformation.requestTitle) {
      this.missingRequiredEntryMsg = 'Missing \'Request Title\'.';
    } else if (!this.isRequestFormCompleted) {
      this.missingRequiredEntryMsg = 'Missing required \'Request Information\'.';
    } else if (!this.isCustomerFormCompleted) {
      this.missingRequiredEntryMsg = 'Missing required \'Customer Information\'.';
    } else if (!this.verifyReplacedEquipment()) {
      this.missingRequiredEntryMsg = 'Please identify the equipment that is being replaced in the \'Equipment Information\' section';
    } else if (!this.isEquipmentFormCompleted) {
      this.missingRequiredEntryMsg = 'Missing required \'Equipment Information\'.';
    } else if (!this.isCompAccSuppliesFormCompleted) {
      this.missingRequiredEntryMsg = 'Missing required \'Supplementary Item Information\'.';
    } else if (!this.isThereAPrimarySource) {
      this.missingRequiredEntryMsg = 'Please select one of your Sources of Supply as the \'Primary Source\'';
    } else if (!this.isSuggestedSourceFormCompleted) {
      this.missingRequiredEntryMsg = 'Missing required \'Suggested Source Information\'.';
    } else if (!this.isTrainingFormCompleted) {
      this.missingRequiredEntryMsg = 'Missing required \'Training Information\'.';
    } else if (!this.isAcquisitionCompleted) {
      this.missingRequiredEntryMsg = 'Missing required \'Acquisition Information\'.';
    } else {
      isValid = true;
    }
    return isValid;
  }

  public removeEquipmentRequirement(requirement) {
    this.request.requestInformation.equipmentRequirements.splice(this.request.requestInformation.equipmentRequirements.indexOf(requirement), 1);
    this.setSpecification();
  }

  public setSpecification() {
    this.request.facilityInformation.utilities.forEach(utility => {
      let text: string = '';
      if (utility.name === 'Structural') {
        this.request.requestInformation.equipmentRequirements.forEach(opt => {
          // All of these will show up under 'Structural' on the Facilities tab
          if (opt.category === 'Structural') {
            text = text + opt.requirement + ':' + opt.specification + ' ';
          }
        });
      } else if (utility.name === 'Electrical') {
        this.request.requestInformation.equipmentRequirements.forEach(opt => {
          // All of these will show up under 'Electrical' on the Facilities tab
          if (opt.category === 'Electrical') {
            text = text + opt.requirement + ':' + opt.specification + ' ';
          }
        });
      } else if (utility.name === 'Other') {
        this.request.requestInformation.equipmentRequirements.forEach(opt => {
          // All of these will show up under 'Other' on the Facilities tab
          if (opt.category === 'Other') {
            text = text + opt.requirement + ':' + opt.specification + ' ';
          }
        });
      } else {
        this.request.requestInformation.equipmentRequirements.forEach(opt => {
          if (utility.name === opt.requirement) {
            text = text + opt.specification;
            return;
          }
        });
      }
      utility.specifications = text;
    });
    this.request.technologyInformation.technologyRequirements.forEach(tech => {
      tech.specifications = '';
      this.request.requestInformation.equipmentRequirements.forEach(opt => {
        if (tech.name === opt.requirement) {
          tech.specifications = opt.specification;
          return;
        }
      });
    });
  }

  public removeExtraItem(itemToRemove) {
    this.request.requestInformation.extraItems.splice(this.request.requestInformation.extraItems.indexOf(itemToRemove), 1);
    this.verifyCompAccSuppliesForm();
  }

  public removeItemBeingReplaced(item) {
    this.request.requestInformation.replacedItems.splice(this.request.requestInformation.replacedItems.indexOf(item), 1);
    this.verifyEquipmentCriteria();
  }

  public removeTraining(trainingToRemove) {
    this.request.requestInformation.training.splice(this.request.requestInformation.training.indexOf(trainingToRemove), 1);
    this.verifyTrainingForm();
    this.calculateTotalTraining();
  }

  public saveUnsubmittedEquipmentRequest(): Observable<boolean> {
    if (this.request.requestInformation.requestTitle) {
      this.calculateTotalRequisitionCost();
      return this.requestApiService.saveUnsubmittedEquipmentRequest(this.request).pipe(
        map(request => {
          if (request) {
            this.request = request;
            this.refreshDeviceList$.next(true);
            this.refreshRequestData$.next(true);
            this.notificationService.successMsg(NotificationMessages.REQUEST_SAVE_SUCCESS);
            return true;
          } else {
            this.notificationService.errorMsg(ContentConstants.ERR_MSG);
            return false;
          }
        })
      );
    } else {
      this.notificationService.errorMsg('This request needs a \'Title\' before you can save.');
      return of(false);
    }
  }

  public saveRequestCustomerInfo(): Observable<boolean> {
    if (this.isCustomerFormCompleted) {
      return this.requestApiService.saveRequestCustomerInfo(this.request).pipe(
        map(request => {
          if (request) {
            this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
            this.refreshRequestData$.next(true);
            this.notificationService.successMsg(NotificationMessages.REQUEST_SAVE_SUCCESS);
            this.isRequestBeingEdited = false;
            return true;
          } else {
            this.notificationService.errorMsg(ContentConstants.ERR_MSG);
            return false;
          }
        })
      );
    } else {
      this.notificationService.errorMsg('Further customer information required');
    }
  }

  public saveRequestEquipmentInfo(): Observable<boolean> {
    return this.requestApiService.saveRequestEquipmentInfo(this.request).pipe(
      map(request => {
        if (request) {
          this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
          this.refreshRequestData$.next(true);
          this.notificationService.successMsg(NotificationMessages.REQUEST_SAVE_SUCCESS);
          this.isRequestBeingEdited = false;
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      })
    );
  }

  public saveRequestExtraItems(): Observable<boolean> {
    if (this.isCompAccSuppliesFormCompleted) {
      return this.requestApiService.saveRequestExtraItems(this.request).pipe(
        map(request => {
          if (request) {
            this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
            this.refreshRequestData$.next(true);
            this.notificationService.successMsg(NotificationMessages.REQUEST_SAVE_SUCCESS);
            this.isRequestBeingEdited = false;
            return true;
          } else {
            this.notificationService.errorMsg(ContentConstants.ERR_MSG);
            return false;
          }
        })
      );
    } else {
      this.notificationService.errorMsg('Further component information required');
    }
  }

  public saveRequestInfo(): Observable<boolean> {
    if (this.isRequestFormCompleted) {
      return this.requestApiService.saveRequestInfo(this.request).pipe(
        map(response => {
          if (response) {
            this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
            this.refreshRequestData$.next(true);
            this.notificationService.successMsg(NotificationMessages.REQUEST_SAVE_SUCCESS);
            this.isRequestBeingEdited = false;
            return true;
          } else {
            this.notificationService.errorMsg(ContentConstants.ERR_MSG);
            return false;
          }
        })
      );
    } else {
      this.notificationService.errorMsg('Further information is required');
    }
  }

  public saveAttachments(): void {
    if (this.request.id) {
      this.save().subscribe();
    }
  }

  public saveRequestSourceOfSupply() {
    return this.requestApiService.saveRequestSourceOfSupply(this.request).pipe(
      map(response => {
        if (response) {
          this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
          this.refreshRequestData$.next(true);
          this.notificationService.successMsg(NotificationMessages.REQUEST_SAVE_SUCCESS);
          this.isRequestBeingEdited = false;
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      })
    );
  }

  public saveRequestTraining(): Observable<boolean> {
    if (this.isTrainingFormCompleted) {
      return this.requestApiService.saveRequestTraining(this.request).pipe(
        map(request => {
          if (request) {
            this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
            this.refreshRequestData$.next(true);
            this.notificationService.successMsg(NotificationMessages.REQUEST_SAVE_SUCCESS);
            this.isRequestBeingEdited = false;
            return true;
          } else {
            this.notificationService.errorMsg(ContentConstants.ERR_MSG);
            return false;
          }
        })
      );
    } else {
      this.notificationService.errorMsg('Further training information required');
    }
  }

  public clearItemBeingReplaced() {
    this.request.requestInformation.replacedItems = [];
    this.verifyEquipmentCriteria();
  }

  public submit(): Observable<boolean> {
    this.calculateTotalRequisitionCost();
    return this.requestApiService.submitForProcessing(this.request).pipe(
      map(request => {
        this.request = request;
        this.refreshRequestData$.next(true);
        this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMIT_SUCCESS);
        return true;
      }),
      catchError(error => {
        this.processing = false;
        this.refreshRequestData$.next(true);
        return of(error.status === 470);
      })
    );
  }

  public saveNote(noteToEdit) {
    let found = false;
    this.request.notes.forEach(note => {
      if (note.noteId && note.noteId === noteToEdit.noteId) {
        note.dateModified = noteToEdit.dateModified;
        note.noteText = noteToEdit.noteText;
        found = true;
        return;
      }
    });
    if (!found) {
      this.request.notes.push(noteToEdit);
    }
    if (this.request.id) {
      return this.save();
    } else {
      return of(true);
    }
  }

  private save(): Observable<boolean> {
    this.calculateTotalRequisitionCost();
    return this.requestApiService.saveEquipmentRequest(this.request).pipe(
      map(request => {
        if (request) {
          this.request = request;
          this.refreshRequestData$.next(true);
          this.notificationService.successMsg(NotificationMessages.REQUEST_SAVE_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      })
    );
  }

  public removeNote(noteToBeDeleted) {
    const index = this.request.notes.findIndex(note => note.noteId === noteToBeDeleted.noteId);
    this.request.notes.splice(index, 1);
    if (this.request.id) {
      return this.save();
    } else {
      return of(true);
    }
  }

  public searchSiteEquipmentCatalog(searchString) {
    return this.requestApiService.searchSiteEquipmentCatalog(searchString);
  }

  public verifyECNS() {
    if (this.request.requestInformation.replacedItems.length > 0 &&
      this.request.requestInformation.replacedItems[0].name) {
      this.request.requestInformation.replacedItems.forEach(item => {
        item.name = '';
        item.acquisitionDate = null;
        item.lifeExpectancy = '';
        item.condition = '';
        item.disposal = '';
      });
      this.notificationService.errorMsg('The Customer changed. You need to verify the equipment you want to replace.');
    }
    this.verifyCustomerForm();
  }

  public refreshNer(): void {
    if (this.request.id) {
      this.refreshing = true;
      forkJoin([
        this.loadEquipmentRequest(this.request.id),
        this.loadWorkflowProcessing(this.workflowProcessing ? this.workflowProcessing.id : null),
        this.loadWorkflowDefinition(this.workflowDefinition ? this.workflowDefinition.id : null)]
      ).subscribe(() => {
        this.determineIfRequestIsAtUsersLevel();

        this.requestApiService.buildReviews(this.request.id)
          .subscribe(reviews => {
            const currentLevelId = this.workflowProcessing.currentLevelId;
            this.workflowProcessing.levels.find(level => level.levelId === currentLevelId).reviews = reviews;
            this.commentToBeAdded = '';
          });

        this.refreshing = false;
      });
    }
  }

  private loadEquipmentRequest(id: string): Observable<boolean> {
    if (!id) {
      return (of(false));
    }
    return this.requestApiService.getEquipmentRequest(id).pipe(
      map(request => {
        this.request = request;
        this.getWorkflowSmeReviewSummaryList(id);
        return !!this.request;
      })
    );
  }

  public getWorkflowSmeReviewSummaryList(id: string): void {
    this.requestApiService.getWorkflowSmeReviewSummaryList(id).subscribe(result => {
      this.workflowSmeReviewSummaries = result;
    });
  }

  public clearCatalogItem(isPrimaryProduct: boolean, product: RequestedEquipment) {
    if (isPrimaryProduct) {
      this.request.catalogItem = null;
    } else {
      product.catalogShortItemDesc = '';
    }

    product.manufacturer = '';
    product.nomenclature = '';
    product.deviceCode = '';
    product.model = '';
    product.catalogId = '';
    product.unitCost = null;
    product.isFoundInCatalog = false;
    this.verifyEquipmentCriteria();
  }

  public saveFacilities() {
    if (!this.request.workflowProcessingRef.id) {
      return this.save().subscribe();
    } else {
      this.calculateTotalRequisitionCost();
      return this.requestApiService.saveFacilities(this.request).subscribe(request => {
        if (request) {
          this.request.id = request.id;
          this.request.updatedBy = request.updatedBy;
          this.request.updatedDate = request.updatedDate;
          if (this.request.workflowProcessingRef.id) {
            this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
          }
          this.refreshRequestData$.next(true);
          this.notificationService.successMsg(NotificationMessages.REQUEST_FACILITIES_SAVE_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      });
    }
  }

  public saveMaintenance() {
    if (!this.request.workflowProcessingRef.id) {
      return this.save().subscribe();
    } else {
      this.calculateTotalRequisitionCost();
      return this.requestApiService.saveMaintenance(this.request).subscribe(request => {
        if (request) {
          this.request.id = request.id;
          this.request.updatedBy = request.updatedBy;
          this.request.updatedDate = request.updatedDate;
          if (this.request.workflowProcessingRef.id) {
            this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
          }
          this.refreshRequestData$.next(true);
          this.notificationService.successMsg(NotificationMessages.REQUEST_MAINTENANCE_SAVE_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      });
    }
  }

  public addInstallationRequirement() {
    const installReq = new InstallRequirement();
    this.request.maintenanceInformation.installationRequirements.push(installReq);
    this.calculateTotalInstallationCosts();
  }

  public removeInstallationRequirement(req) {
    this.request.maintenanceInformation.installationRequirements.splice(this.request.maintenanceInformation.installationRequirements.indexOf(req), 1);
    this.verifyMaintenanceForm();
  }

  public addLiterature() {
    const literature = new Literature();
    this.request.maintenanceInformation.literature.push(literature);
    this.calculateTotalLiteratureCosts();
  }

  public removeLiterature(literature) {
    this.request.maintenanceInformation.literature.splice(this.request.maintenanceInformation.literature.indexOf(literature), 1);
    this.calculateTotalLiteratureCosts();
  }

  public saveSafety() {
    if (!this.request.workflowProcessingRef.id) {
      return this.save().subscribe();
    } else {
      this.calculateTotalRequisitionCost();
      return this.requestApiService.saveSafety(this.request).subscribe(request => {
        if (request) {
          this.request.id = request.id;
          this.request.updatedBy = request.updatedBy;
          this.request.updatedDate = request.updatedDate;
          if (this.request.workflowProcessingRef.id) {
            this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
          }
          this.refreshRequestData$.next(true);
          this.notificationService.successMsg(NotificationMessages.REQUEST_SAFETY_SAVE_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      });
    }
  }

  public removeSoftware(softwareToRemove) {
    this.request.technologyInformation.software.splice(this.request.technologyInformation.software.indexOf(softwareToRemove), 1);
  }

  public saveTechnology() {
    if (!this.request.workflowProcessingRef.id) {
      return this.save().subscribe();
    } else {
      this.calculateTotalRequisitionCost();
      return this.requestApiService.saveTechnology(this.request).subscribe(request => {
        if (request) {
          this.request.id = request.id;
          this.request.updatedBy = request.updatedBy;
          this.request.updatedDate = request.updatedDate;
          if (this.request.workflowProcessingRef.id) {
            this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe();
          }
          this.refreshRequestData$.next(true);
          this.notificationService.successMsg(NotificationMessages.REQUEST_TECHNOLOGY_SAVE_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      });
    }
  }

  private verifySoftwareForm() {
    let complete = true;
    this.request.technologyInformation.software.forEach(soft => {
      if (this.utilService.isNullOrEmpty(soft.type) ||
        this.utilService.isNullOrEmpty(soft.title) ||
        this.utilService.isNullOrEmpty(soft.version)) {
        complete = false;
        return;
      }
    });
    this.isSoftwareFormCompleted = complete;
  }

  public addSoftware() {
    const software = new Software();
    this.request.technologyInformation.software.push(software);
  }

  public clearWorkflow(): void {
    this.workflowProcessing = null;
    this.workflowDefinition = null;
    this.clearRequestCompletionOptions();
    this.processing = false;
    this.determineIfRequestIsAtUsersLevel();
  }

  public doesReviewExist(reviewName: string): boolean {
    return this.workflowProcessing && !!this.workflowProcessing.levels[this.workflowProcessing.currentLevelId].reviews.find(review => review.elementName === reviewName);
  }

  public getRequestHasConsultants(nomenclatureCode: string, assetType: string, site: OrganizationRef): Observable<boolean> {
    return this.requestApiService.getRequestHasConsultants(nomenclatureCode, assetType, site);
  }

  public buildModalityDocumentationList(deviceCode: string): void {
    this.requestApiService.buildModalityDocumentationList(deviceCode)
      .subscribe((result: AcquisitionInformation) => {
        this.request.acquisitionInformation = new AcquisitionInformation(result);
        this.verifyAcquisitionComplete();
      });
  }

  public getReviewResultText(reviewName: string): string {
    let result = '';
    if (this.workflowProcessing) {
      this.workflowProcessing.levels[this.workflowProcessing.currentLevelId].reviews.forEach(review => {
        if (review.elementName === reviewName && review.reviewResult) {
          result = review.reviewResult.text;
          return result;
        }
      });
    }
    return result;
  }

  public getReviewStatus(reviewName: string): string {
    let status = '';
    if (this.workflowProcessing) {
      this.workflowProcessing.levels.forEach(level => {
        level.reviews.forEach(review => {
          if (review.elementName === reviewName) {
            status = review.reviewStatus;
            return status;
          }
        });
      });
    }
    return status;
  }

  public setSelectedReview(reviewName: string) {
    this.reviewSelected = null;
    if (this.workflowProcessing) {
      if (reviewName != null && reviewName !== '') {
        this.workflowProcessing.levels[this.workflowProcessing.currentLevelId].reviews.forEach(review => {
          if (review.elementName === reviewName) {
            this.reviewSelected = review;
            return;
          }
        });
      }
    }
  }

  public showRequestTabCompleteIcon(): boolean {
    return this.isRequestFormCompleted &&
      this.isCustomerFormCompleted &&
      this.isEquipmentFormCompleted &&
      this.verifyReplacedEquipment() &&
      this.isSuggestedSourceFormCompleted &&
      this.isCompAccSuppliesFormCompleted &&
      this.isThereAPrimarySource &&
      this.isTrainingFormCompleted &&
      this.isAcquisitionCompleted;
  }

  public readOnlyAttachmentsNotes(permElement?, hasPerm?: boolean, isConsultantMode?: boolean) {
    if (isConsultantMode) {
      permElement = ElementConstants.EQUIP_REQUESTS_CONSULTANT;
      return this.showReadOnly(permElement, hasPerm);
    } else {
      return this.showReadOnly(permElement, hasPerm) && !this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_MANAGE_CLOSED);
    }
  }

  public showReadOnly(permElement?, hasPerm?: boolean) {
    if (this.isWorkflowCompleted()) {
      return true;
    }

    if (!this.requestIsAtUsersLevel) {
      return true;
    }

    if (!this.workflowProcessing) {
      if (permElement === ElementConstants.EQUIP_REQUESTS_CONSULTANT && !hasPerm) {
        return true;
      }

      if (permElement == null && !this.hasCreateEquipRequests) {
        return true;
      }

      const org: OrganizationRef = this.request.requestInformation.submitter.nodeRef;

      if (org) {
        if (org.id === '') {
          return false;
        } else {
          if (org.id !== this.loginService.getCurrentUser().profile.currentNodeRef.id) {
            return true;
          }
        }
      }
    }

    if (this.workflowProcessing) {

      if (permElement && !hasPerm) {
        return true;
      }

      const currentLevel = this.workflowProcessing.currentLevelId;
      if (!permElement) {
        if (!this.workflowDefinition.levelDefinitions[currentLevel].rules.allowModify) {
          return true;
        }

        if (!this.hasUpdateEquipRequests && this.workflowProcessing.currentStatus === WorkflowLevelStatus.REWORK) {
          return true;
        }

        if (permElement === ElementConstants.EQUIP_REQUESTS_CONSULTANT) {
          if (!hasPerm && this.workflowProcessing.currentStatus === WorkflowLevelStatus.ACTIVE) {
            return true;
          }
        } else {
          if (!this.hasManageEquipRequests && this.workflowProcessing.currentStatus === WorkflowLevelStatus.ACTIVE) {
            return true;
          }
        }
      }
    }

    if (permElement && this.requestIsAtUsersLevel && hasPerm) {
      if (this.workflowProcessing && this.reviewSelected) {
        if (permElement === ElementConstants.EQUIP_REQUESTS_CONSULTANT) {
          if (!hasPerm && !this.performingReview(permElement)) {
            return true;
          }
        } else {
          // If it is not pending review then only the manager can edit the data
          if (!this.performingReview(permElement) && !this.hasManageEquipRequests) {
            return true;
          }
        }
        // If it is pending is the user assigned to the review?
        if (this.performingReview(permElement) && !this.isUserAssignedToReview(this.reviewSelected)) {
          return true;
        }
      }
    }

    return false;
  }

  private isWorkflowCompleted() {
    let returnVal: boolean = false;
    if (this.workflowProcessing && this.workflowProcessing.isCompleted) {
      returnVal = true;
    }
    return returnVal;
  }

  public determineIfRequestIsAtUsersLevel() {
    this.requestIsAtUsersLevel = this.isRequestAtUsersLevel();
  }

  public isRequestAtUsersLevel() {
    let returnVal = false;
    if (this.workflowProcessing && this.workflowDefinition) {

      const currentLevelId = this.workflowProcessing.currentLevelId;
      const currentLevelDef = this.workflowDefinition.levelDefinitions[currentLevelId];
      const dodId = this.DOD_ID;

      if (currentLevelDef.nodeTypeRef.id === this.loginService.getCurrentUser().profile.nodeTypeRef.id) {
        if ((currentLevelDef.name !== 'DOD' && this.loginService.getCurrentUser().profile.currentNodeRef.id !== dodId) ||
          (currentLevelDef.name === 'DOD' && this.loginService.getCurrentUser().profile.currentNodeRef.id === dodId)) {
          returnVal = true;
        }
      }
    } else if (this.workflowProcessing == null && this.loginService.getCurrentUser().profile.nodeTypeRef.id === this.SITE_NODE_TYPE_ID) {
      returnVal = true;
    }
    return returnVal;
  }

  public determineUserPermissions(): void {
    this.hasCreateEquipRequests = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_CREATE);
    this.hasUpdateEquipRequests = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_UPDATE);
    this.hasManageEquipRequests = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_MANAGE_ACTION);
    this.hasFacilitiesPermission = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_FACILITIES);
    this.hasMaintenancePermission = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_MAINTENANCE);
    this.hasSafetyPermission = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_SAFETY);
    this.hasTechnologyPermission = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_TECHNOLOGY);
    this.hasAcquisitionPermission = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_CONSULTANT);
    this.hasViewAcquisitionTabPermission = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_ACQUISITION_TAB_VIEW);
    this.hasSmeEquipRequests = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_SME);
    this.hasReviewPermission = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_REVIEW);
    this.hasReviewActionPermission = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_REVIEW_ACTION);
    this.hasReviewUserSelectPermission = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_REVIEW_USER_SELECT);
    this.hasReadEquipRequests = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_VIEW);
    this.hasViewAgencyRequests = this.permissionService.checkElements(ElementConstants.EQUIP_REQUESTS_AGENCY_VIEW);
  }

  public performingReview(reviewRole) {
    let awaitingReview: boolean = false;
    if (this.workflowProcessing) {
      this.workflowProcessing.levels[this.workflowProcessing.currentLevelId].reviews.forEach(review => {
        if (review.elementName === reviewRole) {
          if (review.reviewStatus === ReviewStatus.PENDING ||
            review.reviewStatus === ReviewStatus.HOLD ||
            review.reviewStatus === ReviewStatus.REWORK) {
            awaitingReview = true;
            return;
          }
        }
      });
    }
    return awaitingReview;
  }

  public isUserAssignedToReview(review) {
    if (review.selectedUserId === null || review.selectedUserId === '') {
      return true;
    } else {
      return review.selectedUserId === this.loginService.getCurrentUser().profile.id;
    }
  }

  public loadRequestCompletionOptions() {
    this.clearRequestCompletionOptions();
    return this.requestApiService.getRequestCompletionOptions(this.request.id).pipe(
      tap(options => {
        if (options) {
          this.requestCompletionOptions = options;
          this.levelCriteriaMet = this.requestCompletionOptions.completionOptions.indexOf('SUBMIT_FOR_HIGHER_APPROVAL') !== -1;
          this.levelCriteriaMessage = this.requestCompletionOptions.message;
        } else {
          this.notificationService.errorMsg('There was an error retrieving the request');
        }
      })
    );
  }

  private clearRequestCompletionOptions(): void {
    this.requestCompletionOptions = null;
    this.levelCriteriaMet = false;
    this.levelCriteriaMessage = '';
  }

  public addReviewCommentToOverall(comment) {
    this.addComment(comment);
  }

  public addComment(comment) {
    if (comment) {
      this.requestApiService.addProcessComment(this.request.id, comment).subscribe(workflowProcessing => {
        if (workflowProcessing) {
          this.workflowProcessing.comments = workflowProcessing.comments;
          this.commentToBeAdded = null;
          this.comment = null;
          if (comment) {
            this.notificationService.successMsg(NotificationMessages.REQUEST_REVIEW_COMMENT_ADDED);
          }
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
        }
      });
    }
  }

  public removeReviewComment(comment: Comment, review: Review) {
    this.requestApiService.removeReviewComment(this.request.id, review.reviewDisplayName, comment.id).subscribe(reviewResponse => {
      if (review) {
        this.setSelectedReview(review.elementName);
        review.comments = reviewResponse.comments;
        this.notificationService.successMsg(ContentConstants.COMMENT_SUCCESSFULL_DELETE);
      } else {
        this.notificationService.errorMsg(ContentConstants.ERR_MSG);
      }
    });
  }

  public submitDelete() {
    if (this.workflowProcessing) {
      return this.requestApiService.cancel(this.comment, this.request.id).pipe(
        map(_ => {
          this.refreshRequestData$.next(true);
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_CANCEL_SUCCESS);
          return true;
        })
      );
    } else {
      return this.requestApiService.delete(this.request.id).pipe(
        map(_ => {
          this.refreshRequestData$.next(true);
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_DELETE_SUCCESS);
          return true;
        })
      );
    }
  }

  public setReviewStatus(status, selectedUserId?): void {
    if (!this.processing) {
      if (this.reviewSelected && this.reviewSelected.selectedUserId && !selectedUserId) {
        selectedUserId = this.reviewSelected.selectedUserId;
      }

      this.processing = true;
      this.save().subscribe(_ => {
        this.requestApiService.submitReviewStatus(status, this.request.id, this.reviewSelected.reviewDisplayName, this.comment, selectedUserId)
          .pipe(finalize(() => {
            this.processing = false;
          }))
          .subscribe(review => {
            this.refreshRequestData$.next(true);
            this.processReviewStatusResponse(review);
          });
      }, () => {
        this.processing = false;
      });
    }
  }

  private processReviewStatusResponse(review: Review) {
    if (review) {
      const currentLevel = this.workflowProcessing.currentLevelId;
      // This finds the review that the change was made to and updates ONLY that. Not the entire request so no data is lost.
      for (let i = 0; i < this.workflowProcessing.levels[currentLevel].reviews.length; i++) {
        if (this.workflowProcessing.levels[currentLevel].reviews[i].reviewDisplayName === this.reviewSelected.reviewDisplayName) {
          // We do this because the BT returned the most updated list and we don't want to overwrite it.
          review.reviewUsers = this.workflowProcessing.levels[currentLevel].reviews[i].reviewUsers;
          this.workflowProcessing.levels[currentLevel].reviews[i] = review;
          break;
        }
      }
      this.setSelectedReview(this.reviewSelected.elementName);
      this.getWorkflowSmeReviewSummaryList(this.request.id);
      this.updateWorkflowHistory(this.workflowProcessing.id);
      this.comment = null;
      this.determineIfRequestIsAtUsersLevel();
      this.notificationService.successMsg(NotificationMessages.REQUEST_REVIEW_SUCCESS);
    } else {
      this.notificationService.errorMsg(ContentConstants.ERR_MSG);
    }
  }

  private updateWorkflowHistory(id: string) {
    this.requestApiService.getWorkflowProcessingById(id).subscribe(workflowProcessing => this.workflowProcessing.history = workflowProcessing.history);
  }

  public reviewsFinished(currentLevel) {
    let finished = true;
    this.workflowProcessing.levels[currentLevel].reviews.forEach(review => {
      if (review.reviewResult === null && review.reviewStatus !== ReviewStatus.SKIPPED) {
        if (review.elementName === ElementConstants.EQUIP_REQUESTS_CONSULTANT &&
          (this.utilService.isNullOrEmpty(this.requestNomenclature) ||
            this.utilService.isNullOrEmpty(this.requestNomenclature.modalityRef) ||
            this.utilService.isStringNullOrEmpty(this.requestNomenclature.modalityRef.id))) {
          // If review is Modality Consultant and there is no Modality associated to the NER, ignore the review
          return;
        }
        finished = false;
        return;
      }
    });
    return finished;
  }

  public getUsersWorkflowLevel() {
    let usersLevel: WorkflowLevelProcessing = null;
    for (let i = 0; i < this.workflowDefinition.levelDefinitions.length; i++) {
      if (this.loginService.getCurrentUser().profile.nodeTypeRef.id === this.workflowDefinition.levelDefinitions[i].nodeTypeRef.id) {
        usersLevel = this.workflowProcessing.levels[i];
        break;
      }
    }
    return usersLevel;
  }

  public submitResume(): Observable<boolean> {
    this.processing = true;
    return this.requestApiService.reactivate(this.request).pipe(
      map(request => {
        if (request) {
          this.processing = false;
          this.request = request;
          this.refreshRequestData$.next(true);
          this.refreshNer();
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_RESUME_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      })
    );
  }

  public sendReviewResume(review: Review): void {
    this.reviewSelected = review;
    this.setReviewStatus(ReviewStatus.PENDING);
  }

  public removeProcessComment(comment) {
    this.requestApiService.removeProcessComment(this.request.id, comment.id).subscribe(workflowProcessing => {
      if (workflowProcessing) {
        this.workflowProcessing.comments = workflowProcessing.comments;
        this.notificationService.successMsg(ContentConstants.COMMENT_SUCCESSFULL_DELETE);
      } else {
        this.notificationService.errorMsg(ContentConstants.ERR_MSG);
      }
    });
  }

  public getRequestPrioritizationByRequestId(requestId: string): Observable<EquipmentRequestPrioritization> {
    return this.requestApiService.getRequestPrioritizationByRequestId(requestId);
  }

  public reSendToPrioritization() {
    this.processing = true;
    this.requestApiService.reSendToPrioritization(this.request.id)
      .subscribe(workflowProcessing => {
        if (workflowProcessing) {
          this.workflowProcessing = workflowProcessing;
          this.processing = false;
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_PRIORITIZATION_SUCCESS);
          this.refreshRequestData$.next(true);
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
        }
    });
  }

  public isTabsComplete() {
    let errorMsg: string = '';
    let isComplete: boolean = true;
    if (!this.isFacilitiesCompleted) {
      this.notificationService.errorMsg('Missing required \'Facilities\' information.');
      isComplete = false;
    } else if (!this.isMaintenanceFormCompleted) {
      this.notificationService.errorMsg('Missing required \'Maintenance\' information.');
      isComplete = false;
    } else if (!this.isSafetyCompleted) {
      errorMsg = 'Missing required \'Safety\' information: ';
      const formValidationError: string = this.utilService.getFormValidationError(this.safetyForm);

      if (formValidationError != null) {
        errorMsg += this.utilService.getFormValidationError(this.safetyForm);
      } else {
        errorMsg += '<ul><li>Selection must be made for each Environmental and Safety Concern.</li></ul>';
      }

      this.notificationService.errorMsgWithHtml(errorMsg);
      isComplete = false;
    } else if (!this.isTechnologiesComplete) {
      errorMsg = 'Missing required \'Technology\' information.';
      const formValidationError: string = this.utilService.getFormValidationError(this.techForm);

      if (formValidationError != null) {
        errorMsg += formValidationError;
      } else if (!this.areTechnologyAttachmentsValid()) {
        errorMsg += '<ul><li>Risk Management Framework (RMF) attachment is required.</li></ul>';
      } else {
        errorMsg += '<ul><li>Selection must be made for each Technology.</li></ul>';
      }

      this.notificationService.errorMsgWithHtml(errorMsg);
      isComplete = false;
    } else if (!this.isAcquisitionCompleted) {
      this.notificationService.errorMsg('Missing required \'Acquisition\' information.');
      isComplete = false;
    }
    return isComplete;
  }

  public allReviewsApprove(currentLevel) {
    let approved = true;
    this.workflowProcessing.levels[currentLevel].reviews.forEach(review => {
      if (review.elementName === ElementConstants.EQUIP_REQUESTS_CONSULTANT &&
        (this.utilService.isNullOrEmpty(this.requestNomenclature) ||
          this.utilService.isNullOrEmpty(this.requestNomenclature.modalityRef) ||
          this.utilService.isStringNullOrEmpty(this.requestNomenclature.modalityRef.id))) {
        // If review is Modality Consultant and there is no Modality associated to the NER, ignore the review
        return;
      }
      if (review.reviewResult && review.reviewResult.code === -1) {
        approved = false;
        return;
      }
    });
    return approved;
  }

  public submitApproval(): void {
    this.processing = true;

    this.save().subscribe(_ => {
      this.requestApiService.approve(this.request)
        .pipe(finalize(() => {
          this.processing = false;
        }))
        .subscribe((request) => {
          if (request) {
            // TODO: Add communication with DMLSS notification and retry capability
            this.request = request;
            this.refreshRequestData$.next(true);
            this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_APPROVE_SUCCESS);
            this.navigationService.navigateToState(RouteConstants.EQUIPMENT_REQUESTS);
          } else {
            this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          }
        }, error => {
          this.processing = false;
          this.refreshRequestData$.next(true);
          return of(error.status === 470);
        });
    }, () => {
      this.processing = false;
    });
  }

  public saveWorkflowProcess(): Observable<boolean> {
    return this.requestApiService.saveWorkflowProcess(this.request).pipe(
      map(response => {
        if (response) {
          this.refreshRequestData$.next(true);
          this.comment = null;
          this.notificationService.successMsg(NotificationMessages.REQUEST_SAVE_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      })
    );
  }

  public submitForHigherLevelApproval(): Observable<boolean> {
    this.processing = true;
    return this.requestApiService.submitForHigherLevelApproval(this.request).pipe(
      map(request => {
        this.processing = false;
        if (request) {
          this.request = request;
          this.refreshRequestData$.next(true);
          this.refreshNer();
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_FORCEUP_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      }),
      catchError(error => {
        this.processing = false;
        this.refreshRequestData$.next(true);
        this.refreshNer();
        return of(error.status === 470);
      })
    );
  }

  public addReviewComment(comment) {
    return this.requestApiService.addReviewComment(this.request.id, this.reviewSelected.reviewDisplayName, comment).subscribe(review => {
      if (review) {
        for (let i = 0; i < this.workflowProcessing.levels[this.workflowProcessing.currentLevelId].reviews.length; i++) {
          if (this.workflowProcessing.levels[this.workflowProcessing.currentLevelId].reviews[i].reviewDisplayName === review.reviewDisplayName) {
            this.workflowProcessing.levels[this.workflowProcessing.currentLevelId].reviews[i].comments = review.comments;
            break;
          }
        }
        this.setSelectedReview(this.reviewSelected.elementName);
        this.notificationService.successMsg(NotificationMessages.REQUEST_REVIEW_SUCCESS);
      } else {
        this.notificationService.errorMsg(ContentConstants.ERR_MSG);
      }
    });
  }

  public submitHold() {
    this.processing = true;
    return this.requestApiService.hold(this.comment, this.request.id).pipe(
      map(request => {
        this.processing = false;
        if (request) {
          this.request = request;
          this.refreshRequestData$.next(true);
          this.comment = null;
          this.refreshNer();
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_HOLD_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      }),
      catchError(error => {
        this.processing = false;
        this.refreshRequestData$.next(true);
        return of(error.status === 470);
      })
    );
  }

  public submitRework() {
    this.processing = true;
    return this.requestApiService.rework(this.comment, this.request.id).pipe(
      map(request => {
        this.processing = false;
        if (request) {
          this.request = request;
          this.refreshRequestData$.next(true);
          this.comment = null;
          this.refreshNer();
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_REWORK_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      }),
      catchError(error => {
        this.processing = false;
        this.refreshRequestData$.next(true);
        return of(error.status === 470);
      })
    );
  }

  public submitReject() {
    this.processing = true;
    return this.requestApiService.reject(this.comment, this.request.id).pipe(
      map(request => {
        this.processing = false;
        if (request) {
          this.refreshRequestData$.next(true);
          this.comment = null;
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_REJECT_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      }),
      catchError(error => {
        this.processing = false;
        this.refreshRequestData$.next(true);
        return of(error.status === 470);
      })
    );
  }

  public loadWorkflowProcessing(id: string): Observable<boolean> {
    if (!id) {
      return (of(false));
    }
    return this.requestApiService.getWorkflowProcessingById(id).pipe(
      map(workflowProcessing => {
        this.reSetReviewUsers(workflowProcessing);
        this.workflowProcessing = workflowProcessing;
        this.refreshRequestData$.next(true);
        return !!this.workflowProcessing;
      })
    );
  }

  private reSetReviewUsers(workflowProcessing: WorkflowProcessing): void {
    if (this.workflowProcessing) {
      const currentLevel = this.workflowProcessing.currentLevelId;
      this.workflowProcessing.levels[currentLevel].reviews.forEach(review => {
        if (review.reviewUsers) {
          workflowProcessing.levels[currentLevel].reviews.find(newReview => newReview.reviewDisplayName === review.reviewDisplayName).reviewUsers = review.reviewUsers;
        }
      });
    }
  }

  public loadWorkflowDefinition(id: string): Observable<boolean> {
    if (!id) {
      return (of(false));
    }
    return this.requestApiService.getWorkflowDefinitionById(id).pipe(
      map(workflowDefinition => {
        this.workflowDefinition = workflowDefinition;
        return !!this.workflowDefinition;
      })
    );
  }

  public submitCancel() {
    return this.requestApiService.cancel(this.comment, this.request.id).pipe(
      map(request => {
        if (request) {
          this.refreshRequestData$.next(true);
          this.comment = null;
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_CANCEL_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      }),
      catchError(error => {
        this.processing = false;
        this.refreshRequestData$.next(true);
        return of(error.status === 470);
      })
    );
  }

  public setReviewResult(resultCode: number, resultText: string, comment: string): void {
    this.processing = true;
    this.save().subscribe(_ => {
      this.requestApiService.submitReviewResult(resultCode, resultText, this.request.id, this.reviewSelected.reviewDisplayName, comment).subscribe(request => {
        this.processing = false;
        if (request) {
          this.request = request;
          this.refreshRequestData$.next(true);
          this.comment = null;
          this.setSelectedReview(this.reviewSelected.elementName);
          this.loadWorkflowProcessing(this.workflowProcessing.id).subscribe(_ => {
            this.requestApiService.buildReviews(this.request.id).subscribe(reviews => {
              const currentLevelId = this.workflowProcessing.currentLevelId;
              this.workflowProcessing.levels.find(level => level.levelId === currentLevelId).reviews = reviews;
            });
          });
          this.getWorkflowSmeReviewSummaryList(this.request.id);
          this.notificationService.successMsg(NotificationMessages.REQUEST_REVIEW_SUCCESS);
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
        }
      });
    });
  }

  public submitRetract(): Observable<boolean> {
    this.processing = true;
    return this.requestApiService.retract(this.comment, this.request.id).pipe(
      map(request => {
        this.processing = false;
        if (request) {
          this.request = request;
          this.refreshRequestData$.next(true);
          this.refreshNer();
          this.loadRequestCompletionOptions().subscribe();
          this.requestApiService.buildReviews(this.request.id).subscribe(reviews => {
            const currentLevelId = this.workflowProcessing.currentLevelId;
            this.workflowProcessing.levels.find(level => level.levelId === currentLevelId).reviews = reviews;
          });
          this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMITED_RETRACT_SUCCESS);
          return true;
        } else {
          this.notificationService.errorMsg(ContentConstants.ERR_MSG);
          return false;
        }
      }),
      catchError(error => {
        this.processing = false;
        this.refreshRequestData$.next(true);
        return of(error.status === 470);
      })
    );
  }

  public saveAttachment(attachment: Attachment) {
    // If the NER has already been saved in the DB then update
    if (this.request.requestInformation.requestNumber) {
      this.requestApiService.saveEquipmentRequestAttachment(this.request.id, attachment).subscribe((result) => {
        this.updateAttachmentInList(result);
        this.notificationService.successMsg('Attachment was successfully saved');
        this.checkAttachments$.next(true);
      }, () => {
        this.notificationService.errorMsg('There was an issue saving the Attachment');
      });
    } else {
      this.updateAttachmentInList(attachment);
      this.notificationService.successMsg('Attachment was successfully saved');
      this.checkAttachments$.next(true);
    }
  }

  public updateAttachmentInList(attachment) {
    let fileFound = false;
    if (attachment.fileRef.fileId) {
      for (let i = 0; i < this.request.attachments.length; i++) {
        if (this.request.attachments[i].fileRef.fileId === attachment.fileRef.fileId) {
          this.request.attachments[i] = attachment;
          fileFound = true;
          break;
        }
      }
    }
    if (!fileFound) {
      this.request.attachments.push(attachment);
    }
  }

  public removeAttachment(fileId: string) {
    this.requestApiService.removeEquipmentRequestAttachment(this.request.id, fileId).subscribe((result) => {
      // If the NER has already been saved in the DB then update
      if (this.request.requestInformation.requestNumber) {
        this.request.attachments = result;
        // The BT removes the justification letter and saves to the DB but we don't want to return that and overwrite
        // any data the user has entered and hasn't saved yet so we just remove the justification letter here.
        this.request.requestInformation.suggestedSources.forEach((source: SuggestedSourceItem) => {
          if (source.justificationLetter && source.justificationLetter.fileRef.fileId === fileId) {
            source.justificationLetter = null;
            return;
          }
        });
      } else {
        this.request.attachments = this.request.attachments.filter(attachment => attachment.fileRef?.fileId !== fileId);
      }
      this.notificationService.successMsg('Attachment was successfully deleted');
      this.checkAttachments$.next(true);
    }, () => {
      this.notificationService.errorMsg('There was an issue deleting the Attachment');
    });
  }

  public verifyFacilitiesComplete(): void {
    let utilCount: number = 0;
    if (this.request.facilityInformation.utilities) {
      for (const utilItem of this.request.facilityInformation.utilities) {
        if (utilItem.required || utilItem.na) {
          if ((utilItem.required && utilItem.comments) ||
            !utilItem.required) {
            utilCount = utilCount + 1;
          }
        } else {
          break;
        }
      }
    }

    const areUtilsValid = this.request.facilityInformation.utilities.length === utilCount;

    this.isFacilitiesCompleted = this.areFacilityAttachmentsValid() && areUtilsValid;

    this.calculateTotalRequisitionCost();
  }

  public areFacilityAttachmentsValid(): boolean {
    const attachments = this.request.attachments.filter(attachment => attachment.section === RequestSection.FACILITY_INFORMATION_MODIFICATION_QUOTES);
    return !(this.request.facilityInformation.facilityModificationCost &&
      this.request.facilityInformation.facilityModificationCost > 0 &&
      attachments.length === 0);
  }

  public verifySafetyComplete(item): void {
    let envCount: number = 0;
    if (this.request.safetyInformation.environmentalConcerns) {
      for (const envItem of this.request.safetyInformation.environmentalConcerns) {
        // Add to match it with the current checkbox that was changed because for some reason the ng-model
        // wasn't binding the checkboxes from the ng-repeat to the data.
        if (item && item.name === envItem.name) {
          envItem.generates = item.generates;
          envItem.uses = item.uses;
          envItem.na = item.na;
          envItem.comments = item.comments;
        }
        if (envItem.generates || envItem.uses || envItem.na) {
          if (((envItem.generates || envItem.uses) && envItem.comments) ||
            (!envItem.generates && !envItem.uses)) {
            envCount = envCount + 1;
          }
        } else {
          break;
        }
      }
    }
    let safetyCount: number = 0;
    if (this.request.safetyInformation.safetyConcerns) {
      for (const safeItem of this.request.safetyInformation.safetyConcerns) {
        // Add to match it with the current checkbox that was changed because for some reason the ng-model
        // wasn't binding the checkboxes from the ng-repeat to the data.
        if (item && item.name === safeItem.name) {
          safeItem.required = item.required;
          safeItem.na = item.na;
          safeItem.comments = item.comments;
        }
        if ((safeItem.required && safeItem.comments) ||
          (!safeItem.required && safeItem.comments && !safeItem.na) ||
          (!safeItem.required && safeItem.na)) {
          safetyCount = safetyCount + 1;
        }
      }
    }

    this.isSafetyCompleted = this.request.safetyInformation.environmentalConcerns.length === envCount &&
      this.request.safetyInformation.safetyConcerns.length === safetyCount;
  }

  public verifySystemsComplete(): void {
    let techCount: number = 0;
    this.verifySoftwareForm();
    if (this.request.technologyInformation.technologyRequirements) {
      for (const techItem of this.request.technologyInformation.technologyRequirements) {
        if (techItem.required || techItem.na) {
          if ((techItem.required && techItem.comments) ||
            !techItem.required) {
            techCount = techCount + 1;
          }
        } else {
          break;
        }
      }
    }

    this.isTechnologiesComplete = this.request.technologyInformation.technologyRequirements.length === techCount &&
      this.isSoftwareFormCompleted && this.areTechnologyAttachmentsValid();
  }

  public areTechnologyAttachmentsValid(): boolean {
    const rmfRequired = this.request.technologyInformation.technologyRequirements.filter(requirement => requirement.name === 'Risk Management Framework (RMF)' && requirement.required);
    if (this.utilService.isArrayNullOrEmpty(rmfRequired)) {
      return true;
    }
    const attachments = this.request.attachments.filter(attachment => attachment.section === RequestSection.TECHNOLOGY_INFORMATION_RMF);
    return !(this.utilService.isArrayNullOrEmpty(attachments));
  }

  public verifyAcquisitionComplete(): void {
    let allModalityDocumentationProvided: boolean = true;
    if (!this.utilService.isNullOrEmpty(this.request.acquisitionInformation) &&
      !this.utilService.isArrayNullOrEmpty(this.request.acquisitionInformation.acquisitionRequirements)) {
      this.request.acquisitionInformation.acquisitionRequirements.forEach((doc) => {
        // Check that at least 1 document has been uploaded for each type of Modality Documentation
        const attachments = this.request.attachments.filter(attachment => attachment.section === RequestSection.ACQUISITION_INFORMATION + ' - ' + doc.name);
        if (this.utilService.isArrayNullOrEmpty(attachments)) {
          allModalityDocumentationProvided = false;
          return;
        }
      });
    }
    this.isAcquisitionCompleted = allModalityDocumentationProvided;
  }

  public buildRequestFromHistory(oldRequest: EquipmentRequest): void {
    let anotherSitesRequest: boolean = this.loginService.getCurrentUser().profile.currentNodeRef.id !== oldRequest.requestInformation.submitter.nodeRef.id;
    if (anotherSitesRequest) {
      this.buildRequestFromAnotherSite(oldRequest);
      return;
    }

    window.scrollTo(0, 0);
    this.requestApiService.getNewRequest().subscribe((data) => {
      this.request = new EquipmentRequest();
      this.buildRequest$.next(true);

      this.request.id = data.id;
      this.clearWorkflow();
      // this.request.requestInformation.organization = oldRequest.requestInformation.organization;
      if (!this.utilService.isNullOrEmpty(oldRequest.catalogItem)
        && !this.utilService.isStringNullOrEmpty(oldRequest.catalogItem.id)) {
        this.addCatalogInfoToRequest(oldRequest.catalogItem, true, oldRequest.requestInformation.equipment, true);
      }
      // Set fields from the old request
      this.request.requestInformation.equipment = oldRequest.requestInformation.equipment;
      if (!this.utilService.isArrayNullOrEmpty(oldRequest.requestInformation.products)) {
        this.request.requestInformation.products = oldRequest.requestInformation.products;
      }
      this.request.requestInformation.training = oldRequest.requestInformation.training;
      this.request.requestInformation.equipmentRequirements = oldRequest.requestInformation.equipmentRequirements;
      this.copySuggestedSources(oldRequest.requestInformation.suggestedSources);
      // Sets the specifications on the Facilities tab based on the requirements
      this.setSpecification();
      this.request.requestInformation.extraItems = oldRequest.requestInformation.extraItems;
      this.request.requestInformation.quantityRequested = oldRequest.requestInformation.quantityRequested;
      this.request.totalRequisitionCost = oldRequest.totalRequisitionCost;
      this.request.requestInformation.totalCompAccSupplies = oldRequest.requestInformation.totalCompAccSupplies;
      this.request.requestInformation.totalIncludedTrainingCost = oldRequest.requestInformation.totalIncludedTrainingCost;
      this.request.requestInformation.totalTDYCost = oldRequest.requestInformation.totalTDYCost;
      this.request.requestInformation.submitter = data.requestInformation.submitter;

      // Clear out Local Priority
      this.isLocalPriorityValid = false;
      this.localPriority = 'Unprioritized';

      const deviceCode = this.request?.requestInformation?.equipment?.deviceCode ?? '';
      this.buildModalityDocumentationList(deviceCode);

      this.verifyRequest();
    });
  }

  private buildRequestFromAnotherSite(oldRequest: EquipmentRequest): void {
    window.scrollTo(0, 0);
    this.requestApiService.getNewRequest().subscribe((data) => {
      this.request = new EquipmentRequest();
      this.buildRequest$.next(true);

      this.request.id = data.id;
      this.clearWorkflow();

      /*this.requestApiService.getOrganization(this.loginService.getCurrentUser().profile.currentNodeRef.id)
        .subscribe((org: Organization) => {
          this.request.requestInformation.organization = org;
        });*/

      this.request.requestInformation.equipment = oldRequest.requestInformation.equipment;
      this.request.requestInformation.submitter = data.requestInformation.submitter;
      // Clear out Site-specific fields
      this.request.requestInformation.equipment.catalogId = '';
      this.request.requestInformation.equipment.isFoundInCatalog = false;
      this.request.requestInformation.equipment.catalogShortItemDesc = '';

      if (!this.utilService.isArrayNullOrEmpty(oldRequest.requestInformation.products)) {
        this.request.requestInformation.products = oldRequest.requestInformation.products;
        // Clear out Site-specific fields
        this.request.requestInformation.products.forEach((product: RequestedEquipment) => {
          product.catalogId = '';
          product.isFoundInCatalog = false;
          product.catalogShortItemDesc = '';
        });
      }

      this.copySuggestedSources(oldRequest.requestInformation.suggestedSources);
      this.request.requestInformation.extraItems = oldRequest.requestInformation.extraItems;

      // Clear out Local Priority
      this.isLocalPriorityValid = false;
      this.localPriority = 'Unprioritized';

      const deviceCode = this.request?.requestInformation?.equipment?.deviceCode ?? '';
      this.buildModalityDocumentationList(deviceCode);

      this.verifyRequest();
    });
  }

  private copySuggestedSources(sources) {
    this.request.requestInformation.suggestedSources = sources;
    for (let i = 0; i < this.request.requestInformation.suggestedSources.length; i++) {
      this.request.requestInformation.suggestedSources[i].justificationLetter = null;
    }
  }

  public processWorkflowHistory() {
    this.workflowProcessing.history.forEach(history => {
      history['whenFormatted'] = this.dateTimePipe.transform(history.when);
    });
  }

  public readOnlyNotesAndAttachments() {
    if (this.isWorkflowCompleted()) {
      return true;
    }

    if (!this.isRequestAtUsersLevel()) {
      return true;
    }

    if (!this.workflowProcessing) {

      // If user's current node ref name does not match the organization name
      if (this.request.requestInformation?.submitter?.nodeRef?.id !== this.loginService.getCurrentUser().profile.currentNodeRef.id) {
        return true;
      }
    }

    if (this.workflowProcessing) {
      // If the request has been sent back for rework at the site level
      if (!this.hasUpdateEquipRequests && this.workflowProcessing.currentStatus === WorkflowLevelStatus.REWORK) {
        return true;
      }

      if (!this.hasManageEquipRequests && !this.hasSmeEquipRequests) {
        return true;
      }
    }

    return false;
  }
}
