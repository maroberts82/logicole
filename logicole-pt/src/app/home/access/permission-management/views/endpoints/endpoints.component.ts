import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {MessageBoxConfiguration, PermEndpoint} from '@lc-app-models';
import {ButtonTypeEnum, LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {PermissionApiService} from '../../services/permission-api.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-endpoints',
  templateUrl: './endpoints.component.html'
})
export class EndpointsComponent implements OnInit, OnDestroy {

  public endpointEdit: PermEndpoint = new PermEndpoint();
  public functionalAreaOptions: string[] = [];
  private endpointToDelete: PermEndpoint = null;

  public endpointJson: string = '';
  public showJson: boolean = false;

  public showEndpointCard: boolean = false;
  public newEndpoint: boolean;
  public title: string;
  public endpointPermissions: string;

  public endpoints: PermEndpoint[] = [];

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBox2Component;
  public messageConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
  };

  @ViewChild('endpointWrapper', {static: true})
  public endpointWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'endpointWrapper',
    title: 'Endpoints',
    filterSettings: {
      fields: [
        'businessMethod'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'businessMethod', label: 'Business Method'},
      ],
      sortDirection: '',
      defaultSortField: 'businessMethod'
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService, private notificationService: NotificationService,
              private permissionService: PermissionApiService
  ) {
  }

  public ngOnInit() {
    this.loadEndpoints();
    this.loadFunctionalAreaOptions();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadEndpoints() {
    this.permissionService.getEndpoints()
      .pipe(takeUntil(this.destroy$))
      .subscribe(endpoints => {
        this.endpoints = endpoints;
        this.endpointWrapperComponent.populateDataList(this.endpoints);
      });

  }

  private loadFunctionalAreaOptions(): void {
    this.permissionService.loadFunctionalAreaOptions()
      .pipe(takeUntil(this.destroy$)).subscribe(area => this.functionalAreaOptions = area);
  }

  public goToEndpointDetails(endpoint: PermEndpoint) {
    this.newEndpoint = false;
    this.endpointEdit = new PermEndpoint(endpoint);
    this.title = 'Endpoint';
    this.endpointJson = JSON.stringify(this.endpointEdit, null, 4);
    this.showEndpointCard = true;
    this.permissionService.getPermNamesByEndpoint(this.endpointEdit.businessMethod)
      .pipe(takeUntil(this.destroy$))
      .subscribe(permissions => {
        this.endpointPermissions = permissions.toString().split(',').join(', ');
      });
  }

  public submit(): void {
    const endpointCreate: any = Object.assign({}, this.endpointEdit);
    if (!endpointCreate.businessMethod) {
      this.notificationService.errorMsg('Please enter a business method.');
    } else {
      if (!this.checkNameFormat(endpointCreate.businessMethod)) {
        this.notificationService.errorMsg('Invalid business method format. Must only contain alphanumeric characters and periods.');
      } else {
        if (this.newEndpoint) {
          endpointCreate.id = null;
          this.createEndpoint(endpointCreate);
        } else {
          this.saveEndpoint(endpointCreate);
        }
      }
    }
  }

  private createEndpoint(endpointCreate: PermEndpoint): void {
    this.permissionService.checkDuplicateEndpoint(endpointCreate.businessMethod)
      .pipe(takeUntil(this.destroy$))
      .subscribe(endpointExist => {
        if (!endpointExist) {
          this.permissionService.createEndpoint(endpointCreate)
            .pipe(takeUntil(this.destroy$))
            .subscribe(endpoint => {
              this.showEndpointCard = false;
              this.loadEndpoints();
              this.notificationService.successMsg('Endpoint was successfully created.');
            }, error => {
              this.logger.error(`Error creating endpoint:${JSON.stringify(error)}`);
              this.notificationService.errorMsg('Error creating endpoint.');
            });
        } else {
          this.notificationService.errorMsg('Duplicate endpoint business method.', 'Error creating endpoint');
        }
      });
  }

  private saveEndpoint(endpointSave: PermEndpoint): void {
    this.permissionService.checkDuplicateEndpoint(endpointSave.businessMethod)
      .pipe(takeUntil(this.destroy$))
      .subscribe(endpointExist => {
        if (!endpointExist || endpointSave.businessMethod === this.endpointEdit.businessMethod) {
          this.permissionService.saveEndpoint(endpointSave)
            .pipe(takeUntil(this.destroy$))
            .subscribe(() => {
              this.showEndpointCard = false;
              this.loadEndpoints();
              this.notificationService.successMsg('Endpoint was successfully saved.');
            }, error => {
              this.logger.error(`Error saving changes to endpoint:${JSON.stringify(error)}`);
              this.notificationService.errorMsg('Error saving changes to endpoint.');
            });
        } else {
          this.notificationService.errorMsg('Duplicate endpoint business method.', 'Error saving endpoint');
        }
      });
  }

  public deleteEndpoint(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.Yes === buttonType) {
      this.permissionService.deleteEndpoint(this.endpointToDelete.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(endpoint => {
          this.showEndpointCard = false;
          this.loadEndpoints();
          this.notificationService.successMsg('Endpoint was successfully deleted.');
        });
    }
  }

  private checkNameFormat(endpointBusinessMethod: string) {
    const endpointNameChars = new RegExp('[^A-Za-z0-9\.]');
    const endpointPattern = new RegExp('^[A-Za-z][A-Za-z0-9]');
    let testReturn = endpointNameChars.test(endpointBusinessMethod);

    if (testReturn) {
      return false;
    } else {
      const strArr = endpointBusinessMethod.split('.');
      for (const str of strArr) {
        if (str.length === 0) {
          return false;
        } else {
          testReturn = endpointPattern.test(str);
          if (!testReturn) {
            return false;
          }
        }
      }
    }

    return true;
  }

  public toggleJson(): void {
    this.showJson = !this.showJson;
  }

  public setupNewEndpoint(): void {
    this.newEndpoint = true;
    this.title = 'New Endpoint';
    this.endpointEdit = new PermEndpoint();
    this.endpointJson = null;
    this.showEndpointCard = true;
  }

  public cancel(): void {
    this.showEndpointCard = false;
  }

  public prepareForDelete() {
    this.endpointToDelete = this.endpointEdit;
    this.messageBox.showDialog();
  }

  public endpointDataDisplayUpdated(data: any): void {
    this.endpoints = data.length ? data : [];
  }

  public trackEndpoints(index: number, endpoint: PermEndpoint) {
    return endpoint.id;
  }
}
