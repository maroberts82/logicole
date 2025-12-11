import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Nomenclature} from '../../../models/nomenclature.model';
import {RiskLevel} from '../../../../../classification-request/models/risk-level.model';
import {Specialty} from '../../../../../classification-request/models/specialty.model';
import {Subject} from 'rxjs';
import {Accountability} from '../../../../../classification-request/models/accountability.model';
import {NomenclatureDetailsService} from '../../../services/nomenclature-details.service';
import {AssetService} from '../../../../../asset-management/services/asset.service';
import {finalize, map, takeUntil, tap} from 'rxjs/operators';
import {NomenclatureClassNameRef} from '../../../models/nomenclature-class-name-ref.model';
import {UtilService} from '../../../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {NomenclatureSearchService} from '../../../services/nomenclature-search.service';
import {ModalityRef} from '../../../../../modality/models/modality-ref.model';

@Component({
  selector: 'nomenclature-detail-main-card-edit',
  templateUrl: './edit.component.html',
  styles: [
  ]
})
export class NomenclatureDetailMainCardEditComponent implements OnInit, OnDestroy {
  @Input() public nomenclature: Nomenclature;
  @Input() public riskLevelOptions: Array<RiskLevel>;
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public updatedNomenclature: EventEmitter<Nomenclature> = new EventEmitter<Nomenclature>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public editNomenclature: Nomenclature = new Nomenclature();

  public accountabilityOptions: Array<Accountability> = [];
  public specialtyCodeOptions: Array<Specialty> = [];
  public nomenclatureClassNameOptions: Array<NomenclatureClassNameRef> = [];
  public modalityRefOptions: Array<ModalityRef> = [];

  public loadingRiskLevelOptions: boolean = false;
  public loadingSpecialtyCodeOptions: boolean = false;
  public loadingAccountabilityOptions: boolean = false;
  public loadingClassNameOptions: boolean = false;
  public loadingModalityOptions: boolean = false;

  public selectedAccountability: Accountability = new Accountability();
  public selectedRiskLevel: RiskLevel = new RiskLevel();

  @ViewChild('editNomenclatureForm') public editNomenclatureForm: NgForm;

  constructor(public nomenclatureDetailsService: NomenclatureDetailsService,
              public nomenclatureSearchService: NomenclatureSearchService,
              public assetService: AssetService,
              public notificationService: NotificationService,
              public utilService: UtilService) { }

  public ngOnInit(): void {
    this.editNomenclature = new Nomenclature(this.nomenclature);
    this.loadModalityOptions();
    this.loadSpecialtyCodeOptions();
    this.loadAccountabilityOptions();
    this.loadClassNameOptions();
    this.selectedRiskLevel = this.riskLevelOptions.find(x => x.name === this.editNomenclature.riskLevel);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadAccountabilityOptions(): void {
    this.loadingAccountabilityOptions = true;
    this.nomenclatureDetailsService.getAccountableCodes()
      .pipe(
        finalize(() => this.loadingAccountabilityOptions = false)
      ).subscribe((results: Array<Accountability>) => {
        this.accountabilityOptions = results;
        this.selectedAccountability = this.accountabilityOptions
          .find(x => x.accountabilityCode === this.editNomenclature.accountabilityCode);
      });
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

  private loadSpecialtyCodeOptions(): void {
    this.loadingSpecialtyCodeOptions = true;
    this.nomenclatureDetailsService.getSpecialties()
      .pipe(
        finalize(() => this.loadingSpecialtyCodeOptions = false)
      ).subscribe((results: Array<Specialty>) => {
        this.specialtyCodeOptions = results;
      });
  }

  private loadClassNameOptions(): void {
    this.loadingSpecialtyCodeOptions = true;
    this.nomenclatureDetailsService.getNomenclatureClassNames()
      .pipe(
        map((results: Array<NomenclatureClassNameRef>) => {
          const sortedResults = this.utilService.sortByName(results, 'code');
          return sortedResults.map(x => new NomenclatureClassNameRef(x));
        }),
        finalize(() => this.loadingClassNameOptions = false)
      ).subscribe((results: Array<NomenclatureClassNameRef>) => {
        this.nomenclatureClassNameOptions = results;
      });
  }

  public accountabilityChange(accountability: Accountability): void {
    this.editNomenclature.accountabilityCode = accountability.accountabilityCode;
    this.editNomenclature.accountabilityDescription = accountability.accountabilityDescription;
  }

  public riskLevelChange(riskLevel: RiskLevel): void {
    this.editNomenclature.riskLevel = riskLevel.name;
    this.editNomenclature.riskLevelCode = riskLevel.code; // TODO: Remove this after HTM refactors to use enum
  }

  public saveNomenclatureData(nomenclature: Nomenclature): void {
    if (this.editNomenclatureForm.valid) {
      this.nomenclatureDetailsService.saveNomenclatureRecord(nomenclature)
        .pipe(
          takeUntil(this.destroy$),
          tap((result: Nomenclature) => {
            this.nomenclatureSearchService.refreshNomenclatureSearch$.next(true);
            this.editChange.emit(false);
            this.updatedNomenclature.emit(result);
          })
        ).subscribe();
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editNomenclatureForm));
    }
  }

  public cancelNomenclatureEdit(): void {
    this.editNomenclature = new Nomenclature(this.nomenclature);
    this.editChange.emit(false);
  }

}
