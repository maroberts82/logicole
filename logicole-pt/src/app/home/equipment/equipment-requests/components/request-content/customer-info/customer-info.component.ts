import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RequestService} from '../../../services/request.service';
import {LoggerService, LoginService} from '@lc-services/*';
import {RequestApiService} from '../../../services/request-api.service';
import {CurrentUserProfile, Customer, Organization, OrganizationRef, Person} from '@lc-app-models';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-customer-info',
  templateUrl: './customer-info.component.html'
})
export class CustomerInfoComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private currentUser: CurrentUserProfile;
  public siteNerCustomers: Customer[];
  public customerIdAndName: string;
  public isLoadingSiteNerCustomers: boolean = false;

  @ViewChild('customerInfoForm', { static: true }) public customerInfoForm: NgForm;

  constructor(private arraySortPipe: ArraySortPipePipe,
              private logger: LoggerService,
              private loginService: LoginService,
              private requestApiService: RequestApiService,
              public requestService: RequestService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.currentUser = this.loginService.getCurrentUser();
    this.subscribeToBuildRequestRefresh();
    this.subscribeToFormChanges();
    this.setInitFields();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToBuildRequestRefresh(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.requestService.buildRequest$,
      this.refreshCustomerInfoComponent.bind(this)
    );
  }

  public subscribeToFormChanges(): void {
    this.customerInfoForm.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.verifyCustomerForm();
      });
  }

  public refreshCustomerInfoComponent(): void {
    this.setInitFields();
  }

  public setInitFields(): void {
    this.requestService.customerInfoForm = this.customerInfoForm;
    this.loadSiteNerCustomers();
    if (this.requestService.request.requestInformation.customer) {
      this.customerIdAndName = new Customer(this.requestService.request.requestInformation.customer).customerIdAndName;
    } else {
      this.customerIdAndName = null;
    }
  }

  public verifyCustomerForm(): void {
    setTimeout(() => {
      this.requestService.verifyCustomerForm();
    });
  }

  public getRequestRequester(): Person {
    return this.requestService.request.requestInformation.requestor;
  }

  public getRequestOrganization(): OrganizationRef {
    return this.requestService.request.requestInformation.submitter.nodeRef;
  }

  private loadSiteNerCustomers(): void {
    if (this.currentUser.profile.currentNodeRef) {
      this.requestApiService.getNerCustomers()
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => { this.isLoadingSiteNerCustomers = false; })
        ).subscribe(customers => {
        this.siteNerCustomers = this.arraySortPipe.transform(customers.map(customer => new Customer(customer)), 'customerId');
        if (this.requestService.request &&
          this.requestService.request.requestInformation &&
          this.requestService.request.requestInformation.customer &&
          this.requestService.request.requestInformation.customer.id) {
          this.requestService.verifyRequest();
        }
      });
    } else {
      this.logger.warn('User is not associated with a organization');
    }
  }

  public setCustomer(customer: Customer): void {
    if (customer) {
      this.requestService.request.requestInformation.customer = customer;
      this.customerIdAndName = customer.customerIdAndName;
    } else {
      this.requestService.request.requestInformation.customer = null;
      this.customerIdAndName = null;
    }
  }
}
