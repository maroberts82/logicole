import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpecificationsComponent} from './specifications.component';
import {AssetService} from '../../../services/asset.service';
import {LoggerService} from '@lc-logger-service';
import {AssetApiService} from '../../../services/asset-api.service';
import {AssetApiServiceMock} from '../../../services/asset-api.service.mock';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LoginServiceMock} from '../../../../../home-components/my-profile.component.spec';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {Features} from '../../../models/features.model';
import {NomenclatureDetailsService} from '../../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {WorkOrdersApiService} from '../../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../../work-orders/services/work-orders-api.service.mock';
import {LcExpandCollapseComponent} from '../../../../../../common-components/lc-expand-collapse/lc-expand-collapse.component';

describe('SpecificationsComponent', () => {
  let component: SpecificationsComponent;
  let fixture: ComponentFixture<SpecificationsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        SpecificationsComponent,
        LcElementCheckerDirective,
        LcExpandCollapseComponent
      ],
      providers: [
        AssetService,
        CurrencyPipe,
        DatePipe,
        LoggerService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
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
    fixture = TestBed.createComponent(SpecificationsComponent);
    component = fixture.componentInstance;
    component.assetService.selectedAsset.features = new Features();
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
