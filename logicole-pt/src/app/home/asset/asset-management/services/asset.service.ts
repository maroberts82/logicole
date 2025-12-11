import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Injectable} from '@angular/core';
import {AssetApiService} from './asset-api.service';
import {BehaviorSubject, Observable} from 'rxjs';
import {Asset} from '../models/asset.model';
import {NotificationMessages} from '../constants/notification-messages';
import {AssetAcquisitionInformation} from '../models/asset-acquisition-information.model';
import {AssetConditionInformation} from '../models/asset-condition-information.model';
import {Specifications} from '../models/specifications.model';
import {Features} from '../models/features.model';
import {AssemblyInformation} from '../models/assembly-information.model';
import {PartsInformation} from '../models/parts-information.model';
import {EquipmentInformation} from '../models/equipment-information.model';
import {PipelineInformation} from '../models/pipeline-information.model';
import {Contact, Note} from '@lc-app-models';
import {RiskLevel} from '../../classification-request/models/risk-level.model';
import {ConditionEntry} from '../models/conditionEntry.model';
import {UtilService} from '../../../../services/util.service';
import {NomenclatureDetailsService} from '../../classification/nomenclature/services/nomenclature-details.service';
import {SpaceRef} from '../../../real-property/space/models/space-ref.model';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {NomenclatureDetail} from '../../classification/nomenclature/models/nomenclature-detail.model';
import {Capacity} from '../models/capacity.model';
import {WorkOrderHistory} from '../../../work-orders/models/work-order-history.model';
import {Facility} from '../../../real-property/models/facility.model';
import {AssetSearchResult} from '../models/asset-search-result.model';
import {TextValue} from '../../../../models/text-value.model';
import {CapacityUnit} from '../models/capacity-unit.model';
import {SpecificationUnit} from '../models/specification-unit.model';
import {map, tap} from 'rxjs/operators';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {Room} from '../../../real-property/space/models/space.model';
import {ZoneRef} from '../../../real-property/space/models/zone-ref.model';
import {TagRef} from '../../../../models/tag-ref.model';
import {Requirement} from '../../../real-property/requirements/models/requirement.model';
import {RouteConstants} from '@lc-constants/*';
import {WorkOrder} from '../../../work-orders/models/work-order.model';
import {Installation} from '../../../real-property/models/installation.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {SiteInstallation} from '../../../real-property/models/site-installation.model';
import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {AssetBusinessContact} from '../models/asset-business-contact.model';
import {Standards} from '../../../work-orders/models/standards.model';
import {Zone} from '../../../real-property/space/models/zone.model';
import {AssetLocationInformation} from '../models/asset-location-information.model';
import {FacilitySystem} from '../../classification/nomenclature/models/facility-system.model';
import {FacilitySubsystem} from '../../classification/nomenclature/models/facility-subsystem.model';
import {AssemblyCategory} from '../../classification/nomenclature/models/assembly-category.model';
import {Site} from '../../../real-property/models/site.model';
import {SectionSummary} from '../../../real-property/section/models/section-summary.model';
import {PrimeComponent} from '../models/prime-component.model';
import {ReferenceDocument} from '../models/reference-document.model';
import {CustomFieldRef} from '../../../../models/custom-field-ref.model';
import {RegulatoryComplianceCodeRef} from '../../maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {RegulatoryComplianceSubject} from '../../maintenance-procedures/models/regulatory-compliance-subject.model';
import {RoomSummary} from '../../../real-property/space/models/room-summary.model';
import {ProjectSummary} from '../../../real-property/project/models/project-summary.model';

@Injectable()
export class AssetService {
  public refreshAssetList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshAssetNoGroupList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshConditionHistory$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshWarrantyStats$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshWorkOrders$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshRelatedProjects$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshRelatedSections$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshRelatedPMSchedules$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshRelatedRequirements$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshSubComponents$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshCustomFields$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshEquipmentSpaces$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshReferenceDocuments$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshAcquisitionInformation$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public readonly REAL_PROPERTY_EQUIPMENT: string = 'Real Property Equipment';
  public readonly MEDICAL_EQUIPMENT: string = 'Medical Equipment';

  public cloningEquipment: boolean = false;
  public isAcquisitionTabActive: boolean = false;
  public isFacilityDisabled: boolean = true;
  public isManufacturerNameDisabled: boolean = false;
  public isRoomDisabled: boolean = true;
  public isSiteDisabled: boolean = true;
  public isZonesDisabled: boolean = true;
  public loadingConditionCodes: boolean = false;
  public loadingFacilities: boolean = false;
  public loadingInstallations: boolean = false;
  public loadingManufacturerNames: boolean = false;
  public loadingNomenclatures: boolean = false;
  public loadingQaQcInspectionMethods: boolean = false;
  public loadingRelatedCauses: boolean = false;
  public loadingRiskFactors: boolean = false;
  public loadingRooms: boolean = false;
  public loadingSites: boolean = false;
  public loadingTags: boolean = false;
  public loadingZones: boolean = false;
  public loadingFacilitySystems: boolean = false;
  public loadingFacilitySubsystems: boolean = false;
  public loadingAssemblyCategory: boolean = false;
  public editingAnyComponent: boolean = false;

  public allAssetSearchResults: Array<AssetSearchResult> = [];
  public displayedAssetSearchResults: Array<AssetSearchResult> = [];
  public assetTags: Array<TagRef> = [];
  public assetTagOptions: TextValue[];
  public assetTypeOptions: Array<string> = [];
  public capacitiesList: Array<Capacity> = [];
  public capacitiesListCopy: Array<Capacity> = [];
  public capacitiesListEdit: Array<Capacity> = [];
  public capacityUnits: CapacityUnit[];
  public capacityUnitsOptions: TextValue[];
  public conditionCode: any[];
  public conditionCodeOptions: Array<string>;
  public currentAssetPosition: number = 0;
  public facilities: Facility[];
  public facilityOptions: TextValue[] = [];
  public installations: Installation[];
  public installationOptions: TextValue[] = [];
  public nomenclature: NomenclatureDetail[];
  public nomenclatureInformation = new NomenclatureDetail();
  public nomenclatureOptions: TextValue[];
  public qaQcInspectionMethodOptions: string[] = [];
  public relatedCauses: Array<string> = [];
  public riskFactor: string[] = [];
  public riskFactorOptions: string[] = [];
  public rooms: Room[];
  public roomNumberOptions: TextValue[];
  public scheduledMaintList: Array<WorkOrderHistory> = [];
  public selectedAsset: Asset = new Asset();
  public selectedAssets: Array<AssetSearchResult> = [];
  public sites: Site[];
  public siteOptions: TextValue[];
  public specificationsList: Array<Specifications> = [];
  public specificationsListCopy: Array<Specifications> = [];
  public specificationsListEdit: Array<Specifications> = [];
  public specificationsUnits: SpecificationUnit[];
  public specificationsUnitsOptions: TextValue[];
  public unscheduledMaintList: Array<WorkOrderHistory> = [];
  public zones: Zone[];
  public zoneOptions: TextValue[];
  public facilitySystems: Array<FacilitySystem> = [];
  public facilitySystemOptions: TextValue[];
  public facilitySubsystems: Array<FacilitySubsystem> = [];
  public facilitySubsystemOptions: TextValue[];
  public assemblyCategories: Array<AssemblyCategory> = [];
  public assemblyCategoryOptions: TextValue[];

  constructor(private assetRecordApiService: AssetApiService,
              private logger: LoggerService,
              private nomenclatureDetailsService: NomenclatureDetailsService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private navigationService: StateNavigationService) {
    this.scheduledMaintList = [];
    this.unscheduledMaintList = [];
  }

  public compareObjectsById(o1: any, o2: any) {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  public addAssetNote(assetId: string, note: Note) {
    return this.assetRecordApiService.addAssetNote(assetId, note);
  }

  public addPartsNote(partId: string, noteToSave: Note) {
    return this.assetRecordApiService.addPartsNote(partId, noteToSave);
  }

  public addReferenceDocument(referenceDocument: ReferenceDocument): Observable<Asset> {
    return this.assetRecordApiService.addReferenceDocument(this.selectedAsset.id, referenceDocument).pipe(
      tap(asset => this.selectedAsset = asset),
      map(() => null)
    );
  }

  public addStandard(standards: Standards): Observable<Asset> {
    return this.assetRecordApiService.addStandard(this.selectedAsset.id, standards).pipe(
      tap(asset => this.selectedAsset = asset),
      map(() => null)
    );
  }

  public deletePartsNote(partId: string, noteId: string) {
    return this.assetRecordApiService.deletePartsNote(partId, noteId);
  }

  public getAllActiveInstallations(): Observable<Array<Installation>> {
    return this.assetRecordApiService.getAllActiveInstallations();
  }

  public getAssetAge(id: string): Observable<number> {
    return this.assetRecordApiService.getAssetAge(id);
  }

  public getAssetCustomFieldRefs(): Observable<Array<CustomFieldRef>> {
    return this.assetRecordApiService.getAssetCustomFieldRefs();
  }

  public getAssetLifeRemaining(id: string): Observable<number> {
    return this.assetRecordApiService.getAssetLifeRemaining(id);
  }

  public getAssetRecordById(id: string): Observable<Asset> {
    return this.assetRecordApiService.getAssetRecordById(id);
  }

  public getAssetsByAssetGroupId(assetGroupId: string): Observable<Array<Asset>> {
    return this.assetRecordApiService.getAssetsByAssetGroupId(assetGroupId);
  }

  public getRpeAssetsWithNoAssetGroup(nomenclatureId: string, facilityId: string): Observable<Array<Asset>> {
    return this.assetRecordApiService.getRpeAssetsWithNoAssetGroup(nomenclatureId, facilityId).pipe(
      tap(() => this.refreshAssetNoGroupList$.next(true))
    );
  }

  public getRPEManufacturerNames(): Observable<Array<BusinessContactRef>> {
    return this.assetRecordApiService.getRPEManufacturerNames();
  }

  public getAssetSearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.assetRecordApiService.getAssetSearchResults(searchInput);
  }

  public goToAssetDetails(assetId: string) {
    this.getAssetRecordById(assetId).subscribe(result => {
      this.selectedAsset = result;
      this.navigationService.navigateTo(RouteConstants.ASSET_DETAILS);
    });
  }

  public currentAssetChanged(selectedPos: number) {
    this.currentAssetPosition = selectedPos;
  }

  public getAssetTypes(): Observable<string[]> {
    return this.assetRecordApiService.getAssetTypes();
  }

  public getFacilitiesForNodeIdentifier(): Observable<Array<Facility>> {
    return this.assetRecordApiService.getFacilitiesForNodeIdentifier();
  }

  public getActiveFacilitiesBySiteUid(siteId: string): Observable<Array<FacilitySummary>> {
    return this.assetRecordApiService.getActiveFacilitiesBySiteUid(siteId);
  }

  public getSiteRefsForInstallation(installationId: string): Observable<Array<SiteRef>> {
    return this.assetRecordApiService.getSiteRefsForInstallation(installationId);
  }

  public getSectionNames(facilityIdList: Array<string>): Observable<Array<SectionSummary>> {
    return this.assetRecordApiService.getSectionNames(facilityIdList);
  }

  public getPrimeComponents(assetId: string, facilityId: string): Observable<Array<PrimeComponent>> {
    return this.assetRecordApiService.getPrimeComponents(assetId, facilityId);
  }

  public getRiskLevels(): Observable<Array<RiskLevel>> {
    return this.assetRecordApiService.getRiskLevels();
  }

  public getWorkOrderHistoryByAssetId(assetId: string, includeScheduled: boolean, includeUnscheduled: boolean): Observable<WorkOrderHistory[]> {
    return this.assetRecordApiService.getWorkOrderHistoryByAssetId(assetId, includeScheduled, includeUnscheduled);
  }

  public loadAllActiveInstallations(): void {
    this.loadingInstallations = true;
    this.getAllActiveInstallations().subscribe(installations => {
      if (installations) {
        this.installations = this.utilService.sortByName(installations, 'name');
        this.installationOptions = this.installations.map(installation => {
          return {
            text: installation.code + ' - ' + installation.name,
            value: installation.id
          };
        });
      }
      this.loadingInstallations = false;
    });
  }

  public loadAssetTags() {
    this.loadingTags = true;
    this.getAssetTags().subscribe((tags: Array<TagRef>) => {
      this.loadingTags = false;
      if (tags && tags.length > 0) {
        this.assetTags = this.utilService.sortByName(tags, 'name');
        this.assetTagOptions = this.assetTags.map((tag: TagRef) => {
          return {
            text: tag.name,
            value: tag.id
          };
        });
      }
    });
  }

  public loadAssetTypes() {
    this.getAssetTypes().subscribe((assetTypes: Array<string>) => {
      this.assetTypeOptions = assetTypes.sort();
      this.selectedAsset.assetType = this.assetTypeOptions[0];
    });
  }

  public loadCapacityUnits() {
    this.getCapacityUnits().subscribe((capacityUnits: Array<CapacityUnit>) => {
      if (capacityUnits && capacityUnits.length > 0) {
        this.capacityUnits = this.utilService.sortByName(capacityUnits, 'capacityUnitText');
        this.capacityUnitsOptions = this.capacityUnits.map((capacityUnit: CapacityUnit) => {
          return {
            text: capacityUnit.capacityUnitText,
            value: capacityUnit.capacityUnitText
          };
        });
      }
    });
  }

  public loadConditionCodes() {
    this.loadingConditionCodes = true;
    this.getConditionCodes().subscribe((types) => {
      this.conditionCodeOptions = types.map(type => type.visibleName).sort();
      this.loadingConditionCodes = false;
    });
  }

  public loadFacilities() {
    this.loadingFacilities = true;
    this.getFacilitiesForNodeIdentifier().subscribe((facilities: Facility[]) => {
      if (facilities) {
        this.facilities = this.utilService.sortByName(facilities, 'facilityNumber');
        this.facilityOptions = this.facilities.map(facility => {
          return {
            text: facility.facilityNumber + ' - ' + facility.name,
            value: facility.id
          };
        });
      }
      this.loadingFacilities = false;
    });
  }

  public loadActiveFacilitiesForSiteUid(rpsuid: string) {
    this.loadingFacilities = true;
    this.getActiveFacilitiesBySiteUid(rpsuid).subscribe((facilities: FacilitySummary[]) => {
      if (facilities) {
        this.facilities = this.utilService.sortByName(facilities, 'facilityNumber');
        this.facilityOptions = this.facilities.map(facility => {
          return {
            text: facility.facilityNumber + ' - ' + facility.name,
            value: facility.id
          };
        });
      }
      this.loadingFacilities = false;
    });
  }

  public loadNomenclatures(assetType: string) {
    this.loadingNomenclatures = true;
    if (assetType === this.REAL_PROPERTY_EQUIPMENT) {
      this.nomenclatureDetailsService.getRealPropertyEquipmentNomenclatures()
        .pipe(tap(() => this.loadingNomenclatures = false))
        .subscribe((nomenclatureDetail: Array<NomenclatureDetail>) => {
          if (nomenclatureDetail) {
            this.nomenclature = this.utilService.sortByName(nomenclatureDetail, 'nomenclatureText');
            this.nomenclatureOptions = this.nomenclature.map(type => {
              return {
                text: type.nomenclatureCode + ' - ' + type.nomenclatureText,
                value: type.id
              };
            });
          }
        });
    } else if (assetType === this.MEDICAL_EQUIPMENT) {
      this.nomenclatureDetailsService.getMedicalEquipmentNomenclatures()
        .pipe(tap(() => this.loadingNomenclatures = false))
        .subscribe((nomenclatureDetail: NomenclatureDetail) => {
          if (nomenclatureDetail) {
            this.nomenclature = this.utilService.sortByName(nomenclatureDetail, 'nomenclatureText');
            this.nomenclatureOptions = this.nomenclature.map(type => {
              return {
                text: type.nomenclatureCode + ' - ' + type.nomenclatureText,
                value: type.id
              };
            });
          }
        });
    }
  }

  public loadFacilitySystems() {
    if (this.utilService.isArrayNullOrEmpty(this.facilitySystems)) {
      this.loadingFacilitySystems = true;
      this.nomenclatureDetailsService.getAllActiveFacilitySystems().subscribe(facilitySystems => {
        if (facilitySystems) {
          this.facilitySystems = this.utilService.sortByName(facilitySystems, 'code');
          this.facilitySystemOptions = this.facilitySystems.map(facilitySystem => {
            return {
              text: facilitySystem.code + ' - ' + facilitySystem.description,
              value: facilitySystem.id
            };
          });
        }
        this.loadingFacilitySystems = false;
      });
    }
  }

  public loadFacilitySubsystems(facilitySystemCode: string) {
    this.loadingFacilitySubsystems = true;
    this.nomenclatureDetailsService.getFacilitySubsystemForFacilitySystem(facilitySystemCode).subscribe(facilitySubsystems => {
      if (facilitySubsystems) {
        this.facilitySubsystems = this.utilService.sortByName(facilitySubsystems, 'code');
        this.facilitySubsystemOptions = this.facilitySubsystems.map(facilitySubsystem => {
          return {
            text: facilitySubsystem.code + ' - ' + facilitySubsystem.description,
            value: facilitySubsystem.id
          };
        });
      }
      this.loadingFacilitySubsystems = false;
    });
  }

  public loadAssemblyCategory(facilitySubsystemCode: string) {
    this.loadingAssemblyCategory = true;
    this.nomenclatureDetailsService.getAssemblyCategoriesForFacilitySubsystem(facilitySubsystemCode).subscribe(assemblyCategories => {
      if (assemblyCategories) {
        this.assemblyCategories = this.utilService.sortByName(assemblyCategories, 'code');
        this.assemblyCategoryOptions = this.assemblyCategories.map(assemblyCategory => {
          return {
            text: assemblyCategory.code + ' - ' + assemblyCategory.description,
            value: assemblyCategory.id
          };
        });
      }
      this.loadingAssemblyCategory = false;
    });
  }

  public getNomenclaturesByCode(code: string) {
    this.loadingNomenclatures = true;
    this.nomenclatureDetailsService.getNomenclaturesByCode(code).subscribe(nomenclatures => {
      if (nomenclatures) {
        this.nomenclature = this.utilService.sortByName(nomenclatures, 'nomenclatureText');
        this.nomenclatureOptions = this.nomenclature.map(type => {
          return {
            text: type.nomenclatureCode + ' - ' + type.nomenclatureText,
            value: type.id
          };
        });
      }
      this.loadingNomenclatures = false;
    });
  }

  public loadQaQcInspectionMethods() {
    this.getQaQcInspectionMethods().subscribe((methods) => {
      if (methods) {
        this.qaQcInspectionMethodOptions = methods.sort();
      }
    });
  }

  public loadRelatedCauses(): void {
    this.loadingRelatedCauses = true;
    if (this.utilService.isArrayNullOrEmpty(this.relatedCauses)) {
      this.getRelatedCauses().subscribe(relatedCauses => {
        this.relatedCauses = relatedCauses;
      });
    }
    this.loadingRelatedCauses = false;
  }

  public getRelatedCauses(): Observable<Array<string>> {
    return this.assetRecordApiService.getRelatedCauses();
  }

  public loadRiskFactors() {
    this.getRiskFactors().subscribe((risks) => {
      this.riskFactorOptions = risks.sort();
    });
  }

  public loadRooms(facilityId: string) {
    this.loadingRooms = true;
    if (!this.utilService.isStringNullOrEmpty(facilityId)) {
      this.getRoomsByFacilityId(facilityId)
        .subscribe((rooms: Room[]) => {
          if (rooms) {
            this.rooms = rooms.filter(room => room.isRecordActive);
            this.rooms = this.utilService.sortByName(this.rooms, 'identifier');
            this.roomNumberOptions = this.rooms.map(room => {
              return {
                text: room.identifier + ' - ' + room.localName,
                value: room.id
              };
            });
          }
          this.loadingRooms = false;
        });
    } else {
      this.roomNumberOptions = [];
    }
  }

  public loadSpecificationsUnits() {
    this.getSpecificationsUnits().subscribe((specificationUnits: Array<SpecificationUnit>) => {
      if (specificationUnits) {
        this.specificationsUnits = this.utilService.sortByName(specificationUnits, 'specificationUnitText');
        this.specificationsUnitsOptions = this.specificationsUnits.map((spec: SpecificationUnit) => {
          return {
            text: spec.specificationUnitText,
            value: spec.specificationUnitText
          };
        });
      }
    });
  }

  public loadSiteRefsForInstallation(installationId: string): void {
    this.loadingSites = true;
    this.getSiteRefsForInstallation(installationId).subscribe(sites => {
      if (sites) {
        this.sites = this.utilService.sortByName(sites, 'rpsuid');
        this.siteOptions = this.sites.map(site => {
          return {
            text: site.rpsuid + ' - ' + site.name,
            value: site.rpsuid
          };
        });
      }
      console.log('siteOptions = ' + JSON.stringify(this.siteOptions));
      this.loadingSites = false;
    });
  }

  public loadZones(facilityId: string) {
    this.zoneOptions = [];
    this.loadingZones = true;
    if (!this.utilService.isStringNullOrEmpty(facilityId)) {
      this.assetRecordApiService.getZonesByFacilityId(facilityId).subscribe((zones) => {
        if (zones) {
          this.zones = this.utilService.sortByName(zones, 'name');
          this.zoneOptions = this.zones.map(zone => {
            return {
              text: zone.name + ' - ' + zone.description,
              value: zone.id
            };
          });
        }
        this.loadingZones = false;
      });
    } else {
      this.zoneOptions = null;
    }
  }

  public removeAssetNote(assetId: string, note: Note) {
    return this.assetRecordApiService.removeAssetNote(assetId, note);
  }

  public removeEquipment(equipmentIdList: Array<string>) {
    return this.assetRecordApiService.removeEquipment(equipmentIdList).pipe(
      tap(() => this.refreshAssetList$.next(true))
    );
  }

  public removeReferenceDocument(referenceDocument: ReferenceDocument): Observable<Asset> {
    return this.assetRecordApiService.removeReferenceDocument(this.selectedAsset.id, referenceDocument).pipe(
      tap(asset => this.selectedAsset = asset),
      map(() => null)
    );
  }

  public removeStandard(standards: Standards): Observable<Asset> {
    return this.assetRecordApiService.removeStandard(this.selectedAsset.id, standards).pipe(
      tap(asset => this.selectedAsset = asset),
      map(() => null)
    );
  }

  public save() {
    this.saveAssetRecord(this.selectedAsset).subscribe((response) => {
      if (response) {
        this.notificationService.successMsg(NotificationMessages.ASSET_SAVE_SUCCESS);
      }
    });
  }

  public saveAssetRecord(assetRecord: Asset): Observable<Asset> {
    return this.assetRecordApiService.saveAssetRecord(assetRecord).pipe(
      tap(asset => this.selectedAsset = asset),
      tap(() => this.refreshAssetList$.next(true))
    );
  }

  public saveAssetConditionInformation(id: string, conditionInformation: AssetConditionInformation) {
    return this.assetRecordApiService.saveAssetConditionInformation(id, conditionInformation);
  }

  public saveAssetConditionAssessments(id: string, conditionInformation: AssetConditionInformation) {
    return this.assetRecordApiService.saveAssetConditionAssessments(id, conditionInformation);
  }

  public saveAssetCost(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return this.assetRecordApiService.saveAssetCost(id, acquisition);
  }

  public saveAssetNote(assetId: string, noteToSave: Note) {
    return this.assetRecordApiService.saveAssetNote(assetId, noteToSave);
  }

  public saveAssetWarranty(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return this.assetRecordApiService.saveAssetWarranty(id, acquisition).pipe(
      tap(() => this.refreshWarrantyStats$.next(true))
    );
  }

  public saveAssemblyInformation(id: string, assemblyInformation: AssemblyInformation): Observable<Asset> {
    return this.assetRecordApiService.saveAssemblyInformation(id, assemblyInformation);
  }

  public saveCapacityInformation(id: string, features: Features): Observable<Asset> {
    return this.assetRecordApiService.saveCapacityInformation(id, features);
  }

  public saveEquipmentIdentifier(assetId: string, identifier: String) {
    return this.assetRecordApiService.saveEquipmentIdentifier(assetId, identifier);
  }

  public saveEquipmentTags(assetId: string, tagRefList: TagRef[]) {
    return this.assetRecordApiService.saveEquipmentTags(assetId, tagRefList);
  }

  public saveHazardsInformation(id: string, hazards: String[]): Observable<Asset> {
    return this.assetRecordApiService.saveHazardsInformation(id, hazards);
  }

  public saveLocationInformation(id: string, locationInformation: AssetLocationInformation): Observable<Asset> {
    return this.assetRecordApiService.saveLocationInformation(id, locationInformation).pipe(
      tap(asset => this.selectedAsset = asset),
      tap(() => this.refreshAssetList$.next(true))
    );
  }

  public saveSpecificationsInformation(id: string, features: Features): Observable<Asset> {
    return this.assetRecordApiService.saveSpecificationsInformation(id, features);
  }

  public savePartsInformation(id: string, partsInformation: PartsInformation) {
    return this.assetRecordApiService.savePartsInformation(id, partsInformation);
  }

  public savePipelineInformation(id: string, pipelineInformation: PipelineInformation) {
    return this.assetRecordApiService.savePipelineInformation(id, pipelineInformation);
  }

  public saveRoomsSupported(id: string, roomsToSave: Array<SpaceRef>): Observable<Asset> {
    return this.assetRecordApiService.saveRoomsSupported(id, roomsToSave);
  }

  public saveEquipmentInformation(id: string, equipmentInformation: EquipmentInformation) {
    return this.assetRecordApiService.saveEquipmentInformation(id, equipmentInformation);
  }

  public savePartsNote(partId: string, noteToSave: Note) {
    return this.assetRecordApiService.savePartsNote(partId, noteToSave);
  }

  public saveReferenceDocument(referenceDocument: ReferenceDocument): Observable<Asset> {
    return this.assetRecordApiService.saveReferenceDocument(this.selectedAsset.id, referenceDocument).pipe(
      tap(asset => this.selectedAsset = asset),
      map(() => null)
    );
  }

  public saveStandard(standards: Standards): Observable<Asset> {
    return this.assetRecordApiService.saveStandard(this.selectedAsset.id, standards).pipe(
      tap(asset => this.selectedAsset = asset),
      map(() => null)
    );
  }

  public setAssetActive(assetId: string): Observable<Asset> {
    return this.assetRecordApiService.setAssetActive(assetId);
  }

  public setAssetInactive(assetId: string): Observable<Asset> {
    return this.assetRecordApiService.setAssetInactive(assetId);
  }

  public onFacilityRefChange(facility: TextValue): void {
    if (facility && facility.value) {
      this.selectedAsset.locationInformation.spaceRef = new SpaceRef();
      this.selectedAsset.locationInformation.zoneRef = new ZoneRef();
      this.selectedAsset.locationInformation.otherLocation = '';
      this.selectedAsset.locationInformation.facilityRef = this.findFacilityRef(facility.value);
      this.loadRooms(facility.value);
      this.loadZones(facility.value);
      this.isRoomDisabled = false;
      this.isZonesDisabled = false;
    } else {
      this.selectedAsset.locationInformation.spaceRef = new SpaceRef();
      this.selectedAsset.locationInformation.zoneRef = new ZoneRef();
      this.selectedAsset.locationInformation.otherLocation = null;
      this.isRoomDisabled = true;
      this.isZonesDisabled = true;
    }
  }

  public onInstallationRefChange(installationData: TextValue): void {
    if (installationData) {
      this.selectedAsset.locationInformation.facilityRef = new FacilityRef();
      this.selectedAsset.locationInformation.spaceRef = new SpaceRef();
      this.selectedAsset.locationInformation.installationSiteRef = new SiteRef();
      this.selectedAsset.locationInformation.zoneRef = new ZoneRef();
      this.selectedAsset.locationInformation.installationRef = this.findInstallationRef(installationData.value);
      this.loadSiteRefsForInstallation(installationData.value);
      this.isSiteDisabled = false;
    } else {
      this.selectedAsset.locationInformation.installationRef = new Installation();
      this.selectedAsset.locationInformation.installationSiteRef = new SiteRef();
      this.selectedAsset.locationInformation.facilityRef = new FacilityRef();
      this.selectedAsset.locationInformation.spaceRef = new SpaceRef();
      this.selectedAsset.locationInformation.zoneRef = new ZoneRef();
      this.selectedAsset.locationInformation.otherLocation = null;
      this.isSiteDisabled = true;
      this.isFacilityDisabled = true;
      this.isRoomDisabled = true;
      this.isZonesDisabled = true;
      this.isSiteDisabled = true;
    }
  }

  public onSpaceRefChange(spaceData: TextValue): void {
    if (spaceData){
      this.selectedAsset.locationInformation.spaceRef = this.findSpaceRef(spaceData.value);
    } else {
      this.selectedAsset.locationInformation.spaceRef = new SpaceRef();
      this.selectedAsset.locationInformation.otherLocation = null;
    }
  }

  public onSiteRefChange(siteData: TextValue) {
    if (siteData) {
      this.selectedAsset.locationInformation.installationSiteRef = this.findinstallationSiteRef(siteData.value);
      this.selectedAsset.locationInformation.facilityRef = new FacilityRef();
      this.selectedAsset.locationInformation.spaceRef = new SpaceRef();
      this.selectedAsset.locationInformation.zoneRef = new ZoneRef();
      this.loadActiveFacilitiesForSiteUid(siteData.value);
      this.isFacilityDisabled = false;
    } else {
      this.selectedAsset.locationInformation.facilityRef = new FacilityRef();
      this.selectedAsset.locationInformation.spaceRef = new SpaceRef();
      this.selectedAsset.locationInformation.zoneRef = new ZoneRef();
      this.selectedAsset.locationInformation.otherLocation = null;
      this.isFacilityDisabled = true;
      this.isRoomDisabled = true;
      this.isZonesDisabled = true;
    }
  }

  private findFacilityRef(id: string): FacilityRef {
    const facilityRef: FacilityRef = new FacilityRef();
    if (id) {
      const facility: Facility = this.facilities.find(x => x.id === id);
      facilityRef.id = facility.id;
      facilityRef.facilityNumber = facility.facilityNumber;
      facilityRef.name = facility.name;
      facilityRef.siteDodaac = facility.siteDodaac;
    }
    return facilityRef;
  }

  private findInstallationRef(installationId: string): SiteInstallation {
    const installationRef: SiteInstallation = new SiteInstallation();
    if (installationId) {
      const installation = this.installations.find(x => x.id === installationId);
      installationRef.id = installation.id;
      installationRef.name = installation.name;
      installationRef.code = installation.code;
    }
    return installationRef;
  }

  private findSpaceRef(id: string): SpaceRef {
    const spaceRef: SpaceRef = new SpaceRef();
    if (id) {
      const room = this.rooms.find(x => x.id === id);
      spaceRef.id = id;
      spaceRef.identifier = room.identifier;
      spaceRef.localName = room.localName;
    }
    return spaceRef;
  }

  private findinstallationSiteRef(rpsuid: string): SiteRef {
    const installationSiteRef: SiteRef = new SiteRef();
    if (rpsuid) {
      const site: Site = this.sites.find(x => x.rpsuid === rpsuid);
      installationSiteRef.id = site.id;
      installationSiteRef.name = site.name;
      installationSiteRef.rpsuid = site.rpsuid;
    }
    return installationSiteRef;
  }

  private getAssetTags(): Observable<Array<TagRef>> {
    return this.assetRecordApiService.getAssetTags();
  }

  public getCapacityUnits(): Observable<Array<CapacityUnit>> {
    return this.assetRecordApiService.getCapacityUnits();
  }

  public getHazards(): Observable<Array<string>> {
    return this.assetRecordApiService.getHazards();
  }

  public getConditionCodes(): Observable<Array<ConditionEntry>> {
    return this.assetRecordApiService.getConditionCodes();
  }

  public getQaQcInspectionMethods(): Observable<Array<string>> {
    return this.assetRecordApiService.getQaQcInspectionMethods();
  }

  public getRiskFactors(): Observable<Array<string>> {
    return this.assetRecordApiService.getRiskFactors();
  }

  public getRoomsByFacilityId(facilityId: string): Observable<Array<Room>> {
    return this.assetRecordApiService.getRoomsByFacilityId(facilityId);
  }

  public getSpecificationsUnits(): Observable<Array<SpecificationUnit>> {
    return this.assetRecordApiService.getSpecificationsUnits();
  }

  public getCustomFieldTypes(): Observable<Array<string>> {
    return this.assetRecordApiService.getCustomFieldTypes();
  }

  public createRequirementFromAsset(assetId: string): Observable<Requirement> {
    return this.assetRecordApiService.createRequirementFromAsset(assetId).pipe(
      tap(() => this.refreshRelatedRequirements$.next(true))
    );
  }

  public getActiveRequirementCountByAsset(assetId: string): Observable<number> {
    return this.assetRecordApiService.getActiveRequirementCountByAsset(assetId);
  }

  public createDeficiencyWorkOrder(assetId: string): Observable<WorkOrder> {
    return this.assetRecordApiService.createDeficiencyWorkOrder(assetId).pipe(
      tap(() => this.refreshWorkOrders$.next(true))
    );
  }

  public getBusinessContactRefs(isActive: boolean): Observable<BusinessContactRef[]> {
    return this.assetRecordApiService.getBusinessContactRefs(isActive);
  }

  public getAssetContactByBusinessContactId(businessContactId: string): Observable<AssetBusinessContact> {
    return this.assetRecordApiService.getAssetContactByBusinessContactId(businessContactId);
  }

  public getAssetContactByContactId(contactId: string): Observable<AssetBusinessContact> {
    return this.assetRecordApiService.getAssetContactByContactId(contactId);
  }

  public formatContactDropdownDisplayText(contact: Contact): string {
    let returnValue: string = '';
    returnValue += this.formatLastNameFirst(contact.firstName, contact.lastName);
    if (!this.utilService.isNullOrEmpty(contact.dutyTitle)) {
      returnValue += (' - ' + contact.dutyTitle);
    }
    return returnValue;
  }

  private formatLastNameFirst(firstName: string, lastName: string): string {
    let fullName: string = (!this.utilService.isNullOrEmpty(lastName) ? lastName : '');
    fullName += (!this.utilService.isNullOrEmpty(fullName) && !this.utilService.isNullOrEmpty(firstName) ? ', ' : '');
    fullName += (!this.utilService.isNullOrEmpty(firstName) ? firstName : '');
    return fullName;
  }

  public getActiveScheduleCountByAssetId(assetId: string): Observable<number> {
    return this.assetRecordApiService.getActiveScheduleCountByAssetId(assetId);
  }

  public getRcCodes(): Observable<Array<RegulatoryComplianceCodeRef>> {
    return this.assetRecordApiService.getRcCodes();
  }

  public getRcSubjects(): Observable<Array<RegulatoryComplianceSubject>> {
    return this.assetRecordApiService.getRcSubjects();
  }

  public getRoomSummariesByFacilityIds(facilityIds: string[]): Observable<RoomSummary[]> {
    return this.assetRecordApiService.getRoomSummariesByFacilityIds(facilityIds);
  }

  public getRoomSummariesByIds(roomIds: string[]): Observable<RoomSummary[]> {
    return this.assetRecordApiService.getRoomSummariesByIds(roomIds);
  }

  public getZonesByIds(zoneIds: string[]): Observable<Zone[]> {
    return this.assetRecordApiService.getZonesByIds(zoneIds);
  }

  public getZonesByFacilityIds(facilityIds: string[]): Observable<Zone[]> {
    return this.assetRecordApiService.getZonesByFacilityIds(facilityIds);
  }

  public getProjectsByAssetId(assetId: string): Observable<ProjectSummary[]> {
    return this.assetRecordApiService.getProjectsByAssetId(assetId);
  }
}
