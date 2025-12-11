import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {NotificationService, ProfileApiService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SystemApiService} from '../../../services/system-api.service';
import {SystemApiServiceMock} from '../../../services/system-api.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {DataManagementComponent} from './data-management.component';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {ProfileApiServiceMock} from '../../../services/core/profile-api.service.mock';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {UtilService} from '../../../services/util.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {PermissionService} from '../../../services/permission.service';

describe('DataManagementComponent', () => {
  let component: DataManagementComponent;
  let fixture: ComponentFixture<DataManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        ToastrModule.forRoot()
      ],
      declarations: [
        DataManagementComponent
      ],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: SystemApiService, useClass: SystemApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DataManagementComponent);
    loggerService = TestBed.inject(LoggerService);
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
