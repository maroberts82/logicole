import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PermissionInformationComponent} from './permission-information.component';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionApiService} from '../../services/permission-api.service';
import {PermissionApiServiceMock} from '../../services/permission-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {UtilService} from '../../../../../services/util.service';
import {LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {CurrencyPipe} from '@angular/common';

describe('PermissionInformationComponent', () => {
  let component: PermissionInformationComponent;
  let fixture: ComponentFixture<PermissionInformationComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule
      ],
      declarations: [
        PermissionInformationComponent,
        LcTextAreaInputComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
      ],
      providers: [
        CurrencyPipe,
        LoggerService,
        UtilService,
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PermissionInformationComponent);
    component = fixture.componentInstance;
    component.permission = new PermissionDetailed();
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
