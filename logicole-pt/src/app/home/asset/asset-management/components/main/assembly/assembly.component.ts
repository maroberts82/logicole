import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssetService} from '../../../services/asset.service';
import {NomenclatureDetail} from '../../../../classification/nomenclature/models/nomenclature-detail.model';
import {NomenclatureSearchService} from '../../../../classification/nomenclature/services/nomenclature-search.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {AssemblyInformation} from '../../../models/assembly-information.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {Observable, Subject} from 'rxjs';
import {NomenclatureRef} from '../../../../classification/nomenclature/models/nomenclature-ref.model';
import {AssetIdentification} from '../../../models/asset-identification.model';
import {MaintenanceInformation} from '../../../models/maintenance-information.model';
import {RealPropertyAsset} from '../../../models/real-property-asset.model';
import {Asset} from '../../../models/asset.model';
import {AssetGroupRef} from '../../../models/asset-group-ref.model';
import {AssetRef} from '../../../models/asset-ref.model';
import {AssetProduct} from '../../../models/asset-product.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {AssetGroupApiService} from '../../../../asset-groups/services/asset-group-api.service';
import {AssetApiService} from '../../../services/asset-api.service';
import {TextValue} from '../../../../../../models/text-value.model';
import {PrimeComponent} from '../../../models/prime-component.model';
import {SectionSummary} from '../../../../../real-property/section/models/section-summary.model';
import {FacilitySystem} from '../../../../classification/nomenclature/models/facility-system.model';
import {FacilitySystemRef} from '../../../../maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystem} from '../../../../classification/nomenclature/models/facility-subsystem.model';
import {FacilitySubsystemRef} from '../../../../maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategory} from '../../../../classification/nomenclature/models/assembly-category.model';
import {AssemblyCategoryRef} from '../../../../maintenance-procedures/models/assembly-category-ref.model';
import {SectionRef} from '../../../../../real-property/section/models/section-ref.model';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-assembly',
  templateUrl: './assembly.component.html',
  styleUrls: []
})
export class AssemblyComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isAssemblyEditable: boolean = true;
  public isAssemblyEditing: boolean = false;
  public isPrimeComponentRequired: boolean = false;
  public loadingPrimeComponent: boolean = false;
  public loadingSectionNames: boolean = false;

  public id: string = '';
  public sections: SectionSummary[];
  public nomenclature: NomenclatureDetail = new NomenclatureDetail();
  public primeComponents: Asset[];
  public primeComponentsOptions: TextValue[];
  public sectionName: SectionSummary[];
  public sectionRefs: SectionRef[];
  public sectionRefOptions: SectionRef[];
  public selectedAssemblyCategoryOption: TextValue;
  public selectedFacilitySubsystemOption: TextValue;
  public selectedFacilitySystemOption: TextValue;
  public selectedNomenclatureOption: TextValue;

  public assemblyInformation: AssemblyInformation = new AssemblyInformation();
  public assetCopy: Asset;
  public nomenclatureInformationCopy: NomenclatureDetail;
  public assetGroupRefOptions: Array<AssetGroupRef> = [];
  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;
  public canViewEquipmentGroup: boolean = false;

  @ViewChild('editAssemblyForm') public editAssemblyForm: NgForm;

  constructor(private navigationService: StateNavigationService,
              public assetApiService: AssetApiService,
              public assetGroupApiService: AssetGroupApiService,
              public assetService: AssetService,
              public nomenclatureSearchService: NomenclatureSearchService,
              public notificationService: NotificationService,
              public utilService: UtilService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.isPrimeComponentRequired = this.assetService.selectedAsset.maintenanceInformation.isMaintenancePerformedOnParentAsset;
    this.loadPrimeComponents();
    this.loadSectionRefs();
    this.assetService.loadNomenclatures(this.assetService.selectedAsset.assetType);
    this.canViewEquipmentGroup = this.permissionService.checkElements(ElementConstants.ASSET_GROUPS_VIEW);

    if (this.assetService.selectedAsset.assetType === 'Medical Equipment') {
      this.loadMedicalEquipmentAssetGroupRefs();
    } else {
      this.loadRealPropertyEquipmentAssetGroupRefs();
    }
    this.nomenclatureSearchService.getNomenclatureById(this.assetService.selectedAsset.nomenclatureRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((record) => {
        if (record) {
          this.nomenclature = this.parseNomenclatureRecord(record);
          this.assetService.nomenclatureInformation = this.utilService.deepCopy(this.nomenclature);

          if (!this.assetService.selectedAsset.assetProduct) {
            this.assetService.selectedAsset.assetProduct = new AssetProduct();
          }
          this.assetService.selectedAsset.assetProduct.nomenclatureRef = this.utilService.deepCopy(this.assetService.selectedAsset.nomenclatureRef);
        }
      });
  }

  public setAssemblyCategoryOption(assemblyCategoryRef: AssemblyCategoryRef) {
    if (assemblyCategoryRef) {
      if (this.selectedAssemblyCategoryOption?.value !== assemblyCategoryRef.id) {
        this.selectedAssemblyCategoryOption = new TextValue({
          value: assemblyCategoryRef.id,
          text: assemblyCategoryRef.code + ' - ' + assemblyCategoryRef.description
        });
      }
      if (this.assetService.selectedAsset.assemblyCategoryRef?.id !== assemblyCategoryRef.id) {
        this.assetService.selectedAsset.assemblyCategoryRef = this.utilService.deepCopy(assemblyCategoryRef);
      }
    }
  }

  public setFacilitySubsystemOption(facilitySubsystemRef: FacilitySubsystemRef) {
    if (facilitySubsystemRef) {
      if (this.selectedFacilitySubsystemOption?.value !== facilitySubsystemRef.id) {
        this.selectedFacilitySubsystemOption = new TextValue({
          value: facilitySubsystemRef.id,
          text: facilitySubsystemRef.code + ' - ' + facilitySubsystemRef.description
        });
      }
      if (this.assetService.selectedAsset.facilitySubsystemRef?.id !== facilitySubsystemRef.id) {
        this.assetService.selectedAsset.facilitySubsystemRef = this.utilService.deepCopy(facilitySubsystemRef);
      }
    }
  }

  public setFacilitySystemOption(facilitySystemRef: FacilitySystemRef) {
    if (facilitySystemRef) {
      if (this.selectedFacilitySystemOption?.value !== facilitySystemRef.id) {
        this.selectedFacilitySystemOption = new TextValue({
          value: facilitySystemRef.id,
          text: facilitySystemRef.code + ' - ' + facilitySystemRef.description
        });
      }
      if (this.assetService.selectedAsset.facilitySystemRef?.id !== facilitySystemRef.id) {
        this.assetService.selectedAsset.facilitySystemRef = this.utilService.deepCopy(facilitySystemRef);
      }
    }
  }

  public setNomenclatureOption(nomenclatureRef: NomenclatureRef) {
    if (nomenclatureRef) {
      if (this.selectedNomenclatureOption?.value !== nomenclatureRef.id) {
        this.selectedNomenclatureOption = new TextValue({
          value: nomenclatureRef.id,
          text: nomenclatureRef.nomenclatureCode + ' - ' + nomenclatureRef.nomenclatureText
        });
      }
      if (this.assetService.selectedAsset.nomenclatureRef?.id !== nomenclatureRef.id) {
        this.assetService.selectedAsset.nomenclatureRef = this.utilService.deepCopy(nomenclatureRef);
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelAssemblyEdit() {
    this.isAssemblyEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
    this.assetService.nomenclatureInformation = this.nomenclatureInformationCopy;
  }

  public editAssemblyInformation() {
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.nomenclatureInformationCopy = this.utilService.deepCopy(this.assetService.nomenclatureInformation);
    this.initializeAssemblyInformation();
    this.assetService.loadFacilitySystems();
    if (this.nomenclature) {
      this.assetService.loadFacilitySubsystems(this.nomenclature.facilitySystemRef?.code);
      this.assetService.loadAssemblyCategory(this.nomenclature.facilitySubsystemRef?.code);
      this.setAssemblyCategoryOption(this.nomenclature.assemblyCategoryRef);
      this.setFacilitySubsystemOption(this.nomenclature.facilitySubsystemRef);
      this.setFacilitySystemOption(this.nomenclature.facilitySystemRef);
    } else {
      this.clearFacilitySystemSelection();
      this.clearFacilitySubsystemSelection();
      this.clearAssemblyCategorySelection();
    }
    this.loadNomenclatures();
    this.isAssemblyEditing = true;
    this.assetService.editingAnyComponent = true;
  }

  public getMedicalEquipmentAssetGroupRefs(): Observable<Array<AssetGroupRef>> {
    return this.assetGroupApiService.getMedicalEquipmentAssetGroupRefs();
  }

  public getPrimeComponents(assetId: string, facilityId: string): Observable<Array<PrimeComponent>> {
    return this.assetApiService.getPrimeComponents(assetId, facilityId);
  }

  public getRealPropertyEquipmentAssetGroupRefs(nomenclatureId: string, facilityId: string): Observable<Array<AssetGroupRef>> {
    return this.assetGroupApiService.getRealPropertyEquipmentAssetGroupRefs(nomenclatureId, facilityId);
  }

  public getSectionRefsByFacilityIds(): Observable<Array<SectionRef>> {
    const facilityIdList: Array<string> = [];
    facilityIdList.push(this.assetService.selectedAsset.locationInformation.facilityRef.id);
    return this.assetApiService.getSectionRefsByFacilityIds(facilityIdList);
  }

  public loadMedicalEquipmentAssetGroupRefs() {
    this.getMedicalEquipmentAssetGroupRefs().pipe(takeUntil(this.destroy$)).subscribe((assetGroupRefs) => {
      this.assetGroupRefOptions = assetGroupRefs.sort();
    });
  }

  public loadPrimeComponents() {
    this.getPrimeComponents(this.assetService.selectedAsset.id, this.assetService.selectedAsset.locationInformation.facilityRef.id).
          pipe(takeUntil(this.destroy$)).subscribe((primeComponents: Array<PrimeComponent>) => {
      if (primeComponents) {
        this.primeComponents = this.utilService.sortByName(primeComponents, 'identifier');
        this.primeComponentsOptions = this.primeComponents.map(primeComponent => {
          return {
            text: primeComponent.identifier,
            value: primeComponent.id
          };
        });
      }
    });
  }

  public loadRealPropertyEquipmentAssetGroupRefs() {
    this.getRealPropertyEquipmentAssetGroupRefs(this.assetService.selectedAsset.nomenclatureRef.id,
      this.assetService.selectedAsset.locationInformation.facilityRef.id).pipe(takeUntil(this.destroy$)).subscribe((assetGroupRefs) => {
      this.assetGroupRefOptions = assetGroupRefs.sort((assetGroupName1, assetGroupName2) => {
        return assetGroupName1.assetGroupName.localeCompare(assetGroupName2.assetGroupName);
      });
    });
  }

  public loadSectionRefs(): void {
    this.loadingSectionNames = true;
    this.getSectionRefsByFacilityIds().subscribe((sectionRefs) => {
      if (sectionRefs && sectionRefs.length > 0) {
        this.sectionRefOptions = sectionRefs.sort((name1, name2) => {
          return name1.sectionName.localeCompare(name2.sectionName);
        });
      }
      this.loadingSectionNames = false;
    });
  }

  public onClickEquipmentGroup() {
    if (this.assetService.selectedAsset.assetGroupRef.id != null) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_GROUPS_DETAIL, {'id': this.assetService.selectedAsset.assetGroupRef.id}, true);
    }
  }

  public onClickPrimeComponent() {
    if (this.assetService.selectedAsset.parentAssetRef.id != null) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_DETAILS, {'id': this.assetService.selectedAsset.parentAssetRef.id}, true);
    }
  }

  public saveAssemblyInformation(): void {
    if (this.editAssemblyForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editAssemblyForm));
    } else if (!this.isValid()) {
      this.notificationService.errorMsgWithHtml('Prime Component is required');
    } else {

      this.assemblyInformation = new AssemblyInformation();

      const refreshSearch: boolean = this.assetCopy.nomenclatureRef.id !== this.assetService.selectedAsset.nomenclatureRef.id;
      this.assemblyInformation.nomenclatureRef = this.assetService.selectedAsset.nomenclatureRef;

      this.assemblyInformation.identification = this.assetService.selectedAsset.identification;
      this.assemblyInformation.realPropertyAsset = this.assetService.selectedAsset.realPropertyAsset;
      this.assemblyInformation.maintenanceInformation = this.assetService.selectedAsset.maintenanceInformation;
      if (!this.utilService.isNullOrEmpty(this.assetService.selectedAsset.assetGroupRef) && !this.utilService.isNullOrEmpty(this.assetService.selectedAsset.assetGroupRef.id)) {
        this.assemblyInformation.assetGroupRef = this.assetService.selectedAsset.assetGroupRef;
      }
      this.assemblyInformation.parentAssetRef = this.assetService.selectedAsset.parentAssetRef;
      this.assemblyInformation.assemblyCategoryRef = this.assetService.selectedAsset.assemblyCategoryRef;
      this.assemblyInformation.facilitySubsystemRef = this.assetService.selectedAsset.facilitySubsystemRef;
      this.assemblyInformation.facilitySystemRef = this.assetService.selectedAsset.facilitySystemRef;

      if (this.assetService.selectedAsset.sectionRef) {
        this.assemblyInformation.sectionRef = this.assetService.selectedAsset.sectionRef;
      } else {
        this.assemblyInformation.sectionRef = new SectionRef();
      }
      this.assemblyInformation.realPropertyEquipmentSpare = this.assetService.selectedAsset.realPropertyEquipmentSpare;

      this.assetService.saveAssemblyInformation(this.assetService.selectedAsset.id, this.assemblyInformation)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => {
            this.isAssemblyEditing = false;
            this.assetService.editingAnyComponent = false;
            if (refreshSearch) {
              this.assetService.refreshAssetList$.next(true);
            }
          })
        )
        .subscribe((asset) => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Assembly information saved');

          this.nomenclatureSearchService.getNomenclatureById(this.assetService.selectedAsset.nomenclatureRef.id)
            .pipe(takeUntil(this.destroy$))
            .subscribe((record) => {
              if (record) {
                this.nomenclature = this.parseNomenclatureRecord(record);
                this.assetService.nomenclatureInformation = this.utilService.deepCopy(this.nomenclature);

                if (!this.assetService.selectedAsset.assetProduct) {
                  this.assetService.selectedAsset.assetProduct = new AssetProduct();
                }
                this.assetService.selectedAsset.assetProduct.nomenclatureRef = this.utilService.deepCopy(this.assetService.selectedAsset.nomenclatureRef);
              }
            });
        });
    }
  }

  public setNomenclatureRefData(nomenclatureData: TextValue) {
    if (nomenclatureData) {
      this.assetService.selectedAsset.nomenclatureRef = this.findNomenclatureRef(nomenclatureData.value);

      this.nomenclatureSearchService.getNomenclatureById(nomenclatureData.value)
        .pipe(takeUntil(this.destroy$))
        .subscribe((record) => {
          if (record) {
            this.nomenclature = this.parseNomenclatureRecord(record);
            this.assetService.nomenclatureInformation = this.utilService.deepCopy(this.nomenclature);
            this.setNomenclatureOption(this.assetService.selectedAsset.nomenclatureRef);
            this.setAssemblyCategoryOption(this.nomenclature.assemblyCategoryRef);
            this.setFacilitySubsystemOption(this.nomenclature.facilitySubsystemRef);
            this.setFacilitySystemOption(this.nomenclature.facilitySystemRef);

            this.assetService.loadFacilitySubsystems(this.assetService.selectedAsset.facilitySystemRef.code);
            this.assetService.loadAssemblyCategory(this.assetService.selectedAsset.facilitySubsystemRef.code);
          }
        });
    } else {
      this.clearNomenclatureSelection();
      this.clearFacilitySystemSelection();
      this.clearFacilitySubsystemSelection();
      this.clearAssemblyCategorySelection();
      this.loadNomenclatures();
    }
  }

  public setPrimeComponent(pcData: TextValue) {
    if (pcData) {
      this.assetApiService.getAssetById(pcData.value)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          if (asset) {
            if (!this.assetService.selectedAsset.parentAssetRef) {
              this.assetService.selectedAsset.parentAssetRef = new AssetRef();
            }
            this.assetService.selectedAsset.parentAssetRef.id = asset.id;
            this.assetService.selectedAsset.parentAssetRef.identifier = asset.identifier;
            if (asset.nomenclatureRef) {
              this.assetService.selectedAsset.parentAssetRef.nomenclatureRef = asset.nomenclatureRef;
            }

            if (asset.locationInformation.facilityRef) {
              this.assetService.selectedAsset.parentAssetRef.facilityRef = asset.locationInformation.facilityRef;
            }
          }
        });
    } else {
      this.assetService.selectedAsset.parentAssetRef = new AssetRef();
    }
  }

  private findNomenclatureRef(id: string): NomenclatureRef {
    const nomenclatureRef: NomenclatureRef = new NomenclatureRef();

    if (id) {
      const nomenclature: NomenclatureDetail = this.assetService.nomenclature.find(x => x.id === id);
      nomenclatureRef.id = id;
      nomenclatureRef.nomenclatureCode = nomenclature.nomenclatureCode;
      nomenclatureRef.nomenclatureText = nomenclature.nomenclatureText;
    }
    return  nomenclatureRef;
  }

  private initializeAssemblyInformation(): void {
    if (!this.assetService.selectedAsset.assetGroupRef) {this.assetService.selectedAsset.assetGroupRef = new AssetGroupRef(); }
    if (!this.assetService.selectedAsset.identification) {this.assetService.selectedAsset.identification = new AssetIdentification(); }
    if (!this.assetService.selectedAsset.maintenanceInformation) {this.assetService.selectedAsset.maintenanceInformation = new MaintenanceInformation(); }
    if (!this.assetService.selectedAsset.nomenclatureRef) {this.assetService.selectedAsset.nomenclatureRef = new NomenclatureRef(); }
    if (!this.assetService.selectedAsset.parentAssetRef) {this.assetService.selectedAsset.parentAssetRef = new AssetRef(); }
    if (!this.assetService.selectedAsset.realPropertyAsset) {this.assetService.selectedAsset.realPropertyAsset = new RealPropertyAsset(); }

    this.setNomenclatureOption(this.assetService.selectedAsset.nomenclatureRef);
    this.setAssemblyCategoryOption(this.assetService.selectedAsset.assemblyCategoryRef);
    this.setFacilitySubsystemOption(this.assetService.selectedAsset.facilitySubsystemRef);
    this.setFacilitySystemOption(this.assetService.selectedAsset.facilitySystemRef);
  }

  private isValid(): boolean {
    let isValid = false;
    if (this.assetService.selectedAsset.maintenanceInformation.isMaintenancePerformedOnParentAsset === false ||
      (this.assetService.selectedAsset.maintenanceInformation.isMaintenancePerformedOnParentAsset === true  && this.assetService.selectedAsset.parentAssetRef.identifier)) {
      isValid = true;
    }

    return isValid;
  }

  private parseNomenclatureRecord(nomenclatureDetail: any): NomenclatureDetail {
    const parsedNomenclatureRecord = new NomenclatureDetail();

    parsedNomenclatureRecord.id = nomenclatureDetail.id;
    if (nomenclatureDetail) {
      parsedNomenclatureRecord.facilitySystemRef = nomenclatureDetail.facilitySystemRef;
      parsedNomenclatureRecord.facilitySubsystemRef = nomenclatureDetail.facilitySubsystemRef;
      parsedNomenclatureRecord.assemblyCategoryRef = nomenclatureDetail.assemblyCategoryRef;
    }
    return parsedNomenclatureRecord;
  }

  public setFacilitySystemRef(option: TextValue): void {
    if (option) {
      const facilitySystem: FacilitySystem = this.assetService.facilitySystems.find(x => x.id === option.value);
      const facilitySystemRef: FacilitySystemRef = {
        description: facilitySystem.description,
        id: facilitySystem.id,
        code: facilitySystem.code,
        managedByNodeRef: facilitySystem.managedByNodeRef
      };
      this.assetService.selectedAsset.facilitySystemRef = facilitySystemRef;
      this.assetService.loadFacilitySubsystems(facilitySystemRef.code);
    } else {
      this.assetService.selectedAsset.facilitySystemRef = new FacilitySystemRef();
    }
    this.clearFacilitySubsystemSelection();
    this.clearAssemblyCategorySelection();
    this.clearNomenclatureSelection();
    this.loadNomenclatures();
  }

  public setFacilitySubsystemRef(option: TextValue): void {
    if (option) {
      const facilitySubsystem: FacilitySubsystem = this.assetService.facilitySubsystems.find(x => x.id === option.value);
      const facilitySubsystemRef: FacilitySubsystemRef = {
        description: facilitySubsystem.description,
        id: facilitySubsystem.id,
        code: facilitySubsystem.code,
        managedByNodeRef: facilitySubsystem.managedByNodeRef
      };
      this.assetService.selectedAsset.facilitySubsystemRef = facilitySubsystemRef;
      this.assetService.loadAssemblyCategory(facilitySubsystemRef.code);
    } else {
      this.assetService.selectedAsset.facilitySubsystemRef = new FacilitySubsystemRef();
    }
    this.clearAssemblyCategorySelection();
    this.clearNomenclatureSelection();
    this.loadNomenclatures();
  }

  public setAssemblyCategoryRef(option: TextValue): void {
    if (option) {
      const assemblyCategory: AssemblyCategory = this.assetService.assemblyCategories.find(x => x.id === option.value);
      const assemblyCategoryRef: AssemblyCategoryRef = {
        description: assemblyCategory.description,
        id: assemblyCategory.id,
        code: assemblyCategory.code,
        managedByNodeRef: assemblyCategory.managedByNodeRef
      };
      this.assetService.selectedAsset.assemblyCategoryRef = assemblyCategoryRef;
    } else {
      this.assetService.selectedAsset.assemblyCategoryRef = new AssemblyCategoryRef();
    }

    this.clearNomenclatureSelection();
    this.loadNomenclatures();
  }

  private loadNomenclatures(): void {
    let codePattern: string = '';
    if (this.assetService.selectedAsset.assemblyCategoryRef
      && !this.utilService.isStringNullOrEmpty(this.assetService.selectedAsset.assemblyCategoryRef.code)) {
      codePattern = this.assetService.selectedAsset.assemblyCategoryRef.code;
    } else if (this.assetService.selectedAsset.facilitySubsystemRef
      && !this.utilService.isStringNullOrEmpty(this.assetService.selectedAsset.facilitySubsystemRef.code)) {
      codePattern = this.assetService.selectedAsset.facilitySubsystemRef.code;
    } else if (this.assetService.selectedAsset.facilitySystemRef
      && !this.utilService.isStringNullOrEmpty(this.assetService.selectedAsset.facilitySystemRef.code)) {
      codePattern = this.assetService.selectedAsset.facilitySystemRef.code;
    }
    if (!this.utilService.isStringNullOrEmpty(codePattern)) {
      this.assetService.getNomenclaturesByCode(codePattern);
    } else {
      this.assetService.loadNomenclatures(this.assetService.selectedAsset.assetType);
    }
  }

  private clearFacilitySystemSelection(): void {
    this.assetService.selectedAsset.facilitySystemRef = new FacilitySystemRef();
    this.selectedFacilitySystemOption = null;
  }

  private clearNomenclatureSelection(): void {
    this.assetService.selectedAsset.nomenclatureRef = new NomenclatureRef();
    this.assetService.nomenclatureInformation = new NomenclatureDetail();
    this.selectedNomenclatureOption = null;
  }

  private clearFacilitySubsystemSelection(): void {
    this.assetService.selectedAsset.facilitySubsystemRef = new FacilitySubsystemRef();
    this.selectedFacilitySubsystemOption = null;
    this.assetService.facilitySubsystems = [];
    this.assetService.facilitySubsystemOptions = [];
  }

  private clearAssemblyCategorySelection(): void {
    this.assetService.selectedAsset.assemblyCategoryRef = new AssemblyCategoryRef();
    this.selectedAssemblyCategoryOption = null;
    this.assetService.assemblyCategories = [];
    this.assetService.assemblyCategoryOptions = [];
  }
}
