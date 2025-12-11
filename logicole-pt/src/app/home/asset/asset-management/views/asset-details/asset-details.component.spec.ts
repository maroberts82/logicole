import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssetDetailsComponent} from './asset-details.component';
import {LoggerService} from '@lc-logger-service';
import {AssetService} from '../../services/asset.service';
import {AssetApiService} from '../../services/asset-api.service';
import {AssetApiServiceMock} from '../../services/asset-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {WorkOrdersApiService} from '../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../work-orders/services/work-orders-api.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {CommonComponentsModule} from '@lc-common-components';
import {Transition} from '@uirouter/core';
import {AssetManagementBulkUpdateService} from '../../services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../../services/asset-management-bulk-update.service.mock';
import {SpaceService} from '../../../../real-property/services/space.service';
import {SpaceServiceMock} from '../../../../real-property/services/space.service.mock';
import {FacilityService} from '../../../../real-property/services/facility.service';
import {FacilityServiceMock} from '../../../../real-property/services/facility.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {InstallationSiteApiService} from '../../../../real-property/services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../../real-property/services/installation-site.service.mock';
import {InstallationSiteApiServiceMock} from '../../../../real-property/services/installation-site-api.service.mock';
import {InstallationSiteService} from '../../../../real-property/services/installation-site.service';

describe('AssetDetailsComponent', () => {
  let component: AssetDetailsComponent;
  let fixture: ComponentFixture<AssetDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        AssetDetailsComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        AssetService,
        LoggerService,
        SidePanelService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteApiServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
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
    fixture = TestBed.createComponent(AssetDetailsComponent);
    component = fixture.componentInstance;
    component.assetService.selectedAsset.identifier = 'Test';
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
