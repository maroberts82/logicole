import {Component, Input, OnChanges, OnInit} from '@angular/core';
import {takeUntil} from 'rxjs/operators';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {AssemblageService} from '../../services/assemblage.service';
import {FundingNodeBalance} from '../../../finance/models/funding-node-balance.model';
import {Balances} from '../../../finance/models/balances.model';
import {Assemblage} from '../../models/assemblage.model';

@Component({
  selector: 'lc-assemblage-funds-association',
  templateUrl: './assemblage-funds-association.component.html'
})
export class AssemblageFundsAssociationComponent implements OnInit, OnChanges {

  @Input() public assemblage: Assemblage;

  public directTarget: number = 0;
  public salesTarget: number = 0;
  public customerTarget: number = 0;

  public directBalances: Balances;
  public salesBalances: Balances;
  public customerBalances: Balances;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private assemblageService: AssemblageService,
              private assemblageApiService: AssemblageApiService,
              private notificationService: NotificationService) { }

  public ngOnInit(): void {
    this.loadFundData();
  }

  public ngOnChanges(): void {
    this.loadFundData();
  }

  private loadFundData() {
    if (this.assemblage && this.assemblage.financeData) {
      if (this.assemblage.scope === 'LOG') {
        this.getLogOwnedFundBalances();
      } else if (this.assemblage.scope === 'Customer') {
        this.getCustomerOwnedFundBalances();
      }
    }
  }

  private getLogOwnedFundBalances() {
    if (this.assemblage.financeData.direct && this.assemblage.financeData.sales) {
      this.assemblageApiService.getLogOwnedFundBalances(this.assemblage.financeData.direct.id, this.assemblage.financeData.sales.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(logOwnedFundBalances => {
          if (logOwnedFundBalances) {
            for (let i = 0; i < logOwnedFundBalances.length; i++) {
              const fundingNodeBalance: FundingNodeBalance = logOwnedFundBalances[i];
              if (fundingNodeBalance.ref.name.startsWith("Direct")) {
                this.directTarget = fundingNodeBalance.ref.target;
                this.directBalances = fundingNodeBalance.balances;
              } else if (fundingNodeBalance.ref.name.startsWith("Sales")) {
                this.salesTarget = fundingNodeBalance.ref.target;
                this.salesBalances = fundingNodeBalance.balances;
              }
            }
          }
        }, () => {
          this.notificationService.errorMsg('An error occurred while retrieving funding information for the selected customer.');
        });
    }
  }

  private getCustomerOwnedFundBalances() {
    if (this.assemblage.financeData.expenseCenters) {
      this.assemblageApiService.getCustomerOwnedFundBalances(this.assemblage.financeData.expenseCenters[0].id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(customerOwnedFundBalances => {
          if (customerOwnedFundBalances) {
            for (let i = 0; i < customerOwnedFundBalances.length; i++) {
              const fundingNodeBalance: FundingNodeBalance = customerOwnedFundBalances[i];
                this.customerTarget = fundingNodeBalance.ref.target;
                this.customerBalances = fundingNodeBalance.balances;
            }
          }
        }, () => {
          this.notificationService.errorMsg('An error occurred while retrieving funding information for the selected customer.');
        });
    }
  }
}
