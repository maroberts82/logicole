import {inject, TestBed} from '@angular/core/testing';
import {NsnManagementStateService} from './nsn-management-state.service';
import {HttpTestModule} from '@lc-test-modules';
import {NsnManagementApiService} from './nsn-management-api.service';
import {LoggerService} from '@lc-logger-service';
import {NsnManagementApiMockService} from './nsn-management-api-mock.service';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('NsnManagementStateService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot()
      ],
      providers: [
        LoggerService,
        NsnManagementStateService,
        {provide: NsnManagementApiService, useClass: NsnManagementApiMockService},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ]
    });
  });

  it('should be created', inject([NsnManagementStateService], (service: NsnManagementStateService) => {
    expect(service).toBeTruthy();
  }));
});
