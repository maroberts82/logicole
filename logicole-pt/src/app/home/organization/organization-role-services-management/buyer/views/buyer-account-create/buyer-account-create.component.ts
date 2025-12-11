import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {BuyerService} from '../../services/buyer.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {OrganizationService} from '../../../../services/organization.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {RouteConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {Organization} from '@lc-app-models';
import {CartService} from '../../../../../order/cart/services/cart.service';
import {AdviceCode} from '../../../../../order/cart/models/advice-code.model';
import {DemandCode} from '../../../../../order/cart/models/demand-code.model';

@Component({
  selector: 'lc-buyer-account-create',
  templateUrl: './buyer-account-create.component.html'
})
export class BuyerAccountCreateComponent implements OnInit, OnDestroy {
  public adviceCodes: Array<AdviceCode> = [];
  public demandCodes: Array<DemandCode> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();
  @ViewChild('newCustomerAccountForm') public newCustomerAccountForm: NgForm;

  constructor(private logger: LoggerService,
              public buyerService: BuyerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private organizationService: OrganizationService,
              public cartService: CartService) {
  }

  public ngOnInit() {
    this.organizationService.orgToFind = '';
    this.organizationService.orgsFound = new Array<Organization>();
    this.getCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public saveBuyer() {
    if (this.isFormValid(this.newCustomerAccountForm)) {
      this.buyerService.saveNew(this.destroy$);
      this.goBack();
    }
  }

  public goBack() {
    this.navigationService.navigateToState(RouteConstants.ORGANIZATION_SERVICES, true);
  }

  public onOrgFound($event) {
    const orgFoundId = $event;
    if (orgFoundId) {
      this.organizationService.getOrganization(orgFoundId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(org => {
          this.buyerService.currentBuyer.organizationRef = this.organizationService.getOrganizationRefFromOrg(org);
          this.buyerService.currentBuyer.description = this.buyerService.currentBuyer.organizationRef.name;
          this.buyerService.currentBuyer.name = this.buyerService.currentBuyer.organizationRef.organizationIdentifier;
          this.buyerService.currentBuyer.isCostCenterRequired = false;
          if (org.milServiceId && org.milServiceId === 'DA') {
            this.buyerService.currentBuyer.isCostCenterRequired = true;
          }
        });
    }
  }

  public compareCode(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }

  private getCodes() {
    this.getAdviceCodes();
    this.getDemandCodes();
  }

  private getAdviceCodes(){
    this.cartService.getAdviceCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.adviceCodes = result;
        this.buyerService.currentBuyer.adviceCodeRef = this.adviceCodes.find(adviceCode => adviceCode.code === '2D');
      });
  }

  private getDemandCodes(){
    this.cartService.getDemandCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.demandCodes = result;
        this.buyerService.currentBuyer.demandCodeRef = this.demandCodes.find(demandCode => demandCode.code === 'N');
      });
  }

  private isFormValid(form: NgForm): boolean {
    if (!this.buyerService.currentBuyer.organizationRef.id) {
      this.notificationService.errorMsg('Please select an Organization');
      return false;
    } else if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }
}
