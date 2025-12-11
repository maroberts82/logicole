import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAuditScheduledInfoComponent} from './inv-audit-scheduled-info.component';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {InvAuditApiService} from '../services/inv-audit-api.service';

describe('InvAuditScheduledInfoComponent', () => {
  let component: InvAuditScheduledInfoComponent;
  let fixture: ComponentFixture<InvAuditScheduledInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BsDatepickerModule.forRoot(),
        HttpTestModule.forRoot(),
        ToastrModule.forRoot()
      ],
      declarations: [InvAuditScheduledInfoComponent],
      providers: [LoggerService, NotificationService, ProfileApiService, InvAuditsService, InvAuditApiService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditScheduledInfoComponent);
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
