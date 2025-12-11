import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {UserProfile} from '@lc-app-models';
import {ModalityRef} from '../../../../modality/models/modality-ref.model';
import {Consultant} from '../../../models/consultant.model';
import {ConsultantApiService} from '../../../services/consultant-api.service';
import { ConsultantService } from '../../../services/consultant.service';
import { RouteConsultantConstants } from '../../../constants/route-consultant.constants';
import {ConsultantDropdownOption} from '../../../models/consultant-dropdown-option.model';
import {ElementConsultantConstants} from '../../../constants/element-consultant.constants';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-consultant-edit',
  templateUrl: './consultant-edit.component.html',
  styleUrls: []
})
export class ConsultantEditComponent implements OnInit , OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  @Input() public newConsultant: boolean = false;
  @Input() public consultant: Consultant = new Consultant();
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public updateConsultant: EventEmitter<Consultant> = new EventEmitter<Consultant>();

  public editConsultant: Consultant = new Consultant();
  public hasEditPermission: boolean = false;

  @ViewChild('editConsultantForm') public editConsultantForm: NgForm;

  public consultantProfileOptions$: Observable<ConsultantDropdownOption[]> = new Observable<ConsultantDropdownOption[]>();
  public loadingConsultantOptions: boolean = false;

  public modalityOptions$: Observable<ModalityRef[]> = new Observable<ModalityRef[]>();
  public loadingModalityOptions: boolean = false;

  constructor(private consultantApiService: ConsultantApiService,
              public consultantService: ConsultantService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private utilService: UtilService) { }

  public ngOnInit(): void {
    this.hasEditPermission = this.permissionService.checkElements(ElementConsultantConstants.CONSULTANT_EDIT);
    this.consultantProfileOptions$ = this.loadConsultantProfileOptions();
    this.modalityOptions$ = this.loadModalityOptions();
    this.editConsultant = new Consultant(this.consultant);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadConsultantProfileOptions(): Observable<ConsultantDropdownOption[]> {
    if (!this.hasEditPermission) {
      return;
    }
    this.loadingConsultantOptions = true;
    return this.consultantApiService.getPotentialConsultantUserProfiles().pipe(
      map((results: UserProfile[]) => {
        let dropdownOpts: ConsultantDropdownOption[] = [];
        if (!this.utilService.isArrayNullOrEmpty(results)) {
          dropdownOpts = this.consultantService.buildConsultantDropdownOptions(results);
        }

        // Add profile that belongs to current consultant
        if (!this.newConsultant && dropdownOpts.filter(opt => opt.id === this.editConsultant.userProfileRef.id).length < 1) {
          dropdownOpts.push(new ConsultantDropdownOption({
            id: this.editConsultant.userProfileRef.id,
            email: this.editConsultant.email,
            phoneNumber: this.editConsultant.phoneNumber,
            fullName: this.editConsultant.userProfileRef.fullName
          }));
        }
        return dropdownOpts;
      }),
      finalize(() => this.loadingConsultantOptions = false));
  }

  public loadModalityOptions(): Observable<ModalityRef[]> {
    if (!this.hasEditPermission) {
      return;
    }

    this.loadingModalityOptions = true;
    return this.consultantApiService.getModalityRefs().pipe(
      map((results: ModalityRef[]) => {
        if (!this.newConsultant && !this.utilService.isArrayNullOrEmpty(this.consultant.modalityRefs)) {
          // Add modalities that belong to current consultant
          results = results.concat(this.consultant.modalityRefs);

          // Filter out dupes
          results = results.filter((ref, index, array) => array.findIndex(t => t.id === ref.id) === index);
        }
        return this.utilService.sortByName(results, 'name');
      }),
      finalize(() => this.loadingModalityOptions = false));
  }

  public setNameAndContactFields(selectedConsultantProfile: ConsultantDropdownOption): void {
    this.editConsultant = this.consultantService.setNameAndContactFields(selectedConsultantProfile, this.editConsultant);
  }

  public save(): void {
    if (this.editConsultantForm.valid) {
      if (this.newConsultant) {
        this.consultantApiService.createConsultant(this.editConsultant)
          .pipe(takeUntil(this.destroy$))
          .subscribe((consultant: Consultant) => {
            this.notificationService.successMsg('Consultant created');
            this.consultantService.refreshConsultantSearch$.next(true);
            this.editChange.emit(false);
            this.navigationService.navigateToStateWithDataParameters(RouteConsultantConstants.CONSULTANT_DETAILS, {id: consultant.id});
          });
      } else {
        this.consultantApiService.saveConsultant(this.editConsultant)
          .pipe(takeUntil(this.destroy$))
          .subscribe((consultant: Consultant) => {
            this.notificationService.successMsg('Consultant saved');
            this.consultantService.refreshConsultantSearch$.next(true);
            this.editChange.emit(false);
            this.updateConsultant.emit(consultant);
          });
      }
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editConsultantForm));
    }
  }

  public cancel(): void {
    this.editConsultant = new Consultant(this.consultant);
    this.editChange.emit(false);
  }

}
