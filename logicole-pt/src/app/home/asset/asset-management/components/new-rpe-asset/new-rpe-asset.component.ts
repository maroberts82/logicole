import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {AssetService} from '../../services/asset.service';
import {Zone} from '../../../../real-property/space/models/zone.model';
import {takeUntil} from 'rxjs/operators';
import {NomenclatureSearchService} from '../../../classification/nomenclature/services/nomenclature-search.service';
import {Subject} from 'rxjs';
import {NomenclatureDetail} from '../../../classification/nomenclature/models/nomenclature-detail.model';
import {UtilService} from '../../../../../services/util.service';
import {NomenclatureRef} from '../../../classification/nomenclature/models/nomenclature-ref.model';
import {ZoneRef} from '../../../../real-property/space/models/zone-ref.model';
import {FacilitySystem} from '../../../classification/nomenclature/models/facility-system.model';
import {FacilitySystemRef} from '../../../maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../../maintenance-procedures/models/assembly-category-ref.model';
import {FacilitySubsystem} from '../../../classification/nomenclature/models/facility-subsystem.model';
import {AssemblyCategory} from '../../../classification/nomenclature/models/assembly-category.model';
import {TextValue} from '../../../../../models/text-value.model';
import {AssetProduct} from '../../models/asset-product.model';

@Component({
  selector: 'lc-new-rpe-asset',
  templateUrl: './new-rpe-asset.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class NewRpeAssetComponent implements OnInit, OnDestroy {
  @Input() public installationId: string;
  @Input() public siteId: string;
  @Input() public facilityId: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public nomenclature: NomenclatureDetail = new NomenclatureDetail();

  public selectedAssemblyCategoryOption: TextValue;
  public selectedFacilitySubsystemOption: TextValue;
  public selectedFacilitySystemOption: TextValue;
  public selectedNomenclatureOption: TextValue;

  constructor(public assetService: AssetService,
              public nomenclatureSearchService: NomenclatureSearchService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.assetService.loadAllActiveInstallations();
    this.loadNomenclatures();
    this.assetService.loadConditionCodes();
    this.assetService.loadQaQcInspectionMethods();
    this.assetService.loadRiskFactors();
    this.assetService.loadFacilitySystems();
    if (this.assetService.cloningEquipment) {
      this.assetService.loadSiteRefsForInstallation(this.assetService.selectedAsset.locationInformation.installationRef.id);
      this.assetService.loadActiveFacilitiesForSiteUid(this.assetService.selectedAsset.locationInformation.installationSiteRef.rpsuid);
      this.assetService.loadRooms(this.assetService.selectedAsset.locationInformation.facilityRef.id);
      this.assetService.loadZones(this.assetService.selectedAsset.locationInformation.facilityRef.id);
      if (this.assetService.selectedAsset.nomenclatureRef) {
        this.setNomenclatureRefData(
          {
            text: this.assetService.selectedAsset.nomenclatureRef.nomenclatureText,
            value: this.assetService.selectedAsset.nomenclatureRef.id}
          );
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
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

  public setNomenclatureRefData(option: TextValue) {
    if (option) {
      this.assetService.selectedAsset.nomenclatureRef = this.findNomenclatureRef(option.value);

      this.nomenclatureSearchService.getNomenclatureById(option.value)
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

            if (!this.assetService.selectedAsset.assetProduct) {
              this.assetService.selectedAsset.assetProduct = new AssetProduct();
            }
            this.assetService.selectedAsset.assetProduct.nomenclatureRef = this.utilService.deepCopy(this.assetService.selectedAsset.nomenclatureRef);
          }
        });
    } else {
      this.clearNomenclatureSelection();
      this.clearFacilitySystemSelection();
      this.clearFacilitySubsystemSelection();
      this.clearAssemblyCateogorySelection();
      this.loadNomenclatures();
    }
  }

  public setZoneRef(zoneData: TextValue): void {
    if (zoneData) {
      const zone: Zone = this.assetService.zones.find(x => x.id === zoneData.value);
      this.assetService.selectedAsset.locationInformation.zoneRef = {
        description: zone.description,
        id: zone.id,
        name: zone.name,
        hashValue: 0,
        zoneTypeRef: zone.zoneTypeRef,
        isNewRecord: zone.isNewRecord,
        isMarkedForDelete: zone.isMarkedForDelete
      };
    } else {
      this.assetService.selectedAsset.locationInformation.zoneRef = new ZoneRef();
    }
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
    this.clearAssemblyCateogorySelection();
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
    this.clearAssemblyCateogorySelection();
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

  private clearAssemblyCateogorySelection(): void {
    this.assetService.selectedAsset.assemblyCategoryRef = new AssemblyCategoryRef();
    this.selectedAssemblyCategoryOption = null;
    this.assetService.assemblyCategories = [];
    this.assetService.assemblyCategoryOptions = [];
  }

  private findNomenclatureRef(id: string): NomenclatureRef {
    const nomenclatureRef: NomenclatureRef = new NomenclatureRef();

    if (id) {
      const nomenclature: NomenclatureDetail = this.assetService.nomenclature.find(x => x.id === id);
      nomenclatureRef.id = id;
      nomenclatureRef.nomenclatureCode = nomenclature.nomenclatureCode;
      nomenclatureRef.nomenclatureText = nomenclature.nomenclatureText;
    }
    return nomenclatureRef;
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
}
