import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {SloaLineDisplayComponent} from './sloa-line-display.component';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {FinanceAdminService} from '../../services/finance-admin.service';
import {AuthenticationService, LoggerService, NotificationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FinanceAdminApiService} from '../../services/finance-admin-api.service';
import {LoaderService} from '../../../../services/loader.service';
import {FinanceAdminServiceMock} from '../../services/finance-admin.service.mock';
import {FinanceAdminApiServiceMock} from '../../services/finance-admin-api.service.mock';

describe('SloaLineDisplayComponent', () => {
  let component: SloaLineDisplayComponent;
  let fixture: ComponentFixture<SloaLineDisplayComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot()],
      declarations: [SloaLineDisplayComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        AuthenticationService,
        NotificationService,
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: FinanceAdminApiService, useClass: FinanceAdminApiServiceMock},
        LoaderService
      ]
    })
      .compileComponents();
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SloaLineDisplayComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
