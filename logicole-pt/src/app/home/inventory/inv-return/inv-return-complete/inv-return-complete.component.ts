import {Component, OnInit} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {InvReturn} from '../models/inv-return.model';
import {InvReturnService} from '../services/inv-return.service';

@Component({
  selector: 'lc-inv-return-complete',
  templateUrl: './inv-return-complete.component.html',
  styles: []
})
export class InvReturnCompleteComponent implements OnInit {

  private componentName: string = 'Inventory Returns - Final Review Component';

  public progressBarElementWidth: any;
  public levelDefinitions: any [];
  public displayPrintCashCollectionVoucherButton: boolean = false;
  public displayDestructionDoumentButton: boolean = false;

  public selectedReturn: InvReturn;


  constructor(private logger: LoggerService,
              private invReturnService: InvReturnService,
              private navigationService: StateNavigationService) {

    this.logger.info(`${this.componentName} - Start`);
  }

  public ngOnInit() {
    this.selectedReturn = this.invReturnService.getSelectedReturn();
    this.progressBarElementWidth = {'width': 25 + '%'};
    this.levelDefinitions = [
      {
        'id': '1',
        'level': 'Ready for Pickup'
      },
      {
        'id': '2',
        'level': 'Disposition Pending'
      },
      {
        'id': '3',
        'level': 'Final Review'
      },
      {
        'id': '4',
        'level': 'Complete'
      }
    ];

    if (this.selectedReturn.returnTypeRef.name === 'Prime Vendor Credit' || this.selectedReturn.returnTypeRef.name === 'PRIME VENDOR CREDIT') {
      this.displayPrintCashCollectionVoucherButton = true;
      this.displayDestructionDoumentButton = false;
    } else if (this.selectedReturn.returnTypeRef.name === 'Credit' || this.selectedReturn.returnTypeRef.name === 'CREDIT') {
      this.displayPrintCashCollectionVoucherButton = true;
      this.displayDestructionDoumentButton = false;
    } else if (this.selectedReturn.returnTypeRef.name === 'Check' || this.selectedReturn.returnTypeRef.name === 'CHECK') {
      this.displayPrintCashCollectionVoucherButton = true;
      this.displayDestructionDoumentButton = false;
    } else if (this.selectedReturn.returnTypeRef.name === 'Destroy' || this.selectedReturn.returnTypeRef.name === 'DESTROY') {
      this.displayPrintCashCollectionVoucherButton = false;
      this.displayDestructionDoumentButton = true;
    } else {
      this.displayPrintCashCollectionVoucherButton = false;
      this.displayDestructionDoumentButton = false;
    }
  }

  public goBack(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURNS);
  }
}
