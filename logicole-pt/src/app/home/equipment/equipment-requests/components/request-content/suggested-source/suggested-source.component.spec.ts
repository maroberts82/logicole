import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SuggestedSourceComponent} from './suggested-source.component';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {LcButtonComponent, LcCurrencyInputComponent, LcEmailInputComponent, LcSelectInputComponent, LcSingleAttachmentComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';
import {CurrentUserProfile} from '../../../../../../models/current-user-profile.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SourceAdditionalInfoComponent} from './source-additional-info/source-additional-info.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';

describe('SuggestedSourceComponent', () => {
  let component: SuggestedSourceComponent;
  let fixture: ComponentFixture<SuggestedSourceComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [
        SuggestedSourceComponent,
        SourceAdditionalInfoComponent,
        LcSwitchComponent,
        LcButtonComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcSingleAttachmentComponent,
        LcEmailInputComponent,
        LcCurrencyInputComponent
      ],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);
    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(SuggestedSourceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }), 10000);
});
