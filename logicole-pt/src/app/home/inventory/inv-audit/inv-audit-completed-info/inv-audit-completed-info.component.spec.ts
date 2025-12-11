import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {InvAuditCompletedInfoComponent} from './inv-audit-completed-info.component';
import {FormsModule} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {InvAuditsService} from '../services/inv-audits.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InvAudit} from '../models/inv-audit.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';

export class InvAuditsServiceMock {

  public selectedAudit: InvAudit = new InvAudit();

  constructor() {
  }

  public getSelectedAudit(): InvAudit {
    return new InvAudit();
  }
}

describe('InvAuditCompletedInfoComponent', () => {
  let component: InvAuditCompletedInfoComponent;
  let fixture: ComponentFixture<InvAuditCompletedInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
      ],
      declarations: [InvAuditCompletedInfoComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: InvAuditsService, useClass: InvAuditsServiceMock, useValue: {}},
        LoggerService,
        ProfileApiService,
        NotificationService,
      ],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditCompletedInfoComponent);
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
