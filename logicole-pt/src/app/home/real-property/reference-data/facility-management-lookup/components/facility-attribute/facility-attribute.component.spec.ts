import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {FacilityAttributeComponent} from './facility-attribute.component';
import {LoggerService} from '@lc-logger-service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcButtonComponent, LcDataWrapperComponent, LcTextInputComponent} from '@lc-common-components';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {LoginService, NotificationService} from '../../../../../../services/core';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {runA11yTests} from '../../../../../../spec-helper/a11y-tests.spec';

describe('FacilityAttributeComponent', () => {
  let component: FacilityAttributeComponent;
  let fixture: ComponentFixture<FacilityAttributeComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        FacilityAttributeComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcElementCheckerDirective,
        LcTextInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityAttributeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});

