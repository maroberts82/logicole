import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssetGroupsComponent} from './asset-groups.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {AssetService} from '../asset-management/services/asset.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LoaderService} from '../../../services/loader.service';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '../../../services/core';
import {AssetApiService} from '../asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../asset-management/services/asset-api.service.mock';
import {AuthenticationServiceMock} from '../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../home-components/my-profile.component.spec';
import {NomenclatureDetailsService} from '../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../classification/nomenclature/services/nomenclature-details.service.mock';
import {NomenclatureSearchService} from '../classification/nomenclature/services/nomenclature-search.service';
import {NomenclatureSearchServiceMock} from '../classification/nomenclature/services/nomenclature-search.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {WorkOrdersApiService} from '../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../work-orders/services/work-orders-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../accessibility';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../services/search-utility.service.mock';
import {SidePanelService} from '../../../services/side-panel.service';
import {AssetGroupApiService} from './services/asset-group-api.service';
import {AssetGroupApiServiceMock} from './services/asset-group-api.service.mock';
import {AssetGroupService} from './services/asset-group.service';
import {PermissionApiService} from '../../access/permission-management/services/permission-api.service';
import {PermissionApiServiceMock} from '../../access/permission-management/services/permission-api.service.mock';
import {AssetManagementBulkUpdateService} from '../asset-management/services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../asset-management/services/asset-management-bulk-update.service.mock';

describe('AssetGroupsComponent', () => {
  let component: AssetGroupsComponent;
  let fixture: ComponentFixture<AssetGroupsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
  TestBed.configureTestingModule({
    declarations: [
      AssetGroupsComponent,
      LcElementCheckerDirective
    ],
    imports: [
      CommonComponentsModule,
      FormsModule,
      PipesModule.forRoot()
    ],
    providers: [
      AssetService,
      AssetGroupService,
      CurrencyPipe,
      DatePipe,
      LoaderService,
      LoggerService,
      LoginService,
      SidePanelService,
      {provide: AssetApiService, useClass: AssetApiServiceMock},
      {provide: AssetGroupApiService, useClass: AssetGroupApiServiceMock},
      {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
      {provide: AuthenticationService, useClass: AuthenticationServiceMock},
      {provide: LoginService, useClass: LoginServiceMock},
      {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
      {provide: NomenclatureSearchService, useClass: NomenclatureSearchServiceMock},
      {provide: NotificationService, useClass: NotificationServiceMock},
      {provide: PermissionApiService, useClass: PermissionApiServiceMock},
      {provide: PermissionService, useClass: PermissionServiceMock},
      {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
      {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      {provide: UtilService, useClass: UtilServiceMock},
      {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock}
    ],
    schemas: [
      CUSTOM_ELEMENTS_SCHEMA,
      NO_ERRORS_SCHEMA
    ]
  });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetGroupsComponent);
    component = fixture.componentInstance;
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
