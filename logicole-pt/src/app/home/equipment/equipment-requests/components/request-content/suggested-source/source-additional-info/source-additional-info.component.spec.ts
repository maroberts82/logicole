import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {SourceAdditionalInfoComponent} from './source-additional-info.component';
import {LoggerService, LoginService} from '@lc-services/*';
import {LcDateInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../../services/request.service';
import {RequestApiService} from '../../../../services/request-api.service';
import {RequestServiceMock} from '../../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../../services/request-api.service.mock';
import {CurrentUserProfile} from '../../../../../../../models/current-user-profile.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SuggestedSourceItem} from '../../../../models/suggested-source-item.model';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {LoginServiceMock} from '../../../../../../../services/core/login.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';

describe('SourceAdditionalInfoComponent', () => {
  let component: SourceAdditionalInfoComponent;
  let fixture: ComponentFixture<SourceAdditionalInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BsDatepickerModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        SourceAdditionalInfoComponent,
        LcTextInputComponent,
        LcDateInputComponent
      ],
      providers: [
        HttpClient, HttpHandler, LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);
    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SourceAdditionalInfoComponent);
    component = fixture.componentInstance;
    component.source = new SuggestedSourceItem();
    component.index = 0;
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
