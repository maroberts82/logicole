import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {RoleServiceInformationComponent} from './role-service-information.component';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpClientModule} from '@angular/common/http';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {of} from 'rxjs';
import {ServicesModule} from '../../../../../services/services.module';
import {RoleServiceApiService} from '../../services/role-service-api.service';
import {RoleServiceApiServiceMock} from '../../services/role-service-api.service.mock';
import {ServiceProvider} from '@lc-app-models';
import {LcTextInputComponent} from '@lc-common-components';

describe('RoleServiceInformationComponent', () => {
  let component: RoleServiceInformationComponent;
  let fixture: ComponentFixture<RoleServiceInformationComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientModule,
        PipesModule,
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [
        RoleServiceInformationComponent,
        LcTextInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: RoleServiceApiService, useClass: RoleServiceApiServiceMock}
      ]
    });
    const roleServiceApiService = TestBed.inject(RoleServiceApiService);
    spyOn(roleServiceApiService, 'checkDuplicateServiceProvider').and.returnValue(of(false));
    spyOn(roleServiceApiService, 'saveServiceProvider').and.returnValue(of(new ServiceProvider()));
    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(RoleServiceInformationComponent);
    component = fixture.componentInstance;
    component.serviceProvider = new ServiceProvider();
    fixture.detectChanges();

  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
