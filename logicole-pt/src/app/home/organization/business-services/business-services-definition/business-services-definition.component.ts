import { Component, OnInit, ViewChild, Input, OnDestroy } from '@angular/core';
import { Subject } from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {BusinessServiceDefinition} from '../../../../models/business-service-definition/business-service-definition.model';
import {BusinessServiceDefinitionService} from '../services/business-service-definition.service';
import { takeUntil } from 'rxjs/operators';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-business-services-definition',
  templateUrl: './business-services-definition.component.html',
  styles: []
})
export class BusinessServicesDefinitionComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('businessServicesWrapper', { static: true })
  public businessServicesWrapperComponent: LcDataWrapperComponent;
  public businessServicesWrapperSettings: LcDataWrapperSettings = {
    id: 'businessServicesWrapper',
    title: 'Business Service Definitions',
    filterSettings: {
      fields: [
        'name'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    paginationSettings: {
      itemsPerPage: 5
    }
  };

  public businessServices: Array<BusinessServiceDefinition>;

  constructor(private businessServiceDefinitionService: BusinessServiceDefinitionService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.subscribeToRefreshBusinessServiceDefinitionData();
    this.loadData();
  }

  private loadData() {
    this.businessServices = new Array<BusinessServiceDefinition>();
    this.businessServiceDefinitionService.getAllBusinessServiceDefinitions()
      .pipe(takeUntil(this.destroy$))
      .subscribe((bs: Array<BusinessServiceDefinition>) => {
        bs.forEach(bs => {
          this.businessServices.push(new BusinessServiceDefinition(bs));
        });
      this.businessServicesWrapperComponent.populateDataList(this.businessServices);

      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public goToAddBusinessService() {
    this.businessServiceDefinitionService.selectedBusinessService = new BusinessServiceDefinition();
    this.navigateToAddUpdateComponent();
  }

  public onRowButtonClicked(data: BusinessServiceDefinition) {
    this.businessServiceDefinitionService.selectedBusinessService = data;
    this.navigateToAddUpdateComponent();
  }

  public deleteBusinessService(data: BusinessServiceDefinition) {
    this.businessServiceDefinitionService.deleteBusinessService(data.id).pipe(takeUntil(this.destroy$)).subscribe(t => {
      this.businessServiceDefinitionService.refreshBusinessServiceDefinitions$.next(true);
    });
  }

  public trackBusinessServiceDefinition(index: number, item: BusinessServiceDefinition) {
    return item.id;
  }

  public businessServiceDefinitionsDataDisplayUpdated(data: any): void {
    this.businessServices = data.length ? data : [];
  }

  private navigateToAddUpdateComponent() {
    this.stateNavigationService.navigateToState(RouteConstants.BUSINESS_SERVICE_DEFINITION_ADD_UPDATE);

  }

  private refreshBusinessServiceDefinitionsState() {
    this.loadData();
  }

  private subscribeToRefreshBusinessServiceDefinitionData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.businessServiceDefinitionService.refreshBusinessServiceDefinitions$,
      this.refreshBusinessServiceDefinitionsState.bind(this)
    );
  }


}
