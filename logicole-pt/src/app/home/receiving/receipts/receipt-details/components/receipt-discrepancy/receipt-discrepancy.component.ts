import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoginService, NotificationService} from '@lc-services/*';
import {forkJoin, iif, of, Subject} from 'rxjs';
import {Discrepancy} from '../../../../models/discrepancy.model';
import {ReceiptDetail} from '../../../../models/receipt-detail.model';
import {DiscrepancyDistribution} from '../../../../models/discrepancy-distribution.model';
import {ReceiptDiscrepancyDistributionTypes} from '../../../../enums/receipt-discrepancy-distribution-types.enum';
import {switchMap} from 'rxjs/operators';
import {ReceiptService} from '../../../services/receipt.service';
import {ReceiptDetailService} from '../../../services/receipt-detail-service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-receipt-discrepancy',
  templateUrl: './receipt-discrepancy.component.html'
})

export class ReceiptDiscrepancyComponent implements OnInit, OnDestroy {

  @Input() public receiptDetail: ReceiptDetail;
  @Input() public isNewReceiptDetail: boolean;

  @Input() public discrepancy: Discrepancy;
  @Input() public index: number;
  @ViewChild('discrepancyForm', { static: false }) public discrepancyForm: NgForm;

  protected destroy$: Subject<boolean> = new Subject<boolean>();
  public isEditingDiscrepancyInfo: boolean = false;
  public isCancelClicked: boolean = false;
  public readonly AT_FAULT_SHIPPER = 'Shipper';
  public readonly AT_FAULT_CARRIER = 'Carrier';

  constructor(public receiptService: ReceiptService,
              public notificationService: NotificationService,
              public receiptDetailService: ReceiptDetailService,
              public loginService: LoginService,
              private utilService: UtilService
             ) { }

  public ngOnInit(): void {
    if (this.discrepancy?.isNewRecord) {
      forkJoin([this.receiptService.getDiscrepancyActionCodes(),
        this.receiptService.getDiscrepancyCodes()]
      ).subscribe(([actionCodes, discrCodes]) => {
        this.receiptService.discrepancyActionCodes = actionCodes;
        this.receiptService.discrepancyCodes = discrCodes;
       });
    }
    this.initializeDiscrepancy();
  }

  private initializeDiscrepancy() {
    if (this.discrepancy.isNewRecord) {
      this.initializeNewDiscrepancy();
    } else {
      this.isEditingDiscrepancyInfo = false;
    }
  }
  private initializeNewDiscrepancy(){
    this.discrepancy.idForRemoval = this.index;
    this.isEditingDiscrepancyInfo = true;
    const distributionDetails: Array<DiscrepancyDistribution> = new Array<DiscrepancyDistribution>();
    const distributionTypes: Array<string> = Object.values(ReceiptDiscrepancyDistributionTypes);
    distributionTypes.forEach(dt => {
      const dd: DiscrepancyDistribution = new DiscrepancyDistribution();
      dd.quantity = 0;
      dd.addressee = dt;
      distributionDetails.push(dd);
    });
    this.discrepancy.atFault = this.AT_FAULT_SHIPPER;
    this.discrepancy.distributionDetail = distributionDetails;
    this.discrepancy.dueInQuantity = this.receiptDetailService.selectedReceipt?.dueIn?.quantity;
    this.discrepancy.createdBy =  this.loginService.getCurrentUser().profile.lastName + ', ' + this.loginService.getCurrentUser().profile.firstName;
    this.discrepancy.createdDate ? this.discrepancy.createdDate = this.discrepancy.createdDate : this.discrepancy.createdDate = new Date();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public save() {
    if (this.isFormValid(this.discrepancyForm)) {
      of(this.isNewReceiptDetail)
        .pipe(
          switchMap(whichToCall =>
            iif(() => this.isNewReceiptDetail,
              this.receiptDetailService.createReceiptDetail(this.receiptDetail),
              this.receiptDetailService.updateReceiptDetail(this.receiptDetail)
            )
          )
        ).subscribe(receiptDetail => {
        this.receiptDetailService.selectedReceiptDetail = receiptDetail;
        this.notificationService.successMsg('Receipt discrepancy information has been saved');
        this.receiptDetailService.enableAddDiscrepancyButton();
        this.receiptDetailService.alertDiscrepancyListThatReceiptDetailHasBeenSaved();
      });
    }
  }

  public cancelSaveDiscrepancy() {
    this.isCancelClicked = true;
    // remove the cancelled discrepancy
    this.receiptDetailService.selectedReceiptDetail.discrepancies = this.receiptDetailService.selectedReceiptDetail.discrepancies.filter(discr => discr.idForRemoval !== this.index);
    this.receiptDetailService.enableAddDiscrepancyButton();
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }
}
