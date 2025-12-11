import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {AssetService} from '../../../../asset-management/services/asset.service';
import {RiskLevel} from '../../../../classification-request/models/risk-level.model';
import {Specialty} from '../../../../classification-request/models/specialty.model';
import {Accountability} from '../../../../classification-request/models/accountability.model';
import {takeUntil, tap} from 'rxjs/operators';
import {NomenclatureDetailsService} from '../../services/nomenclature-details.service';
import {RouteConstants} from '@lc-constants/*';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {NomenclatureClassNameRef} from '../../models/nomenclature-class-name-ref.model';
import {Nomenclature} from '../../models/nomenclature.model';
import {ModalityRef} from '../../../../modality/models/modality-ref.model';

@Component({
  selector: 'lc-new-nomenclature',
  templateUrl: './new-nomenclature.component.html',
  styleUrls: []
})
export class NewNomenclatureComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('newNomenclatureForm') public newNomenclatureForm: NgForm;
  public nomenclature: Nomenclature;

  public riskLevels: Array<RiskLevel> = [];
  public loadingRiskLevels: boolean = false;
  public specialtyCodes: Array<Specialty> = [];
  public selectedSpecialtyCode: Specialty = new Specialty();
  public loadingSpecialtyCodes: boolean = false;
  public accountabilityCodes: Array<Accountability> = [];
  public loadingAccountabilityCodes: boolean = false;
  public loadingNomenclatureClassName: boolean = false;
  public nomenclatureClassNames: Array<NomenclatureClassNameRef> = [];
  public modalityRefOptions: Array<ModalityRef> = [];
  public loadingModalityOptions: boolean = false;

  constructor(public nomenclatureDetailsService: NomenclatureDetailsService,
              public assetService: AssetService,
              public navigationService: StateNavigationService,
              public notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit(): void {
    this.nomenclature = new Nomenclature();
    this.nomenclature.assetType = this.assetService.MEDICAL_EQUIPMENT;
    this.loadModalityOptions();
    this.loadAccountabilityCodes();
    this.loadRiskLevels();
    this.loadSpecialtyCodes();
    this.loadNomenclatureClassNames();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadModalityOptions(): void {
    this.loadingModalityOptions = true;
    this.nomenclatureDetailsService.getModalityRefs()
      .pipe(
        tap(_ => this.loadingModalityOptions = false)
      ).subscribe((results: Array<ModalityRef>) => {
      this.modalityRefOptions = results;
    });
  }

  public loadRiskLevels(): void {
    this.loadingRiskLevels = true;
    this.assetService.getRiskLevels()
      .pipe(tap(_ => this.loadingRiskLevels = false),
        takeUntil(this.destroy$))
      .subscribe((riskLevels) => {
        this.riskLevels = riskLevels;
      });
  }

  public loadSpecialtyCodes(): void {
    this.loadingSpecialtyCodes = true;
    this.nomenclatureDetailsService.getSpecialties()
      .pipe(tap(_ => this.loadingSpecialtyCodes = false),
        takeUntil(this.destroy$))
      .subscribe((specialtyCodes) => {
        this.specialtyCodes = specialtyCodes;
      });
  }

  public loadAccountabilityCodes(): void {
    this.loadingAccountabilityCodes = true;
    this.nomenclatureDetailsService.getAccountableCodes()
      .pipe(tap(_ => this.loadingAccountabilityCodes = false),
        takeUntil(this.destroy$))
      .subscribe((accountabilityCodes) => {
        this.accountabilityCodes = accountabilityCodes;
      });
  }

  public loadNomenclatureClassNames(): void {
    this.loadingNomenclatureClassName = true;
    this.nomenclatureDetailsService.getNomenclatureClassNames()
      .pipe(tap(_ => this.loadingNomenclatureClassName = false),
        takeUntil(this.destroy$))
      .subscribe(records => {
        this.nomenclatureClassNames = this.utilService.sortByName(records, 'code');
        this.nomenclatureClassNames.forEach(record => {
          record.codeText = record.code + ' - ' + record.text;
        });
      });
  }

  public onGoBack(): void {
    this.navigationService.back();
  }

  public save(): void {
    if (this.newNomenclatureForm.valid) {
      this.nomenclatureDetailsService.createNomenclature(this.nomenclature)
        .pipe(takeUntil(this.destroy$))
        .subscribe(record => {
          this.notificationService.successMsg('Nomenclature created');
          this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_NOMENCLATURE_DETAILS, {id: record.id});
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newNomenclatureForm));
    }
  }

  public onSpecialtyCodeChange(specialty: Specialty[]): void {
    if (specialty) {
      this.nomenclature.specialtyRefs = specialty;
    } else {
      this.nomenclature.specialtyRefs = [];
    }
  }

  public onAccountabilityChange(accountability: Accountability): void {
    if (accountability) {
      this.nomenclature.accountabilityCode = accountability.accountabilityCode;
      this.nomenclature.accountabilityDescription = accountability.accountabilityDescription;
    } else {
      this.nomenclature.accountabilityCode = '';
      this.nomenclature.accountabilityDescription = '';
    }
  }

  public onRiskLevelChange(riskLevel: RiskLevel): void {
    if (riskLevel) {
      this.nomenclature.riskLevel = riskLevel.name;
      this.nomenclature.riskLevelCode = riskLevel.code; // TODO: Remove this after HTM refactors to use enum
    } else {
      this.nomenclature.riskLevel = null;
      this.nomenclature.riskLevelCode = null; // TODO: Remove this after HTM refactors to use enum
    }
  }

  public onNomenclatureClassNameChange(nomenclatureClassNameRef: NomenclatureClassNameRef): void {
    if (nomenclatureClassNameRef) {
      this.nomenclature.nomenclatureClassNameRef = nomenclatureClassNameRef;
    } else {
      this.nomenclature.nomenclatureClassNameRef = new NomenclatureClassNameRef();
    }
  }

}
