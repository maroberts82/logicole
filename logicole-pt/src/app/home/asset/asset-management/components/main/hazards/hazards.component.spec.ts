import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {HazardsComponent} from './hazards.component';
import {AssetService} from '../../../services/asset.service';
import {LoggerService} from '@lc-logger-service';
import {AssetApiService} from '../../../services/asset-api.service';
import {AssetApiServiceMock} from '../../../services/asset-api.service.mock';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, QueryList} from '@angular/core';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {PermissionService} from '../../../../../../services/permission.service';
import {LoginServiceMock} from '../../../../../home-components/my-profile.component.spec';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {Features} from '../../../models/features.model';
import {CommonComponentsModule, LcDualListboxComponent} from '@lc-common-components';
import {NomenclatureDetailsService} from '../../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {WorkOrdersApiService} from '../../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../../work-orders/services/work-orders-api.service.mock';

describe('HazardComponent', () => {
  let component: HazardsComponent;
  let fixture: ComponentFixture<HazardsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        HazardsComponent,
        LcElementCheckerDirective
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
        CUSTOM_ELEMENTS_SCHEMA
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(HazardsComponent);
    component = fixture.componentInstance;
    component.assetService.selectedAsset.features = new Features();
    component.hazardsListDualSelect = new QueryList<LcDualListboxComponent>();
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
