import {AfterViewInit, Component, Input, OnInit} from '@angular/core';
import {PrintService} from '../print.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {RouteConstants, RouteInfo} from '@lc-constants/*';
import {RawParams} from '@uirouter/core/lib/params/interface';

@Component({
  selector: 'lc-print',
  templateUrl: './lc-print.component.html'
})
export class LcPrintComponent implements OnInit, AfterViewInit {


  public printStyle: HTMLElement;

  @Input() public reportComponent;
  @Input() public printDirectly: boolean = false;
  @Input() public showBackButton: boolean = false;
  // Next two entries added for need to go back to specific non-routed 'tabs' of tab-like pages
  @Input() public overrideBackButton: boolean = false;
  @Input() public navBackInfo: {routeInfo: RouteInfo, data: RawParams } = null;

  public hideButton: boolean = false;


  constructor(public printService: PrintService, private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.hideButton = false;
    this.initializePrintStyle();
  }

  public ngAfterViewInit() {
    setTimeout(t => {
      if (this.printDirectly) {
        this.printDocument();
      }
    }, 500);
  }

  private initializePrintStyle(): void {
    this.printStyle = document.createElement('style');
    this.printStyle.append('@media print { @page { size: A4 landscape; } }');
    document.head.appendChild(this.printStyle);
  }

  public printDocument() {
    this.hideButton = true;
    setTimeout(t => {
      this.printService.onDataReady();
    }, 500);
  }

  public goBack() {
    if (this.overrideBackButton) {
      this.navigationService.navigateToStateWithDataParameters(this.navBackInfo.routeInfo, this.navBackInfo.data);
    } else {
      this.navigationService.back();
    }
  }
}
