import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssetManagementComponent} from './asset-management.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {AssetService} from './services/asset.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {AssetApiService} from './services/asset-api.service';
import {AssetApiServiceMock} from './services/asset-api.service.mock';
import {SidePanelService} from '../../../services/side-panel.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {SearchUtilityServiceMock} from '../../../services/search-utility.service.mock';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {NomenclatureDetailsService} from '../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../classification/nomenclature/services/nomenclature-details.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {WorkOrdersApiService} from '../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../work-orders/services/work-orders-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {Transition} from '@uirouter/core';
import {AssetManagementBulkUpdateService} from './services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from './services/asset-management-bulk-update.service.mock';

describe('AssetManagementComponent', () => {
  let component: AssetManagementComponent;
  let fixture: ComponentFixture<AssetManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        AssetManagementComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        AssetService, LoggerService, SidePanelService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetManagementComponent);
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
