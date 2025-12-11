import {Component, OnInit, ViewChild} from '@angular/core';
import {AllowanceItemImport} from '../../models/allowance-item-import.model';
import {AllowanceImport} from '../../models/allowance-import.model';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {NgForm} from '@angular/forms';
import {takeUntil, tap} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {CriticalCode} from '../../models/critical-code.model';
import {TextValue} from '../../../../models/text-value.model';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {AllowanceUploadApiService} from '../../services/allowance-upload-api.service';
import {AssociatedOrganization} from '../../models/associated-organization.model';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-assemblage-allowance-upload-correction',
  templateUrl: './assemblage-allowance-upload-correction.component.html'
})
export class AssemblageAllowanceUploadCorrectionComponent implements OnInit {

  @ViewChild('allowanceImportForm') public allowanceImportForm: NgForm;

  private transitionParams: any;

  private milServiceId: string;

  public allowanceImport: AllowanceImport;
  public allowanceItemImport: AllowanceItemImport;

  public typeOptions: TextValue[] = [];

  public loadingAssociatedOrganization: boolean = false;
  public associatedOrganizations: AssociatedOrganization[];
  public associatedOrganizationOptions: TextValue[] = [];
  public associatedOrganizationLookupMap: Map<String, String> = new Map<String, String>();

  public loadingCriticalCodes: boolean = false;
  public criticalCodes: CriticalCode[];
  public criticalCodeOptions: TextValue[] = [];
  public criticalCodeLookupMap: Map<String, String> = new Map<String, String>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              private transition: Transition,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public assemblageApiService: AssemblageApiService,
              public allowanceUploadApiService: AllowanceUploadApiService,
              public assemblageLookupApiService: AssemblageLookupApiService) { }

  public ngOnInit() {

    this.transitionParams = this.transition.params();

    if (this.transitionParams) {
      const options = ['Standard', 'Non-Standard'];
      for (let i = 0; i < options.length; i++) {
        const option = new TextValue();
        option.text = options[i];
        option.value = options[i];
        this.typeOptions.push(option);
      }

      if (this.transitionParams.allowanceImport) {
        this.allowanceImport = this.transitionParams.allowanceImport;
        this.loadAssociatedOrganizations();
        this.loadMilServiceId();
      }

      if (this.transitionParams.allowanceItemImport) {
        this.allowanceItemImport = this.transitionParams.allowanceItemImport;
        this.loadCriticalCodes();
      }
    }
  }

  public save(): void {

    if (this.allowanceImport) {
      this.saveAllowanceImport();
    }

    if (this.allowanceItemImport) {
      this.saveAllowanceItemImport();
    }
  }

  private saveAllowanceImport(): void {

      if (this.isAllowanceImportValid()) {
        this.allowanceImport.processingStatus = 'Imported';
        this.allowanceImport.assemblage =
          this.allowanceImport.identifier.concat(' ').concat(
            this.allowanceImport.increment).concat(' ').concat(
            this.allowanceImport.subAssemblage);
        this.allowanceImport.errors = [];
        this.allowanceUploadApiService.updateAllowanceImport(this.allowanceImport)
          .pipe(takeUntil(this.destroy$))
          .subscribe(
            () => {
              this.notificationService.successMsg('File updated');
              this.stateNavigationService.navigateToState(RouteAssemblageConstants.ASSEMBLAGE_ALLOWANCE_UPLOAD);
            },
            () => { this.notificationService.errorMsg('File could not be updated'); }
          );
      }
    }

  private saveAllowanceItemImport(): void {

    if (this.isAllowanceItemImportValid()) {
      this.allowanceItemImport.processingStatus = 'Imported';
      this.allowanceItemImport.errors = [];
      this.allowanceUploadApiService.updateAllowanceItemImport(this.allowanceItemImport)
        .pipe(takeUntil(this.destroy$))
        .subscribe(
          () => {
            this.notificationService.successMsg('File updated');
            this.stateNavigationService.navigateToState(RouteAssemblageConstants.ASSEMBLAGE_ALLOWANCE_UPLOAD);
          },
          () => {
            this.notificationService.errorMsg('File could not be updated');
          }
        );
    }
  }

  private isAllowanceImportValid() {
    let valid: boolean = true;

    if (this.allowanceImportForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.allowanceImportForm));
      valid = false;
    }

    if (this.milServiceId !== this.allowanceImport.associatedOrganization) {
      if (!(this.allowanceImport.associatedOrganization === 'DF' && this.milServiceId === 'AF')) {
        this.notificationService.errorMsg('Your user does not have access to upload files for the selected Associated Organization');
        valid = false;
      }
    }

    return valid;
  }

  private isAllowanceItemImportValid() {
    let valid: boolean = true;

    if (this.allowanceImportForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.allowanceImportForm));
      valid = false;
    }

    if (+this.allowanceItemImport.criticalQuantity > +this.allowanceItemImport.minimumQuantityAllowance) {
        this.notificationService.errorMsg('Critical Quantity cannot be greater than Allow Quantity.');
        valid = false;
    }

    return valid;
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public loadAssociatedOrganizations() {
    this.loadingAssociatedOrganization = true;
    this.assemblageLookupApiService.getAssociatedOrganizationRefs()
      .pipe(tap(() => this.loadingAssociatedOrganization = false),
        takeUntil(this.destroy$))
      .subscribe((associatedOrganization: Array<AssociatedOrganization>) => {
        if (associatedOrganization) {
          this.associatedOrganizations = this.utilService.sortByName(associatedOrganization, 'code');
          this.associatedOrganizationOptions = this.associatedOrganizations.map(type => {
            this.associatedOrganizationLookupMap.set(type.code, type.name);
            return {
              text: type.code.concat(' - ').concat(type.name),
              value: type.code
            };
          });
        }
      });
  }

  public loadMilServiceId() {
    this.assemblageApiService.getCurrentUserOrgMilServiceId()
      .pipe(takeUntil(this.destroy$))
      .subscribe(milServiceId => {
        this.milServiceId = milServiceId;
      });
  }

  public loadCriticalCodes() {
    this.loadingCriticalCodes = true;
    this.assemblageLookupApiService.getCriticalCodes()
      .pipe(tap(() => this.loadingCriticalCodes = false),
        takeUntil(this.destroy$))
      .subscribe((criticalCode: Array<CriticalCode>) => {
        if (criticalCode) {
          this.criticalCodes = this.utilService.sortByName(criticalCode, 'code');
          this.criticalCodeOptions = this.criticalCodes.map(cc => {
            this.criticalCodeLookupMap.set(cc.code, cc.description);
            return {
              text: cc.code + ' - ' + cc.description,
              value: cc.code
            };
          });
        }
      });
  }
}
