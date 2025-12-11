import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvReturnService} from '../services/inv-return.service';
import {InvReturn} from '../models/inv-return.model';
import {InvReturnInfoComponent} from './inv-return-info.component';
import {LoggerService, LoginService, MainNavService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BusinessIntelligenceServiceMock} from '../../../../services/business-intelligence.service.mock';
import {BusinessIntelligenceService} from '../../../../services/business-intelligence.service';
import {MainNavServiceMock} from '../../../main-nav/main-nav.service.mock';
import {DatePipe} from '@angular/common';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {ProfileApiServiceMock} from '../../../../services/core/profile-api.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';

export class InvReturnServiceMock {

  constructor() {
  }

  public getSelectedReturn(): InvReturn {
    return new InvReturn();
  }
}

describe('InvReturnInfoComponent', () => {
  let component: InvReturnInfoComponent;
  let fixture: ComponentFixture<InvReturnInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [InvReturnInfoComponent],
      providers: [LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: InvReturnService, useClass: InvReturnServiceMock},
        {provide: BusinessIntelligenceService, useClass: BusinessIntelligenceServiceMock},
        {provide: MainNavService, useClass: MainNavServiceMock},
        DatePipe
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvReturnInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          logger.error(`${error}`);
        });
    }));
  });

});
