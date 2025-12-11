import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AuthoritativeDataManagerComponent} from './authoritative-data-manager.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService} from '@lc-services/*';
import {AuthoritativeDataService} from '../services/authoritative-data.service';
import {AuthoritativeDataApiService} from '../services/authoritative-data-api.service';
import {AuthoritativeDataApiServiceMock} from '../services/authoritative-data-api.service.mock';
import {ToastrModule} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';

describe('AuthoritativeDataManagerComponent', () => {
  let component: AuthoritativeDataManagerComponent;
  let fixture: ComponentFixture<AuthoritativeDataManagerComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ToastrModule.forRoot()
      ],
      declarations: [AuthoritativeDataManagerComponent],
      providers: [
        LoggerService, AuthoritativeDataService,
        {provide: AuthoritativeDataApiService, useClass: AuthoritativeDataApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AuthoritativeDataManagerComponent);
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
