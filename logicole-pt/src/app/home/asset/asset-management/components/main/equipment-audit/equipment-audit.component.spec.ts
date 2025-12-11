import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {EquipmentAuditComponent} from './equipment-audit.component';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {AssetService} from '../../../services/asset.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LoggerService} from '@lc-logger-service';
import {AssetApiService} from '../../../services/asset-api.service';
import {AssetApiServiceMock} from '../../../services/asset-api.service.mock';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../../home-components/my-profile.component.spec';
import {NomenclatureDetailsService} from '../../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {SpaceService} from '../../../../../real-property/services/space.service';
import {SpaceServiceMock} from '../../../../../real-property/services/space.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {WorkOrdersApiService} from '../../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../../work-orders/services/work-orders-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssetServiceMock} from '../../../services/asset.service.mock';

describe('EquipmentAuditComponent', () => {
  let component: EquipmentAuditComponent;
  let fixture: ComponentFixture<EquipmentAuditComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        EquipmentAuditComponent,
        LcElementCheckerDirective
      ],
      providers: [
        {provide: AssetService, useClass: AssetServiceMock},
        CurrencyPipe,
        DatePipe,
        LoggerService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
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
    fixture = TestBed.createComponent(EquipmentAuditComponent);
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
