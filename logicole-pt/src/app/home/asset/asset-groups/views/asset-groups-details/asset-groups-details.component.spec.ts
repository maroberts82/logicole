import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AssetGroupsDetailsComponent} from './asset-groups-details.component';
import {AssetService} from '../../../asset-management/services/asset.service';
import {AssetApiService} from '../../../asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../../../asset-management/services/asset-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {WorkOrdersApiService} from '../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../work-orders/services/work-orders-api.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {AssetGroupService} from '../../services/asset-group.service';
import {AssetGroupApiServiceMock} from '../../services/asset-group-api.service.mock';
import {AssetGroupApiService} from '../../services/asset-group-api.service';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionApiService} from '../../../../access/permission-management/services/permission-api.service';
import {PermissionApiServiceMock} from '../../../../access/permission-management/services/permission-api.service.mock';
import {Transition} from '@uirouter/core';
import {CommonComponentsModule} from '@lc-common-components';
import {AssetManagementBulkUpdateService} from '../../../asset-management/services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../../../asset-management/services/asset-management-bulk-update.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('AssetGroupsDetailsComponent', () => {
  let component: AssetGroupsDetailsComponent;
  let fixture: ComponentFixture<AssetGroupsDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        AssetGroupsDetailsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        AssetGroupService,
        AssetService,
        LoggerService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AssetGroupApiService, useClass: AssetGroupApiServiceMock},
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetGroupsDetailsComponent);
    component = fixture.componentInstance;
    component.assetGroupService.selectedAssetGroup.assetGroupName = 'Test';
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
