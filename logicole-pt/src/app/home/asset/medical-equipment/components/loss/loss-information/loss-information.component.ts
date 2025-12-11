import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {LoggerService} from '@lc-logger-service';
import {delay, finalize, map} from 'rxjs/operators';
import {Observable, of} from 'rxjs';
import {TransactionReasonRef} from '../../../models/transaction-reason-ref.model';
import {UtilService} from '../../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {NotificationService} from '../../../../../../services/core';
import {SalesCodeType} from '../../../../../finance/models/sales-code-type.model';
import {MedicalEquipmentLossRequest} from '../../../models/medical-equipment-loss-request.model';

@Component({
  selector: 'medical-equipment-loss-information',
  templateUrl: './loss-information.component.html',
  styles: []
})
export class LossInformationComponent implements OnInit {
  @Input() public organization: OrganizationRef = new OrganizationRef();
  @Input() public medicalEquipmentLossRequest: MedicalEquipmentLossRequest = new MedicalEquipmentLossRequest();

  @ViewChild('lossInformationForm')
  public lossInformationForm: NgForm;

  private LOSS_TRANSACTION_CODE: string = 'ILE';

  public transactionReasonOptions$: Observable<Array<TransactionReasonRef>> = of([]);
  public formNumberOptions$: Observable<Array<string>> = of([]);
  public receivingAgencyOptions$: Observable<Array<SalesCodeType>> = of([]);
  public routingIdentifierCodeOptions$: Observable<Array<string>> = of([]);
  public dodaacOrganizationNameOptions$: Observable<Array<string>> = of([]);

  public loadingTransactionReasonOptions: boolean = false;
  public loadingFormNumberOptions: boolean = false;
  public loadingReceivingAgencyOptions: boolean = false;
  public loadingRoutingIdentifierCodeOptions: boolean = false;
  public loadingDodaacOrganizationNameOptions: boolean = false;

  public transactionReasonRef: TransactionReasonRef;
  public formNumber: string;
  public isTransportationRequired: boolean = false;
  public receivingAgency: SalesCodeType;
  public remarks: string = '';
  public routingIdentifierCode: string;
  public dodaacOrganizationName: string;

  public isShipToEnabled: boolean = false;

  constructor(private medicalEquipmentService: MedicalEquipmentService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private logger: LoggerService) { }

  public ngOnInit() {
    this.getTransactionReasonOptions();
    this.getFormNumberOptions();
    this.getReceivingAgencyOptions();
    this.getRoutingIdentifierCodeOptions();
    this.getDodaacOrganizationNameOptions();
    this.setLossFields();
  }

  private getTransactionReasonOptions(): void {
    this.loadingTransactionReasonOptions = true;
    this.transactionReasonOptions$ = this.medicalEquipmentService.getTransactionReasonsByCode(this.LOSS_TRANSACTION_CODE)
      .pipe(
        delay(0),
        map(result => this.utilService.sortResults(result, 'reasonText', true)),
        finalize(() => this.loadingTransactionReasonOptions = false)
      );
  }

  private getReceivingAgencyOptions(): void {
    this.loadingReceivingAgencyOptions = true;
    this.receivingAgencyOptions$ = this.medicalEquipmentService.getLossReceivingAgencies()
      .pipe(
        delay(0),
        map(result => this.utilService.sortResults(result, 'description', true)),
        finalize(() => this.loadingReceivingAgencyOptions = false)
      );
  }

  private getFormNumberOptions(): void {
    this.loadingFormNumberOptions = true;
    this.formNumberOptions$ = this.medicalEquipmentService.getLossFormNumbers()
      .pipe(
        delay(0),
        finalize(() => this.loadingFormNumberOptions = false)
      );
  }

  private getRoutingIdentifierCodeOptions(): void {
    this.loadingRoutingIdentifierCodeOptions = true;
    this.routingIdentifierCodeOptions$ = this.medicalEquipmentService.getRoutingIdentifierCodes()
      .pipe(
        delay(0),
        finalize(() => this.loadingRoutingIdentifierCodeOptions = false)
      );
  }

  private getDodaacOrganizationNameOptions(): void {
    this.loadingDodaacOrganizationNameOptions = true;
    this.dodaacOrganizationNameOptions$ = this.medicalEquipmentService.getDodaacOrganizationNames()
      .pipe(
        delay(0),
        finalize(() => this.loadingDodaacOrganizationNameOptions = false)
      );
  }

  private setLossFields(): void {
    if (this.medicalEquipmentLossRequest) {
      this.transactionReasonRef = this.medicalEquipmentLossRequest.transactionReasonRef;
      this.receivingAgency = this.medicalEquipmentLossRequest.receivingAgency;
      this.formNumber = this.medicalEquipmentLossRequest.formNumber;
      this.isTransportationRequired = this.medicalEquipmentLossRequest.isTransportationRequired;
      this.remarks = this.medicalEquipmentLossRequest.remarks;
      this.routingIdentifierCode = this.medicalEquipmentLossRequest.routingIdentifierCode;
      this.dodaacOrganizationName = this.medicalEquipmentLossRequest.dodaacOrganizationName;
      this.onTransactionReasonChange(this.transactionReasonRef);
    }
  }

  public onTransactionReasonChange(transactionReasonRef: TransactionReasonRef): void {
    this.isShipToEnabled = this.getShipToEnabledState(transactionReasonRef);
    if (!this.isShipToEnabled) {
      this.routingIdentifierCode = null;
      this.dodaacOrganizationName = null;
    }
  }

  public onFormNumberChange(formNumber: string): void {

  }

  public onReceivingAgencyChange(receivingAgency: string): void {

  }

  public onRoutingIdentifierCodeChange(routingIdentifierCode: string): void {

  }

  public onDodaacOrganizationNameChange(dodaacOrganizationName: string): void {

  }

  private getShipToEnabledState(transactionReasonRef: TransactionReasonRef|null): boolean {
    const reasonCodesRequiringShipToFields = Array.of('SML', 'TML');
    return (transactionReasonRef)
      ? reasonCodesRequiringShipToFields.includes(transactionReasonRef.reasonCode)
      : false;
  }

}
