import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ConditionComponent} from './condition.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcDataWrapperComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {AssetService} from '../../services/asset.service';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LoginService, NotificationService, StateNavigationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {AssetApiService} from '../../services/asset-api.service';
import {AssetApiServiceMock} from '../../services/asset-api.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {WorkOrdersApiService} from '../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../work-orders/services/work-orders-api.service.mock';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcExpandCollapseComponent} from '../../../../../common-components/lc-expand-collapse/lc-expand-collapse.component';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';

describe('ConditionComponent', () => {
  let component: ConditionComponent;
  let fixture: ComponentFixture<ConditionComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        ConditionComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcSwitchComponent,
        LcTextAreaInputComponent,
        LcTextInputComponent,
        LcElementCheckerDirective,
        LcExpandCollapseComponent
      ],
      providers: [
        AssetService,
        LoggerService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(ConditionComponent);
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
          expect(results.violations.length).toBeLessThanOrEqual(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }), 10000);
  });
});
