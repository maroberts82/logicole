import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAuditSelectedLocationsComponent} from './inv-audit-selected-locations.component';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvAuditStorageArea} from '../models/inv-audit-storage-area.model';
import {InvAudit} from '../models/inv-audit.model';

export class InvAuditsServiceMock {
  public selectedAudit: InvAudit = new InvAudit();
  public selectedLocationOptions: Array<any> = [];
  public selectedLocationRefs = {};
  public gettingLocationOptions: boolean = false;

  constructor() {
  }

  public saveAuditScopeInfo() {

  }
}

describe('InvAuditSelectedLocationsComponent', () => {
  let component: InvAuditSelectedLocationsComponent;
  let fixture: ComponentFixture<InvAuditSelectedLocationsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [InvAuditSelectedLocationsComponent],
      providers: [
        LoggerService,
        NotificationService,
        ProfileApiService,
        {provide: InvAuditsService, useClass: InvAuditsServiceMock, useValue: {}},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditSelectedLocationsComponent);
    component = fixture.componentInstance;
    component.storageArea = new InvAuditStorageArea();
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
