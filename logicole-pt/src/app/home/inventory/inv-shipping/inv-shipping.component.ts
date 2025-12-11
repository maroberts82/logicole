import {Component, OnInit} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {RouteConstants} from '@lc-constants/*';
import {InvShipment} from './models/inv-shipment.model';
import {InvShippingService} from './services/inv-shipping.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvShipper} from './models/inv-shipper.model';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'lc-inv-shipping',
  templateUrl: './inv-shipping.component.html',
  styles: []
})
export class InvShippingComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public gettingShipments: boolean = false;

  public collapseOutShipmentFlags: boolean[] = [];
  public collapseInShipmentFlags: boolean[] = [];
  public collapsePendingShipmentFlags: boolean[] = [];

  public inShipments: InvShipment[] = [];
  public outShipments: InvShipment[] = [];
  public pendingShipments: InvShipment[] = [];

  public sortOrder: string = 'trackingNumber';
  public fieldToSearch: any;
  public searchFields = [
    {field: '', label: 'Filter All Fields'},
    {field: 'trackingNumber', label: 'Tracking Number'},
    {field: 'shipperName', label: 'Shipper Name'},
    {field: 'shipDesc', label: 'Description'},
  ];
  public searchText: string;

  public listStartIndex: number;
  public listEndIndex: number;
  public PAGE_SIZE: number = 10;

  public cardTitle: string;
  public cardTitleIcon: string = 'fa fa-cubes';
  public cardShowDownload: boolean = true;
  public cardShowGlobalSearch: boolean = false;
  public cardShowRefresh: boolean = true;
  public cardShowHeader: boolean = true;

  public viewOutShipments: boolean = true;
  public viewInShipments: boolean = false;
  public viewPendingShipments: boolean = false;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private invShippingService: InvShippingService) {
  }

  public ngOnInit() {
    this.sortOrder = 'trackingNumber';
    this.fieldToSearch = this.searchFields[0].field;
    this.cardTitle = 'Out Shipments';
    this.listStartIndex = 0;
    this.listEndIndex = this.PAGE_SIZE;

    this.initializeShipments();
    this.goToOutShipments();
  }

  public initializeShipments() {
    this.invShippingService.getOutShipments()
      .pipe(takeUntil(this.destroy$))
      .subscribe(outShipments => {
        this.gettingShipments = false;
        this.outShipments = [];
        this.pendingShipments = [];
        for (let i = 0; i < outShipments.length; i++) {
          if (outShipments[i].shipStatus === 'PENDING') {
            this.pendingShipments.push(outShipments[i]);
          } else {
            this.outShipments.push(outShipments[i]);
          }
        }
      });

    this.invShippingService.getInShipments()
      .pipe(takeUntil(this.destroy$))
      .subscribe(inShipments => {
        this.gettingShipments = false;
        this.inShipments = [];
        for (let i = 0; i < inShipments.length; i++) {
          this.inShipments.push(inShipments[i]);
        }
      });
  }

  public goToOutShipments() {
    this.viewOutShipments = true;
    this.viewInShipments = false;
    this.viewPendingShipments = false;
    this.cardTitle = 'Out Shipments';
    this.gettingShipments = true;
    this.invShippingService.getOutShipments()
      .pipe(takeUntil(this.destroy$))
      .subscribe(outShipments => {
        this.gettingShipments = false;
        this.outShipments = [];
        for (let i = 0; i < outShipments.length; i++) {
          if (outShipments[i].shipStatus !== 'PENDING') {
            this.outShipments.push(outShipments[i]);
          }
        }
      });
  }

  public goToInShipments() {
    this.viewOutShipments = false;
    this.viewInShipments = true;
    this.viewPendingShipments = false;
    this.cardTitle = 'In Shipments';
    this.gettingShipments = true;
    this.invShippingService.getInShipments()
      .pipe(takeUntil(this.destroy$))
      .subscribe(inShipments => {
        this.gettingShipments = false;
        this.inShipments = [];
        for (let i = 0; i < inShipments.length; i++) {
          if (inShipments[i].shipStatus !== 'PENDING') {
            this.inShipments.push(inShipments[i]);
          }
        }
      });
  }

  public goToPendingShipments() {
    this.viewOutShipments = false;
    this.viewInShipments = false;
    this.viewPendingShipments = true;
    this.cardTitle = 'Pending Shipments';
    this.gettingShipments = true;
    this.invShippingService.getOutShipments()
      .pipe(takeUntil(this.destroy$))
      .subscribe(outShipments => {
        this.gettingShipments = false;
        this.pendingShipments = [];
        for (let i = 0; i < outShipments.length; i++) {
          if (outShipments[i].shipStatus === 'PENDING') {
            this.pendingShipments.push(outShipments[i]);
          }
        }
      });
  }

  public refreshClick() {
    if (this.viewOutShipments) {
      this.goToOutShipments();
    } else if (this.viewInShipments) {
      this.goToInShipments();
    } else if (this.viewPendingShipments) {
      this.goToPendingShipments();
    }
  }

  public iconChange(i) {
    if (this.viewOutShipments) {
      this.collapseOutShipmentFlags[i] = !this.collapseOutShipmentFlags[i];
    } else if (this.viewInShipments) {
      this.collapseInShipmentFlags[i] = !this.collapseInShipmentFlags[i];
    } else if (this.viewPendingShipments) {
      this.collapsePendingShipmentFlags[i] = !this.collapsePendingShipmentFlags[i];
    }
  }

  public gotoShipmentDetails(row) {
    if (this.viewPendingShipments) {
      this.invShippingService.setSelectedShipment(row);
      this.invShippingService.setSelectedShipper(new InvShipper());
      this.navigationService.navigateTo(RouteConstants.INVENTORY_SHIPMENT_DETAILS);
    } else {
      this.invShippingService.setSelectedShipment(row);
      this.invShippingService.getShipper(row.shipperName)
        .pipe(takeUntil(this.destroy$))
        .subscribe((shipper) => {
          this.invShippingService.setSelectedShipper(shipper);
          this.navigationService.navigateTo(RouteConstants.INVENTORY_SHIPMENT_DETAILS);
        });
    }
  }

  public goToManageShippers() {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_SHIPPERS);
  }

  public exportClick() {
    if (this.outShipments) {
      //
    } else if (this.viewInShipments) {
      //
    } else if (this.viewPendingShipments) {
      //
    }
  }

  public isActionable() {
    let useClass: string = 'badge-dark';
    if (this.pendingShipments.length > 0) {
      useClass = 'badge-danger';
    }
    return useClass;
  }

  public onSearch(value: string): void {

  }
}
