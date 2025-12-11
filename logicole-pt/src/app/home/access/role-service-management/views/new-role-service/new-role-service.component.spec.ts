import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NewRoleServiceComponent} from './new-role-service.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {NavigationTestModule} from '@lc-test-modules';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpClientModule} from '@angular/common/http';
import {of} from 'rxjs';
import {ServicesModule} from '../../../../../services/services.module';
import {RoleServiceApiService} from '../../services/role-service-api.service';
import {RoleServiceApiServiceMock} from '../../services/role-service-api.service.mock';
import {ServiceProvider} from '@lc-app-models';
import {RoleServiceInformationComponent} from '../../components/role-service-information/role-service-information.component';
import {LcTextInputComponent} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';

describe('NewRoleServiceComponent', () => {
  let component: NewRoleServiceComponent;
  let fixture: ComponentFixture<NewRoleServiceComponent>;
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
        PipesModule,
        HttpClientModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [
        NewRoleServiceComponent,
        RoleServiceInformationComponent,
        LcTextInputComponent
      ],
      providers: [
        {provide: RoleServiceApiService, useClass: RoleServiceApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    const roleServiceApiService = TestBed.inject(RoleServiceApiService);
    spyOn(roleServiceApiService, 'checkDuplicateServiceProvider').and.returnValue(of(false));
    spyOn(roleServiceApiService, 'saveServiceProvider').and.returnValue(of(new ServiceProvider()));
    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewRoleServiceComponent);
    component = fixture.componentInstance;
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
