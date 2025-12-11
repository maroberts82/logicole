import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAudit} from '../models/inv-audit.model';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvAuditNotificationInfoComponent} from './inv-audit-notification-info.component';

export class InvAuditsServiceMock {

  public selectedAudit: InvAudit = new InvAudit();

  constructor() {
  }

  public getSelectedAudit(): InvAudit {
    return new InvAudit();
  }

  public saveAuditNotificationContacts() {

  }
}

describe('InvAuditNotificationInfoComponent', () => {
  let component: InvAuditNotificationInfoComponent;
  let fixture: ComponentFixture<InvAuditNotificationInfoComponent>;
  let logger: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [InvAuditNotificationInfoComponent],
      providers: [LoggerService, NotificationService, ProfileApiService,
        {provide: InvAuditsService, useClass: InvAuditsServiceMock, useValue: {}},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditNotificationInfoComponent);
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
