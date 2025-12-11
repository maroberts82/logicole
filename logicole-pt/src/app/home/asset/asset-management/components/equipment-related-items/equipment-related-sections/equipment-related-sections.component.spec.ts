import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EquipmentRelatedSectionsComponent} from './equipment-related-sections.component';
import {LoggerService} from '@lc-logger-service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {AssetService} from '../../../services/asset.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {AssetApiService} from '../../../services/asset-api.service';
import {AssetApiServiceMock} from '../../../services/asset-api.service.mock';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {FacilityService} from '../../../../../real-property/services/facility.service';
import {FacilityServiceMock} from '../../../../../real-property/services/facility.service.mock';
import {LoginServiceMock} from '../../../../../home-components/my-profile.component.spec';
import {NomenclatureDetailsService} from '../../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {ProjectService} from '../../../../../real-property/services/project.service';
import {ProjectServiceMock} from '../../../../../real-property/services/project.service.mock';
import {RequirementsService} from '../../../../../real-property/services/requirements.service';
import {RequirementsApiServiceMock} from '../../../../../real-property/services/requirements-api.service.mock';
import {SpaceService} from '../../../../../real-property/services/space.service';
import {SpaceServiceMock} from '../../../../../real-property/services/space.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {TagManagementApiService} from '../../../../../utilities/tag-management/services/tag-management-api.service';
import {TagManagementApiServiceMock} from '../../../../../utilities/tag-management/services/tag-management-api.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {WorkOrdersApiService} from '../../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../../work-orders/services/work-orders-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {HttpTestModule} from '@lc-test-modules';

describe('EquipmentRelatedSectionsComponent', () => {
  let component: EquipmentRelatedSectionsComponent;
  let fixture: ComponentFixture<EquipmentRelatedSectionsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        HttpTestModule.forRoot()
      ],
      declarations: [
        EquipmentRelatedSectionsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        AssetService,
        CurrencyPipe,
        DatePipe,
        LoggerService,
        RequirementsService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: RequirementsService, useClass: RequirementsApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: TagManagementApiService, useClass: TagManagementApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock}
      ],
      schemas: [
        CUSTOM_ELEMENTS_SCHEMA
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentRelatedSectionsComponent);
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
