import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {Accountability} from '../../models/accountability.model';
import {RiskLevel} from '../../models/risk-level.model';
import {Subject} from 'rxjs';
import {finalize, map, takeUntil, tap} from 'rxjs/operators';
import {Specialty} from '../../models/specialty.model';
import {AssetService} from '../../../asset-management/services/asset.service';
import {NomenclatureClassNameRef} from '../../../classification/nomenclature/models/nomenclature-class-name-ref.model';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {NgForm} from '@angular/forms';
import {ClassificationRequestStatus} from '../../models/classification-request-status.enum';
import {NomenclatureRequest} from '../../models/nomenclature-request.model';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';

@Component({
  selector: 'lc-nomenclature-request-details',
  templateUrl: './nomenclature-request-details.component.html'
})
export class NomenclatureRequestDetailsComponent implements OnInit, OnDestroy {
  @Input() public isEditDisabled: boolean = false;
  @Output() public editing: EventEmitter<string> = new EventEmitter<string>();

  public readOnlyMode: boolean = false;
  public createNew: boolean = false;
  public showRejected: boolean = false;
  public showAccepted: boolean = false;
  public showCancelled: boolean = false;
  public isSiteOwned: boolean = false;

  public accountabilityOptions: Array<Accountability> = [];
  public specialtyCodeOptions: Array<Specialty> = [];
  public nomenclatureClassNameOptions: Array<NomenclatureClassNameRef> = [];
  public riskLevelOptions: Array<RiskLevel> = [];

  public loadingRiskLevelOptions: boolean = false;
  public loadingSpecialtyCodeOptions: boolean = false;
  public loadingAccountabilityOptions: boolean = false;
  public loadingClassNameOptions: boolean = false;
  public selectedAccountability: Accountability = new Accountability();
  public selectedRiskLevel: RiskLevel = new RiskLevel();

  public nomenclatureRequestCopy: NomenclatureRequest;

  @ViewChild('editNomenclatureForm') public editNomenclatureForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public classificationRequestService: ClassificationRequestService,
              private assetService: AssetService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private nomenclatureDetailsService: NomenclatureDetailsService,
              private classificationRequestApiService: ClassificationRequestApiService) { }

  public ngOnInit(): void {
    if (this.utilService.isStringNullOrEmpty(this.classificationRequestService.selectedNomenclatureRequest.id)) {
      this.createNew = true;
    } else if (this.classificationRequestService.selectedNomenclatureRequest.status !== ClassificationRequestStatus.SUBMITTED_FOR_REVIEW
      && this.classificationRequestService.selectedNomenclatureRequest.status !== ClassificationRequestStatus.REWORK) {
      this.readOnlyMode = true;
    }

    if (this.classificationRequestService.selectedNomenclatureRequest.status === ClassificationRequestStatus.ACCEPTED) {
      this.showAccepted = true;
    } else if (this.classificationRequestService.selectedNomenclatureRequest.status === ClassificationRequestStatus.CANCELLED) {
      this.showCancelled = true;
    } else if (this.classificationRequestService.selectedNomenclatureRequest.status === ClassificationRequestStatus.REJECTED) {
      this.showRejected = true;
    }

    this.loadAccountabilityOptions();
    this.loadSpecialtyCodeOptions();
    this.loadClassNameOptions();
    this.loadRiskLevelOptions();
    this.checkIfSiteOwned();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadAccountabilityOptions(): void {
    this.loadingAccountabilityOptions = true;
    this.nomenclatureDetailsService.getAccountableCodes()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingAccountabilityOptions = false)
      ).subscribe((results: Array<Accountability>) => {
      this.accountabilityOptions = results;
      this.selectedAccountability = this.accountabilityOptions
        .find(x => x.accountabilityCode === this.classificationRequestService.selectedNomenclatureRequest.accountabilityCode);
    });
  }

  private loadRiskLevelOptions(): void {
    this.loadingAccountabilityOptions = true;
    this.assetService.getRiskLevels()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingRiskLevelOptions = false)
      ).subscribe((results: Array<RiskLevel>) => {
      this.riskLevelOptions = results;
      this.selectedRiskLevel = this.riskLevelOptions
        .find(x => x.name === this.classificationRequestService.selectedNomenclatureRequest.riskLevel);
    });
  }

  private loadSpecialtyCodeOptions(): void {
    this.loadingSpecialtyCodeOptions = true;
    this.nomenclatureDetailsService.getSpecialties()
      .pipe(
        takeUntil(this.destroy$),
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
        takeUntil(this.destroy$),
        finalize(() => this.loadingClassNameOptions = false)
      ).subscribe((results: Array<NomenclatureClassNameRef>) => {
      this.nomenclatureClassNameOptions = results;
    });
  }

  public editInformation(): void {
    this.editing.emit('information');
    this.classificationRequestService.isEditingRequestDetails = true;
    this.nomenclatureRequestCopy = this.utilService.deepCopy(this.classificationRequestService.selectedNomenclatureRequest);
  }

  public saveInformation(): void {
    if (this.editNomenclatureForm.valid) {
      this.classificationRequestService.saveNomenclatureRequest(
        this.classificationRequestService.selectedNomenclatureRequest)
        .pipe(
          tap(_ => this.editing.emit(null)),
          takeUntil(this.destroy$),
          finalize(() => {
            this.classificationRequestService.isEditingRequestDetails = false;
            this.getNomenclatureRequestById(this.classificationRequestService.selectedNomenclatureRequest.id);
          })
        )
        .subscribe(() => {
          this.notificationService.successMsg('Nomenclature Information saved');
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editNomenclatureForm));
    }
  }

  public getNomenclatureRequestById(id: string): void {
    this.classificationRequestApiService.getNomenclatureRequestById(id)
      .pipe(
        map((data: NomenclatureRequest) => new NomenclatureRequest(data)),
        takeUntil(this.destroy$)
      )
      .subscribe((data: NomenclatureRequest) => {
        this.classificationRequestService.setSelectedNomenclatureRequest(data);
      });
  }

  public cancelEdit(): void {
    this.editing.emit(null);
    this.classificationRequestService.isEditingRequestDetails = false;
    this.classificationRequestService.selectedNomenclatureRequest = this.utilService.deepCopy(this.nomenclatureRequestCopy);
  }

  public accountabilityChange(accountability: Accountability): void {
    if (accountability != null) {
      this.classificationRequestService.selectedNomenclatureRequest.accountabilityCode = accountability.accountabilityCode;
      this.classificationRequestService.selectedNomenclatureRequest.accountabilityDescription = accountability.accountabilityDescription;
    } else {
      this.classificationRequestService.selectedNomenclatureRequest.accountabilityCode = '';
      this.classificationRequestService.selectedNomenclatureRequest.accountabilityDescription = '';
    }
  }

  public riskLevelChange(riskLevel: RiskLevel): void {
    if (riskLevel != null) {
      this.classificationRequestService.selectedNomenclatureRequest.riskLevel = riskLevel.name;
    } else {
      this.classificationRequestService.selectedNomenclatureRequest.riskLevel = null;
    }
  }

  private checkIfSiteOwned() {
    this.isSiteOwned = this.classificationRequestService.selectedNomenclatureRequest.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }
}
