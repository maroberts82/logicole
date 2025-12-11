import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {Custodian} from '../../models/custodian.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {CustodianApiService} from '../../services/custodian-api.service';
import {RouteCustodianConstants} from '../../constants/route-custodian.constants';
import {CustodianDropdownOption} from '../../models/custodian-dropdown-option.model';
import {OrganizationRef, UserProfile} from '@lc-app-models';
import {CustodianService} from '../../services/custodian.service';

@Component({
  selector: 'lc-custodian-new',
  templateUrl: './custodian-new.component.html'
})
export class CustodianNewComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public custodian: Custodian = new Custodian();

  public custodianProfileOptions: CustodianDropdownOption[] = [];
  public isLoadingCustodianOptions: boolean = false;

  public customerOptions: OrganizationRef[] = [];
  public isLoadingCustomerOptions: boolean = false;

  @ViewChild('createCustodianForm') public createCustodianForm: NgForm;

  constructor(private custodianApiService: CustodianApiService,
              private custodianService: CustodianService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit(): void {
    this.loadCustodianUserList();
    this.loadCustomerList();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadCustodianUserList(): void {
    this.isLoadingCustodianOptions = true;
    this.custodianApiService.getPotentialCustodianUserProfiles()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.isLoadingCustodianOptions = false; })
      ).subscribe((custodians: UserProfile[]) => {
      if (!this.utilService.isArrayNullOrEmpty(custodians)) {
        this.custodianProfileOptions = this.custodianService.buildCustodianDropdownOptions(custodians);
      } else {
        this.custodianProfileOptions = [];
      }
    });
  }

  public loadCustomerList(): void {
    this.isLoadingCustomerOptions = true;
    this.custodianApiService.getCustomersWithoutCustodianAtOrg()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.isLoadingCustomerOptions = false; })
      ).subscribe((customers: OrganizationRef[]) => {
      if (!this.utilService.isArrayNullOrEmpty(customers)) {
        this.customerOptions = customers;
      } else {
        this.customerOptions = [];
      }
    });
  }

  public save(): void {
    if (this.createCustodianForm.valid) {
      this.custodianApiService.createCustodian(this.custodian)
        .pipe(takeUntil(this.destroy$))
        .subscribe((custodian: Custodian) => {
          this.custodianService.refreshCustodianList$.next(true);
          this.notificationService.successMsg('Custodian created');
          this.navigationService.navigateToStateWithDataParameters(RouteCustodianConstants.CUSTODIAN_DETAILS, {id: custodian.id});
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.createCustodianForm));
    }

  }

  public setNameAndContactFields(selectedCustodianProfile: CustodianDropdownOption): void {
    this.custodian = this.custodianService.setNameAndContactFields(selectedCustodianProfile, this.custodian);
  }

  public setCustomerFields(customer: OrganizationRef): void {
    if (customer) {
      this.custodian.customerRef = customer;
    } else {
      this.custodian.customerRef = new OrganizationRef();
    }
  }

  public back(): void {
    this.navigationService.back();
  }

}
