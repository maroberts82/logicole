import { Component, OnInit, ViewChild, Input} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Consumer} from '../../../../models/consumer.model';
import {LoggerService} from '@lc-logger-service';
import {OrganizationService} from '../../services/organization.service';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
import {Organization} from '@lc-app-models';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {UtilService} from '../../../../services/util.service';

export class DataTransfer {
  public data: Consumer;
  public index: number;
}
@Component({
  selector: 'lc-consumers',
  templateUrl: './consumers.component.html',
  styles: []
})
export class ConsumersComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public componentTitle: string;
  @Input() public isInnerComponent: boolean = false;

  public showActions:boolean = true;

  @ViewChild('consumersWrapper', { static: true })
  public consumersWrapperComponent: LcDataWrapperComponent;
  public consumersWrapperSettings: LcDataWrapperSettings = {
    id: 'consumersWrapper',
    // title:
    paginationSettings: {
      itemsPerPage: 5
    }
  };

  @Input()
  public consumers: Array<Consumer>;

  constructor(private loggerService: LoggerService,
              private navigationService: StateNavigationService,
              public organizationService: OrganizationService) { }

  public ngOnInit() {
    this.consumersWrapperSettings.isInnerObject = this.isInnerComponent;
    this.consumersWrapperComponent.populateDataList(this.consumers);
    if (this.componentTitle) {
      this.consumersWrapperSettings.title = this.componentTitle;
      this.showActions = false;
    }  else {
      this.consumersWrapperSettings.title = 'Consumers';
      this.showActions = true;
    }
  }


  public trackConsumer(index: number, item: Consumer) {
    return item.providerRef.name;
  }

  public deleteConsumer(consumer: Consumer) {
    this.organizationService.removeConsumer(consumer)
      .pipe(takeUntil(this.destroy$))
      .subscribe((data: Organization) => {
      this.organizationService.setSelectedOrganization(data);
    });
  }

  public onRowButtonClicked(data: DataTransfer): void {
    this.goToAddUpdateConsumer(data);


  }

  private goToAddUpdateConsumer(data: DataTransfer) {
    this.organizationService.selectedConsumer = data.data;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ORGANIZATION_CONSUMER_ADD_UPDATE, {consumerIndex: data.index});
  }

  // public onOrgEditCancelled() {
  //   this.consumers = this.organizationService.getSelectedOrganization().consumers;
  //   this.consumersWrapperComponent.populateDataList(this.consumers);
  // }

  public dataUpdated(data: any[]): void {
    this.consumers = data || [];
  }





}
