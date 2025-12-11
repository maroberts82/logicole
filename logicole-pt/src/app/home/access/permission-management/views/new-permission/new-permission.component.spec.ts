import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewPermissionComponent} from './new-permission.component';
import {CommonModule} from '@angular/common';
import {NavigationTestModule} from '@lc-test-modules';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ServicesModule} from '../../../../../services/services.module';
import {PermissionApiService} from '../../services/permission-api.service';
import {PermissionApiServiceMock} from '../../services/permission-api.service.mock';
import {ToastrModule} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {PermissionInformationComponent} from '../../components/permission-information/permission-information.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('NewPermissionComponent', () => {
  let component: NewPermissionComponent;
  let fixture: ComponentFixture<NewPermissionComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule,
        FormsModule,
        PipesModule,
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot(),
        ToastrModule.forRoot()
      ],
      declarations: [
        NewPermissionComponent,
        PermissionInformationComponent,
        LcTextInputComponent,
        LcSelectInputComponent
      ],
      providers: [
        LoggerService, NotificationService,
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewPermissionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    loggerService = TestBed.inject(LoggerService);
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
